import axios from './axios-instance.js';
import fs from 'fs';
import path from 'path';
import FormData from 'form-data';
import { BaseProcessor } from './base-processor.js';

/**
 * 统一文件管理处理器
 * 
 * 提供统一的文件保存和读取接口，支持多种文件类型：
 * 1. 步骤文件：文件名以'[TASK-'开头，保存到MinIO存储
 * 2. 资料文件：文件名以'[资料]'开头，保存到系统库
 * 3. 微调BUG文件：文件名以'[微调BUG]'开头，上传到BUG记录
 * 4. 文档类型文件：文件名以'[整体]'开头，上传到文档类型
 * 5. 产品文件：其他文件，保存到数据库
 */
export class FileProcessor extends BaseProcessor {
  constructor(config) {
    super(config);
    this.apiBaseUrl = `${this.baseUrl}/manager`;
    /** 与 index.js CONFIG.projectId / 环境变量 PROJECT_ID 一致，用于 X-Project-Id */
    this.projectId = config.projectId || process.env.PROJECT_ID;
    this._productFileTypeCache = null;
  }

  getProcessorName() {
    return 'file';
  }

  getSupportedActions() {
    return ['get_files', 'get_file_by_id', 'get_file_by_rag', 'getPromptContent', 'download_file_by_id'];
  }

  /**
   * 在通用头基础上附加 X-Project-Id（未传 kb_ids 时后端按项目挂载限定知识库）
   */
  _getHeadersWithProject() {
    const headers = { ...this.getHeaders() };
    const pid = this.projectId || process.env.PROJECT_ID;
    if (pid) {
      headers['X-Project-Id'] = String(pid);
    }
    return headers;
  }

  /**
   * 从API获取产品文件类型映射关系
   */
  async _getProductFileTypesFromApi() {
    try {
      const apiUrl = `${this.apiBaseUrl}/version/requirement/file/product-file-type/list`;
      const response = await axios.get(apiUrl, {
        headers: this.getHeaders(),
        timeout: 10000
      });

      if (response.data?.code === 200 && response.data?.data) {
        const mapping = {};
        for (const item of response.data.data) {
          const displayName = item.displayName;
          const key = item.key;
          if (displayName && key) {
            mapping[displayName] = key;
          }
        }
        return mapping;
      }
      return {};
    } catch (error) {
      console.error('获取产品文件类型列表失败:', error.message);
      return {};
    }
  }

  /**
   * 获取产品文件类型映射关系（带缓存）
   */
  async _getProductFileTypeMapping() {
    if (this._productFileTypeCache === null) {
      const apiMapping = await this._getProductFileTypesFromApi();

      if (Object.keys(apiMapping).length > 0) {
        this._productFileTypeCache = apiMapping;
      } else {
        // 默认映射作为后备
        this._productFileTypeCache = {
          "需求文件": "REQUIREMENT_DOC",
          "需求原型": "REQUIREMENT_PROTOTYPE",
          "详细设计": "DETAILED_DESIGN",
          "概要设计": "ARCHITECTURE_DESIGN",
          "流程图": "FLOW_CHART",
          "时序图": "SEQUENCE_DIAGRAM",
          "E-R图": "ER_DIAGRAM",
          "类图": "CLASS_DIAGRAM",
          "接口文档": "API_DOCUMENT",
          "测试用例": "TEST_CASE",
          "原型说明": "PROTOTYPE_SPEC",
          "售前需求": "PRESALES_REQUIREMENT",
          "售前架构图": "PRESALES_ARCHITECTURE",
          "售前原型": "PRESALES_PROTOTYPE",
          "报价单": "PRESALES_QUOTATION",
          "业务架构图": "BUSINESS_ARCHITECTURE",
          "技术架构图": "TECHNICAL_ARCHITECTURE",
          "测试报告": "TEST_REPORT",
          "静态确认": "STATIC_CONFIRMATION",
          "数据流图": "DATA_FLOW_DIAGRAM",
          "静态前端": "STATIC_FRONTEND"
        };
      }
    }
    return this._productFileTypeCache;
  }

  /**
   * 将中文产品文件类型转换为对应的key
   */
  async convertChineseToKey(productFileType) {
    if (!productFileType) return null;

    const typeStr = productFileType.trim();
    const mapping = await this._getProductFileTypeMapping();

    if (typeStr in mapping) {
      return mapping[typeStr];
    }

    const validKeys = [...Object.values(mapping), "OTHER_ATTACHMENT"];
    if (validKeys.includes(typeStr)) {
      return typeStr;
    }

    return "OTHER_ATTACHMENT";
  }

  /**
   * 统一文件保存接口
   */
  async save_file(params) {
    // 统一参数：大模型可能传入 requirement_id 或 id，统一用 id
    const normalizedParams = { ...params };
    if (normalizedParams.requirement_id && !normalizedParams.id) {
      normalizedParams.id = normalizedParams.requirement_id;
    }
    delete normalizedParams.requirement_id;

    const { file_path, project_id, id, name, description = "通过统一文件保存接口保存文件", product_file_type, priority } = normalizedParams;

    try {
      this.logOperation('save_file', params);

      // 验证参数
      const validation = this.validateParams(['file_path'], params);
      if (validation) return validation;

      // 检查文件是否存在
      if (!fs.existsSync(file_path)) {
        return this.formatErrorResponse(`文件不存在: ${file_path}`);
      }

      const stats = fs.statSync(file_path);
      if (!stats.isFile()) {
        return this.formatErrorResponse(`指定路径不是文件: ${file_path}`);
      }

      const fileName = path.basename(file_path);
      const convertedProductFileType = await this.convertChineseToKey(product_file_type);

      // 根据文件名判断文件类型并路由
      if (fileName.startsWith('[TASK-')) {
        return await this._saveTaskAttachment(file_path, id, name, project_id, fileName, description);
      } else if (fileName.startsWith('[资料]')) {
        if (!project_id) {
          return this.formatErrorResponse("资料文件上传必须提供project_id参数");
        }
        return await this._saveMaterialFile(file_path, project_id, id, name, description, priority);
      } else if (fileName.startsWith('[微调BUG]')) {
        if (!id) return this.formatErrorResponse("微调BUG文件上传需要提供bug_id参数");
        if (!project_id) return this.formatErrorResponse("微调BUG文件上传需要提供project_id参数");
        return await this._saveBugAttachment(file_path, id, project_id, description);
      } else if (fileName.startsWith('[整体]')) {
        if (!id) return this.formatErrorResponse("文档类型文件上传需要提供id参数（docTypeId）");
        if (!project_id) return this.formatErrorResponse("文档类型文件上传需要提供project_id参数");
        return await this._saveDocTypeFile(file_path, id, project_id, description);
      } else {
        return await this._saveRequirementFile(file_path, id, name, project_id, description, convertedProductFileType);
      }
    } catch (error) {
      this.logError('save_file', error);
      return this.formatErrorResponse(`统一文件保存时发生异常: ${error.message}`);
    }
  }

  /**
   * 保存步骤文件（TASK文件）
   */
  async _saveTaskAttachment(filePath, requirementId, requirementName, projectId, fileName, versionRemark) {
    try {
      const formData = new FormData();
      formData.append('file', fs.createReadStream(filePath));
      if (requirementId) formData.append('requirementId', requirementId);
      if (requirementName) formData.append('requirementName', requirementName);
      if (projectId) formData.append('projectId', projectId);
      formData.append('fileName', fileName);
      if (versionRemark) formData.append('versionRemark', versionRemark);

      const response = await axios.post(
        `${this.apiBaseUrl}/task/file/upload-task-file`,
        formData,
        {
          headers: {
            ...formData.getHeaders(),
            'X-User-Id': this.userId
          },
          timeout: this.timeout
        }
      );

      if (response.data?.code === 200 || response.data?.success) {
        return this.formatSuccessResponse('步骤文件保存成功', response.data.data);
      }
      return this.formatErrorResponse(`步骤文件保存失败: ${response.data?.message || '未知错误'}`);
    } catch (error) {
      return this.formatErrorResponse(`步骤文件保存异常: ${error.message}`);
    }
  }

  /**
   * 保存资料文件到系统库
   */
  async _saveMaterialFile(filePath, projectId, categoryId, categoryName, description, priority) {
    try {
      const fileName = path.basename(filePath);
      // 读取文件内容
      const content = fs.readFileSync(filePath, 'utf-8');
      // 解析元数据
      const metadata = this._parseMarkdownMetadata(content);

      // 使用文件名或元数据中的title作为libraryName
      let libraryName = fileName;
      if (libraryName.endsWith('.md')) {
        libraryName = libraryName.slice(0, -3);
      }
      const tags = metadata.tags;
      const tagsStr = Array.isArray(tags) ? tags.join(',') : (tags || '');

      const buildFormData = (includeCategoryId) => {
        const formData = new FormData();
        formData.append('file', fs.createReadStream(filePath));
        formData.append('projectIdStr', String(projectId));
        if (includeCategoryId && categoryId) formData.append('categoryIdStr', String(categoryId));
        formData.append('libraryName', metadata.title || libraryName);
        formData.append('libraryDesc', description || '');
        formData.append('libraryType', metadata.type || 'documentation');
        formData.append('libraryLanguage', metadata.language || 'markdown');
        formData.append('libraryFramework', metadata.framework || '');
        formData.append('libraryVersion', metadata.version || '1.0.0');
        formData.append('libraryTags', tagsStr);
        formData.append('isPublic', String(metadata.isPublic !== false).toLowerCase());
        formData.append('description', description || '');
        if (priority !== null && priority !== undefined) formData.append('priority', priority.toString());
        return formData;
      };

      const doUpload = async (formData) => {
        return await axios.post(
          `${this.apiBaseUrl}/api/system-library/libraries/upload`,
          formData,
          {
            headers: {
              ...formData.getHeaders(),
              'X-User-Id': this.userId
            },
            timeout: this.timeout
          }
        );
      };

      // 首次上传（带 categoryId）
      let response = await doUpload(buildFormData(true));

      // 如果带了 categoryId 且失败，去掉 categoryId 重试
      const isSuccess = (r) => r.data?.code === 200 || r.data?.success;
      if (!isSuccess(response) && categoryId) {
        console.warn('[FileProcessor] 资料文件上传失败（带categoryId），去掉categoryId重试');
        response = await doUpload(buildFormData(false));
      }

      if (isSuccess(response)) {
        return this.formatSuccessResponse('资料文件保存成功', response.data.data);
      }
      return this.formatErrorResponse(`资料文件保存失败: ${response.data?.message || '未知错误'}`);
    } catch (error) {
      return this.formatErrorResponse(`资料文件保存异常: ${error.message}`);
    }
  }

  /**
   * 保存微调BUG附件
   */
  async _saveBugAttachment(filePath, bugId, projectId, description) {
    try {
      const formData = new FormData();
      // Python原版使用 'files' 字段名
      formData.append('files', fs.createReadStream(filePath));
      formData.append('projectId', projectId);

      const response = await axios.post(
        `${this.apiBaseUrl}/bug-record/${bugId}/attachments`,
        formData,
        {
          headers: {
            ...formData.getHeaders(),
            'X-User-Id': this.userId
          },
          timeout: this.timeout
        }
      );

      if (response.data?.code === 200 || response.data?.success) {
        return this.formatSuccessResponse('微调BUG附件上传成功', response.data.data);
      }
      return this.formatErrorResponse(`微调BUG附件上传失败: ${response.data?.message || '未知错误'}`);
    } catch (error) {
      return this.formatErrorResponse(`微调BUG附件上传异常: ${error.message}`);
    }
  }

  /**
   * 保存文档类型文件
   */
  async _saveDocTypeFile(filePath, docTypeId, projectId, description) {
    try {
      const formData = new FormData();
      formData.append('file', fs.createReadStream(filePath));
      formData.append('docTypeId', docTypeId);
      formData.append('projectId', projectId);
      if (description) formData.append('description', description);

      const response = await axios.post(
        `${this.apiBaseUrl}/api/document/file/upload`,
        formData,
        {
          headers: {
            ...formData.getHeaders(),
            'X-User-Id': this.userId
          },
          timeout: this.timeout
        }
      );

      if (response.data?.code === 200 || response.data?.success) {
        return this.formatSuccessResponse('文档类型文件上传成功', response.data.data);
      }
      return this.formatErrorResponse(`文档类型文件上传失败: ${response.data?.message || '未知错误'}`);
    } catch (error) {
      return this.formatErrorResponse(`文档类型文件上传异常: ${error.message}`);
    }
  }

  /**
   * 保存需求文件（产品文件）
   */
  async _saveRequirementFile(filePath, requirementId, requirementName, projectId, description, productFileType) {
    try {
      const formData = new FormData();
      formData.append('file', fs.createReadStream(filePath));
      // Python原版使用 requirementIdStr 和 projectIdStr
      if (requirementId) formData.append('requirementIdStr', requirementId);
      if (requirementName) formData.append('requirementName', requirementName);
      if (projectId) formData.append('projectIdStr', projectId);
      if (description) formData.append('description', description);
      if (productFileType) formData.append('productFileType', productFileType);

      const response = await axios.post(
        `${this.apiBaseUrl}/version/requirement/file/upload`,
        formData,
        {
          headers: {
            ...formData.getHeaders(),
            'X-User-Id': this.userId
          },
          timeout: this.timeout
        }
      );

      if (response.data?.code === 200 || response.data?.success) {
        return this.formatSuccessResponse('产品文件保存成功', response.data.data);
      }
      return this.formatErrorResponse(`产品文件保存失败: ${response.data?.message || '未知错误'}`);
    } catch (error) {
      return this.formatErrorResponse(`产品文件保存异常: ${error.message}`);
    }
  }

  /**
   * 统一文件读取接口
   */
  async get_files(params) {
    const { project_id, id, name, task_key, product_file_type, show_current_only = true } = params;

    try {
      this.logOperation('get_files', params);

      const convertedProductFileType = await this.convertChineseToKey(product_file_type);

      if (task_key) {
        return await this._getTaskAttachment(project_id, id, name, task_key);
      } else if (name && name.startsWith('[资料]')) {
        if (!project_id) {
          return this.formatErrorResponse("查询系统库资料必须提供project_id参数");
        }
        return await this._searchSystemLibrary(project_id, id, name);
      } else if (name && name.includes('[微调BUG]')) {
        if (!id) {
          return this.formatErrorResponse("查询微调BUG附件需要提供bug_id参数");
        }
        return await this._getBugAttachmentContents(id, name);
      } else {
        return await this._getRequirementFiles(project_id, id, name, convertedProductFileType, show_current_only);
      }
    } catch (error) {
      this.logError('get_files', error);
      return this.formatErrorResponse(`统一文件读取时发生异常: ${error.message}`);
    }
  }

  /**
   * 获取步骤文件
   */
  async _getTaskAttachment(projectId, requirementId, requirementName, taskKey) {
    try {
      const params = { taskKey };
      if (projectId) params.projectId = projectId;
      if (requirementId) params.requirementId = requirementId;
      if (requirementName) params.requirementName = requirementName;

      const response = await axios.get(
        `${this.apiBaseUrl}/task/file/mcp-get-file-by-task-key`,
        {
          params,
          headers: this.getHeaders(),
          timeout: this.timeout
        }
      );

      if (response.data?.code === 200 || response.data?.success) {
        return this.formatSuccessResponse('步骤文件获取成功', response.data.data);
      }
      return this.formatErrorResponse(`步骤文件获取失败: ${response.data?.message || '未知错误'}`);
    } catch (error) {
      return this.formatErrorResponse(`步骤文件获取异常: ${error.message}`);
    }
  }

  /**
   * 搜索系统库资料
   */
  async _searchSystemLibrary(projectId, categoryId, libraryName) {
    try {
      const params = { projectId };
      if (categoryId) params.categoryId = categoryId;
      if (libraryName) params.libraryName = libraryName;

      const response = await axios.get(
        `${this.apiBaseUrl}/api/system-library/libraries/searchByLibraryName`,
        {
          params,
          headers: this.getHeaders(),
          timeout: this.timeout
        }
      );

      if (response.data?.code === 200 || response.data?.success) {
        return this.formatSuccessResponse('系统库资料查询成功', response.data.data);
      }
      return this.formatErrorResponse(`系统库资料查询失败: ${response.data?.message || '未知错误'}`);
    } catch (error) {
      return this.formatErrorResponse(`系统库资料查询异常: ${error.message}`);
    }
  }

  /**
   * 获取BUG附件内容
   */
  async _getBugAttachmentContents(bugId, name) {
    try {
      const params = { name };
      const response = await axios.get(
        `${this.apiBaseUrl}/bug-record/${bugId}/attachmentContents`,
        {
          params,
          headers: this.getHeaders(),
          timeout: this.timeout
        }
      );

      if (response.data?.code === 200 || response.data?.success) {
        return this.formatSuccessResponse('BUG附件内容获取成功', response.data.data);
      }
      return this.formatErrorResponse(`BUG附件内容获取失败: ${response.data?.message || '未知错误'}`);
    } catch (error) {
      return this.formatErrorResponse(`BUG附件内容获取异常: ${error.message}`);
    }
  }

  /**
   * 获取需求文件（产品文件）
   */
  async _getRequirementFiles(projectId, requirementId, requirementName, productFileType, showCurrentOnly) {
    try {
      const params = { showCurrentOnly };
      if (projectId) params.projectId = projectId;
      if (requirementId) params.requirementId = requirementId;
      if (requirementName) params.requirementName = requirementName;
      if (productFileType) params.productFileType = productFileType;

      const response = await axios.get(
        `${this.apiBaseUrl}/version/requirement/file/list`,
        {
          params,
          headers: this.getHeaders(),
          timeout: this.timeout
        }
      );

      if (response.data?.code === 200 || response.data?.success) {
        return this.formatSuccessResponse('产品文件列表获取成功', response.data.data);
      }
      return this.formatErrorResponse(`产品文件列表获取失败: ${response.data?.message || '未知错误'}`);
    } catch (error) {
      return this.formatErrorResponse(`产品文件列表获取异常: ${error.message}`);
    }
  }

  /**
   * 解析Markdown文件的YAML前置元数据
   */
  _parseMarkdownMetadata(content) {
    try {
      // 匹配YAML前置元数据
      const yamlPattern = /^---\s*\n([\s\S]*?)\n---\s*\n/;
      const match = content.match(yamlPattern);
      
      if (match) {
        // 简单解析YAML格式
        const yamlContent = match[1];
        const metadata = {};
        const lines = yamlContent.split('\n');
        for (const line of lines) {
          const colonIndex = line.indexOf(':');
          if (colonIndex > 0) {
            const key = line.substring(0, colonIndex).trim();
            let value = line.substring(colonIndex + 1).trim();
            // 处理数组格式
            if (key === 'tags' && value.startsWith('[')) {
              try {
                metadata[key] = JSON.parse(value.replace(/'/g, '"'));
              } catch {
                metadata[key] = [];
              }
            } else {
              metadata[key] = value;
            }
          }
        }
        return metadata;
      }
      
      // 降级处理：从内容中提取标题
      const titleMatch = content.match(/^#\s+(.+)$/m);
      if (titleMatch) {
        return { title: titleMatch[1].trim() };
      }
      
      return {};
    } catch (error) {
      console.error('元数据解析异常:', error);
      return {};
    }
  }

  /**
   * 从文本中提取文件序号（ID）
   */
  extractFileIdFromText(text) {
    if (!text) return null;

    const patterns = [
      /文件序号\s*[=：]\s*(\d+)/,
      /文件序号\s*=\s*(\d+)/,
      /文件序号\s*：\s*(\d+)/
    ];

    for (const pattern of patterns) {
      const match = text.match(pattern);
      if (match) {
        return match[1];
      }
    }

    return null;
  }

  /**
   * 根据文件序号获取文件内容
   */
  async get_file_by_id(params) {
    // 参数标准化：支持 id, fileId, file_id 三种参数名
    const { file_id, fileId, id, text } = params;

    try {
      this.logOperation('get_file_by_id', params);

      let finalFileId = null;

      // 优先级：file_id > fileId > id
      const inputFileId = file_id || fileId || id;
      if (inputFileId) {
        finalFileId = String(inputFileId).trim();
      } else if (text) {
        const extractedId = this.extractFileIdFromText(text);
        if (extractedId) {
          finalFileId = extractedId;
        } else {
          return this.formatErrorResponse(`无法从文本中提取文件序号: ${text}`);
        }
      } else {
        return this.formatErrorResponse("必须提供file_id参数或包含文件序号的text参数");
      }

      if (!finalFileId || !/^\d+$/.test(finalFileId)) {
        return this.formatErrorResponse(`文件ID格式错误，必须是数字: ${finalFileId}`);
      }

      const response = await axios.get(
        `${this.apiBaseUrl}/api/v1/files/${finalFileId}/silenceContent`,
        {
          headers: this.getHeaders(),
          timeout: this.timeout
        }
      );

      if (response.status === 200) {
        const result = response.data;
        const isSuccess = result?.code === 200 || result?.success;

        if (isSuccess) {
          const content = result.data || '';
          if (content) {
            let responseMsg = `文件内容获取成功（文件序号: ${finalFileId}）\n\n`;
            responseMsg += '='.repeat(60) + '\n';
            responseMsg += '文件内容:\n';
            responseMsg += '-'.repeat(60) + '\n';
            responseMsg += content;
            responseMsg += '\n' + '-'.repeat(60);
            return this.formatSuccessResponse(responseMsg);
          }
          return this.formatErrorResponse(`文件内容为空（文件序号: ${finalFileId}）`);
        }
        return this.formatErrorResponse(`获取文件内容失败: ${result?.message || '未知错误'}`);
      }
      return this.formatErrorResponse(`获取文件内容失败（HTTP ${response.status}）`);
    } catch (error) {
      this.logError('get_file_by_id', error);
      return this.formatErrorResponse(`获取文件内容时发生异常: ${error.message}`);
    }
  }

  /**
   * 知识库向量检索，返回 file_id 列表（可与 get_file_by_id 配合拉正文）
   * POST /manager/api/rag/kb/mcp/search
   */
  async get_file_by_rag(params) {
    try {
      this.logOperation('get_file_by_rag', params);
      const raw = params || {};
      let keywords = raw.keywords;
      if (keywords == null && raw.keyword != null) {
        keywords = [raw.keyword];
      }
      if (typeof keywords === 'string') {
        keywords = keywords.split(/[,，]/).map((s) => s.trim()).filter(Boolean);
      }
      if (!Array.isArray(keywords) || keywords.length === 0) {
        return this.formatErrorResponse('必须提供 keywords（字符串数组，或逗号分隔字符串），至少一个关键词');
      }
      const normalizedKw = keywords.map((k) => String(k).trim()).filter((k) => k.length > 0);
      if (normalizedKw.length === 0) {
        return this.formatErrorResponse('keywords 解析后为空');
      }

      const body = {
        keywords: normalizedKw,
        mode: raw.mode && String(raw.mode).trim() ? String(raw.mode).trim() : 'precise'
      };

      const kbRaw = raw.kb_ids !== undefined ? raw.kb_ids : raw.kbIds;
      if (kbRaw != null) {
        if (Array.isArray(kbRaw)) {
          body.kb_ids = kbRaw.map((id) => String(id).trim()).filter(Boolean);
        } else if (typeof kbRaw === 'string') {
          body.kb_ids = kbRaw.split(/[,，]/).map((s) => s.trim()).filter(Boolean);
        }
      }

      const projectIdRaw = raw.project_id !== undefined ? raw.project_id : raw.projectId;
      if (projectIdRaw != null) {
        body.project_id = String(projectIdRaw).trim();
      }

      const response = await axios.post(
        `${this.apiBaseUrl}/api/rag/kb/mcp/search`,
        body,
        {
          headers: this._getHeadersWithProject(),
          timeout: this.timeout
        }
      );

      if (response.status === 200) {
        const result = response.data;
        const isSuccess = result?.code === 200 || result?.success;
        if (isSuccess) {
          const data = result.data;
          return this.formatSuccessResponse('知识库向量检索成功', data);
        }
        return this.formatErrorResponse(`向量检索失败: ${result?.message || '未知错误'}`);
      }
      return this.formatErrorResponse(`向量检索失败（HTTP ${response.status}）`);
    } catch (error) {
      this.logError('get_file_by_rag', error);
      const msg =
        error.response?.data?.message ||
        (typeof error.response?.data === 'string' ? error.response.data : null);
      if (msg) {
        return this.formatErrorResponse(`向量检索失败: ${msg}`);
      }
      return this.formatErrorResponse(`向量检索请求异常: ${error.message}`);
    }
  }

  /**
   * 获取AI提示词复制执行记录的内容
   */
  async getPromptContent(params) {
    const { id } = params;

    try {
      this.logOperation('getPromptContent', params);

      if (!id) {
        return this.formatErrorResponse("必须提供id参数");
      }

      const finalId = String(id).trim();
      if (!finalId || !/^\d+$/.test(finalId)) {
        return this.formatErrorResponse(`id格式错误，必须是数字: ${finalId}`);
      }

      const response = await axios.get(
        `${this.apiBaseUrl}/ai-prompt-copy-log/${finalId}/content`,
        {
          headers: {
            'Accept': 'text/plain',
            'X-User-Id': this.userId
          },
          timeout: this.timeout
        }
      );

      if (response.status === 200) {
        const content = response.data;
        if (content) {
          let responseMsg = `AI提示词内容获取成功（ID: ${finalId}）\n\n`;
          responseMsg += '='.repeat(60) + '\n';
          responseMsg += content;
          responseMsg += '\n' + '='.repeat(60);
          return this.formatSuccessResponse(responseMsg);
        }
        return this.formatErrorResponse(`AI提示词内容为空（ID: ${finalId}）`);
      }
      return this.formatErrorResponse(`获取AI提示词内容失败（HTTP ${response.status}）`);
    } catch (error) {
      this.logError('getPromptContent', error);
      return this.formatErrorResponse(`获取AI提示词内容时发生异常: ${error.message}`);
    }
  }

  /**
   * 下载文件到指定目录
   */
  async download_file_by_id(params) {
    // 参数标准化：支持 id, fileId, file_id 三种参数名
    const { file_id, fileId, id, text, folder } = params;

    try {
      this.logOperation('download_file_by_id', params);

      if (!folder) {
        return this.formatErrorResponse("必须提供folder参数");
      }

      let finalFileId = null;

      // 优先级：file_id > fileId > id
      const inputFileId = file_id || fileId || id;
      if (inputFileId) {
        finalFileId = String(inputFileId).trim();
      } else if (text) {
        const extractedId = this.extractFileIdFromText(text);
        if (extractedId) {
          finalFileId = extractedId;
        } else {
          return this.formatErrorResponse(`无法从文本中提取文件序号: ${text}`);
        }
      } else {
        return this.formatErrorResponse("必须提供file_id参数或包含文件序号的text参数");
      }

      if (!finalFileId || !/^\d+$/.test(finalFileId)) {
        return this.formatErrorResponse(`文件ID格式错误，必须是数字: ${finalFileId}`);
      }

      // 确保目标目录存在
      if (!fs.existsSync(folder)) {
        fs.mkdirSync(folder, { recursive: true });
      }

      // 调用Controller的/{id}/download接口（直接流式下载，支持版本回退）
      const response = await axios.get(
        `${this.apiBaseUrl}/api/v1/files/${finalFileId}/download`,
        {
          headers: {
            'Accept': 'application/octet-stream',
            'X-User-Id': this.userId
          },
          responseType: 'arraybuffer',
          timeout: this.timeout * 2
        }
      );

      if (response.status === 200) {
        // 从响应头获取文件名
        let fileName = `file_${finalFileId}`;
        const contentDisposition = response.headers['content-disposition'];
        if (contentDisposition) {
          const match = contentDisposition.match(/filename\*=UTF-8''([^;]+)|filename="?([^";\n]+)"?/);
          if (match) {
            fileName = decodeURIComponent(match[1] || match[2]);
          }
        }

        const filePath = path.join(folder, fileName);
        fs.writeFileSync(filePath, Buffer.from(response.data));
        const fileSize = fs.statSync(filePath).size;

        return this.formatSuccessResponse(`文件下载成功`, {
          file_id: finalFileId,
          file_path: filePath,
          file_name: fileName,
          file_size: fileSize
        });
      }
      return this.formatErrorResponse(`文件下载失败（HTTP ${response.status}）`);
    } catch (error) {
      this.logError('download_file_by_id', error);

      // 捕获详细的HTTP错误信息
      if (error.response) {
        const status = error.response.status;
        const statusText = error.response.statusText;
        let errorDetail = `HTTP ${status} ${statusText}`;

        // 尝试获取错误响应体
        if (error.response.data) {
          try {
            const errorData = typeof error.response.data === 'string'
              ? error.response.data
              : JSON.stringify(error.response.data);
            errorDetail += ` - ${errorData}`;
          } catch (e) {
            errorDetail += ` - 无法解析错误响应`;
          }
        }

        return this.formatErrorResponse(`文件下载失败: ${errorDetail}`);
      }

      return this.formatErrorResponse(`文件下载时发生异常: ${error.message}`);
    }
  }
}

export default FileProcessor;
