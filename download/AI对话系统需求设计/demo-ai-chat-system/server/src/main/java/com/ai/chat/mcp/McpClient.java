package com.ai.chat.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * MCP客户端 - stdio JSON-RPC实现
 * 
 * 参考demo中McpClient的Python实现，移植为Java版本。
 * 通过ProcessBuilder启动MCP服务器进程，使用stdin/stdout进行JSON-RPC通信。
 * 实现MCP协议的initialize握手、工具列表获取、工具调用等核心功能。
 * 
 * 通信流程：
 * 1. 启动MCP服务器进程
 * 2. 发送initialize请求完成握手
 * 3. 发送notifications/initialized通知
 * 4. 调用tools/list获取可用工具列表
 * 5. 按需调用tools/call执行具体工具
 */
@Slf4j
public class McpClient {

    /** JSON序列化/反序列化器 */
    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** MCP服务器进程 */
    private Process process;

    /** 进程标准输入流（用于发送JSON-RPC请求） */
    private BufferedWriter writer;

    /** 进程标准输出流（用于读取JSON-RPC响应） */
    private BufferedReader reader;

    /** JSON-RPC请求ID自增器 */
    private final AtomicInteger idCounter = new AtomicInteger(0);

    /** MCP服务器提供的工具列表 */
    private List<Map<String, Object>> tools = new ArrayList<>();

    /** 是否已完成初始化握手 */
    private boolean initialized = false;

    /** MCP服务器名称（用于日志标识） */
    private final String serverName;

    /**
     * 构造MCP客户端
     * @param serverName 服务器名称，用于日志标识
     */
    public McpClient(String serverName) {
        this.serverName = serverName;
    }

    /**
     * 启动MCP服务器进程并完成握手
     * 
     * 1. 使用ProcessBuilder启动进程
     * 2. 发送initialize请求
     * 3. 读取initialize响应
     * 4. 发送notifications/initialized通知
     * 5. 获取工具列表
     * 
     * @param command 启动命令（如"npx -y chrome-devtools-mcp@latest"）
     * @param envVars 环境变量JSON字符串
     * @throws Exception 启动或握手失败时抛出
     */
    public void start(String command, String envVars) throws Exception {
        log.info("[MCP:{}] 正在启动，命令: {}", serverName, command);

        // 安全校验：只允许安全的命令前缀，防止命令注入
        String trimmedCmd = command.trim();
        List<String> allowedPrefixes = List.of("npx", "node", "python", "python3", "java", "uvx");
        String firstToken = trimmedCmd.split("\\s+")[0];
        boolean safe = allowedPrefixes.stream().anyMatch(prefix ->
                firstToken.equals(prefix) || firstToken.endsWith(prefix));
        if (!safe) {
            throw new SecurityException("MCP启动命令不安全，仅允许: " + allowedPrefixes + "，当前: " + firstToken);
        }

        // 解析启动命令为命令列表
        // Windows下npx是.cmd文件，需通过cmd /c执行
        // 支持路径含空格：Windows下将整个命令作为单个字符串传递给cmd /c
        String os = System.getProperty("os.name", "").toLowerCase();
        List<String> cmdList = new ArrayList<>();
        if (os.contains("win")) {
            cmdList.add("cmd");
            cmdList.add("/c");
            cmdList.add(trimmedCmd); // 整个命令作为单个参数传递
        } else {
            // Linux/Mac：正常解析命令
            List<String> parsedTokens = parseCommand(trimmedCmd);
            cmdList.addAll(parsedTokens);
        }

        ProcessBuilder pb = new ProcessBuilder(cmdList);
        pb.redirectErrorStream(false);

        // 设置环境变量
        if (envVars != null && !envVars.isBlank()) {
            try {
                JsonNode envNode = MAPPER.readTree(envVars);
                Iterator<Map.Entry<String, JsonNode>> fields = envNode.fields();
                while (fields.hasNext()) {
                    Map.Entry<String, JsonNode> entry = fields.next();
                    pb.environment().put(entry.getKey(), entry.getValue().asText());
                }
            } catch (Exception e) {
                log.warn("[MCP:{}] 解析环境变量失败: {}", serverName, e.getMessage());
            }
        }

        process = pb.start();
        log.info("[MCP:{}] 进程已启动，PID={}", serverName, process.pid());
        writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
        reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

        // 单独线程读取stderr，防止缓冲区满导致进程阻塞
        Thread stderrThread = new Thread(() -> {
            try (BufferedReader errReader = new BufferedReader(
                    new InputStreamReader(process.getErrorStream()))) {
                String line;
                while ((line = errReader.readLine()) != null) {
                    log.warn("[MCP:{}] stderr: {}", serverName, line);
                }
            } catch (IOException e) {
                // 进程关闭时读取异常是正常的
            }
        }, "mcp-stderr-" + serverName);
        stderrThread.setDaemon(true);
        stderrThread.start();

        // 步骤1：发送initialize请求
        Map<String, Object> initParams = new HashMap<>();
        initParams.put("protocolVersion", "2024-11-05");
        initParams.put("capabilities", Collections.emptyMap());
        Map<String, String> clientInfo = new HashMap<>();
        clientInfo.put("name", "ai-chat-server");
        clientInfo.put("version", "1.0");
        initParams.put("clientInfo", clientInfo);

        Map<String, Object> initResp = call("initialize", initParams);
        log.info("[MCP:{}] initialize响应: {}", serverName, initResp);

        // 步骤2：发送notifications/initialized通知
        notify("notifications/initialized", Collections.emptyMap());

        // 步骤3：获取工具列表
        Map<String, Object> toolsResp = call("tools/list", Collections.emptyMap());
        Object toolsData = toolsResp.get("tools");
        if (toolsData instanceof List) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> toolList = (List<Map<String, Object>>) toolsData;
            this.tools = toolList;
        }
        log.info("[MCP:{}] 已启动，获取到 {} 个工具", serverName, tools.size());
        initialized = true;
    }

    /**
     * 调用MCP工具
     * 
     * 通过JSON-RPC的tools/call方法调用指定工具。
     * 返回工具执行的文本结果。
     * 
     * @param name 工具名称
     * @param arguments 工具参数
     * @return 工具执行结果文本
     * @throws Exception 调用失败时抛出
     */
    public String callTool(String name, Map<String, Object> arguments) throws Exception {
        Map<String, Object> params = new HashMap<>();
        params.put("name", name);
        params.put("arguments", arguments != null ? arguments : Collections.emptyMap());

        Map<String, Object> result = call("tools/call", params);

        // 解析工具返回内容，提取text类型的内容
        Object contentObj = result.get("content");
        if (contentObj instanceof List) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> contentList = (List<Map<String, Object>>) contentObj;
            StringBuilder sb = new StringBuilder();
            for (Map<String, Object> item : contentList) {
                String type = (String) item.getOrDefault("type", "");
                if ("text".equals(type)) {
                    sb.append(item.getOrDefault("text", ""));
                } else {
                    sb.append(MAPPER.writeValueAsString(item));
                }
                sb.append("\n");
            }
            return sb.toString().trim();
        }
        return MAPPER.writeValueAsString(result);
    }

    /**
     * 获取工具定义列表（供LLM调用使用）
     * 
     * 将MCP工具列表转换为LLM API所需的tools格式。
     * 每个工具包含type、function（name、description、parameters）字段。
     * 
     * @return LLM API格式的工具定义列表
     */
    public List<Map<String, Object>> getToolDefs() {
        List<Map<String, Object>> defs = new ArrayList<>();
        for (Map<String, Object> tool : tools) {
            Map<String, Object> def = new HashMap<>();
            def.put("type", "function");

            Map<String, Object> function = new HashMap<>();
            function.put("name", tool.get("name"));
            function.put("description", tool.getOrDefault("description", ""));

            // 转换inputSchema为parameters
            @SuppressWarnings("unchecked")
            Map<String, Object> inputSchema = (Map<String, Object>) tool.getOrDefault("inputSchema",
                    Map.of("type", "object", "properties", Collections.emptyMap(), "required", Collections.emptyList()));
            function.put("parameters", inputSchema);

            def.put("function", function);
            defs.add(def);
        }
        return defs;
    }

    /**
     * 发送JSON-RPC请求并等待响应
     * 
     * @param method 方法名
     * @param params 参数
     * @return 响应结果
     * @throws Exception 通信失败时抛出
     */
    private Map<String, Object> call(String method, Map<String, Object> params) throws Exception {
        int reqId = idCounter.incrementAndGet();
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("jsonrpc", "2.0");
        request.put("id", reqId);
        request.put("method", method);
        request.put("params", params);

        // 发送请求
        String json = MAPPER.writeValueAsString(request);
        synchronized (writer) {
            writer.write(json);
            writer.newLine();
            writer.flush();
        }

        // 读取响应（跳过非JSON行）
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            try {
                JsonNode node = MAPPER.readTree(line);
                // 检查是否为请求对应的响应
                if (node.has("id") && node.get("id").asInt() == reqId) {
                    if (node.has("error")) {
                        String errorMsg = node.get("error").get("message").asText();
                        throw new RuntimeException("MCP错误: " + errorMsg);
                    }
                    @SuppressWarnings("unchecked")
                    Map<String, Object> result = MAPPER.convertValue(node.get("result"), Map.class);
                    return result != null ? result : Collections.emptyMap();
                }
                // 忽略通知和其他非目标响应
            } catch (Exception e) {
                if (e instanceof RuntimeException) throw e;
                // 非JSON行，跳过
            }
        }
        throw new RuntimeException("MCP进程已关闭，无响应");
    }

    /**
     * 发送JSON-RPC通知（无id，不等待响应）
     * 
     * @param method 方法名
     * @param params 参数
     * @throws IOException 发送失败时抛出
     */
    private void notify(String method, Map<String, Object> params) throws IOException {
        Map<String, Object> notification = new LinkedHashMap<>();
        notification.put("jsonrpc", "2.0");
        notification.put("method", method);
        notification.put("params", params);

        String json = MAPPER.writeValueAsString(notification);
        synchronized (writer) {
            writer.write(json);
            writer.newLine();
            writer.flush();
        }
    }

    /**
     * 关闭MCP客户端，终止服务器进程
     */
    public void close() {
        initialized = false;
        tools.clear();
        if (process != null && process.isAlive()) {
            process.destroyForcibly();
            log.info("[MCP:{}] 进程已终止", serverName);
        }
    }

    /**
     * 检测MCP服务器是否在线
     * @return true=进程存活且已初始化
     */
    public boolean isOnline() {
        return initialized && process != null && process.isAlive();
    }

    /** 获取工具列表 */
    public List<Map<String, Object>> getTools() {
        return tools;
    }

    /** 获取服务器名称 */
    public String getServerName() {
        return serverName;
    }

    /**
     * 解析命令字符串为token列表，支持双引号包裹的含空格路径
     *
     * 示例：
     * - node "e:/Code/AI agent/mcp/index.js" → ["node", "e:/Code/AI agent/mcp/index.js"]
     * - node e:/Code/AI/app.js → ["node", "e:/Code/AI/app.js"]
     *
     * @param command 原始命令字符串
     * @return 解析后的token列表
     */
    private List<String> parseCommand(String command) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < command.length(); i++) {
            char c = command.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
                // 不将引号本身加入token
            } else if (Character.isWhitespace(c) && !inQuotes) {
                if (current.length() > 0) {
                    tokens.add(current.toString());
                    current.setLength(0);
                }
            } else {
                current.append(c);
            }
        }
        if (current.length() > 0) {
            tokens.add(current.toString());
        }
        return tokens;
    }
}
