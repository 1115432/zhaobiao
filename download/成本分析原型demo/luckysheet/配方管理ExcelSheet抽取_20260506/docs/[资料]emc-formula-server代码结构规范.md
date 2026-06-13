# EMC Formula Server 代码结构规范

## 功能描述

EMC Formula Server 代码结构规范是基于Spring Boot + MyBatis-Plus框架的工程代码结构规范，提供了完整的分层架构、命名约定、注解使用、配置规范等开发指南。该规范旨在统一团队开发风格，提高代码可维护性和可读性，确保项目结构清晰、层次分明。

## 核心特性

- **分层架构规范**：定义Controller、Service、Mapper等各层职责和交互方式
- **统一命名约定**：规范包名、类名、方法名、数据库表名等命名规则
- **注解使用规范**：明确各层常用注解的使用方式和注意事项
- **代码组织结构**：规范项目目录结构和文件组织方式
- **异常处理机制**：提供全局统一的异常处理机制
- **响应格式标准化**：统一API响应格式，便于前端处理
- **数据库操作规范**：规范MyBatis XML映射文件编写和SQL语句风格
- **配置管理规范**：统一配置文件格式和内容组织方式
# EMC Formula Server 代码结构规范

## 项目结构

```
emc-formula-server/
├── src/main/java/com/matai/formula/
│   ├── controller/          # 控制层
│   ├── service/            # 业务逻辑层
│   │   ├── I{模块}Service.java
│   │   └── impl/           # 业务实现
│   ├── dao/                # 数据访问层
│   ├── pojo/               # 实体对象
│   │   ├── entity/         # 数据库实体
│   │   ├── dto/            # 数据传输对象
│   │   ├── vo/             # 视图对象
│   │   └── bo/             # 业务对象
│   ├── enums/              # 枚举类
│   ├── constant/           # 常量类
│   ├── config/             # 配置类
│   ├── handler/            # 处理器
│   ├── interceptor/        # 拦截器
│   └── util/               # 工具类
└── src/main/resources/
    ├── mapper/             # MyBatis XML映射文件
    └── application-*.yml   # 配置文件
```

## 分层规范

### 1. Controller层规范

- **类名**: `{业务模块}Controller`
- **注解**: `@RestController` + `@RequestMapping("/{模块名}")`
- **返回类型**: 统一使用 `R<T>`
- **方法命名**: 使用动词+名词形式

**示例**:

```java
@RestController
@RequestMapping("/process-task")
public class ProcessTaskController {
  
    @GetMapping("/page")
    public R<Page<ProcessTaskVo>> page(@Valid ProcessTaskQuery query) {
        return ResponseUtil.success(processTaskService.page(query));
    }
}
```

### 2. Service层规范

- **接口**: `I{业务模块}Service` 继承 `IService<{实体类}>`
- **实现类**: `{业务模块}ServiceImpl` 使用 `@Service` 注解
- **事务控制**: 使用 `@Transactional` 注解

**示例**:

```java
public interface IProcessTaskService extends IService<ProcessTask> {
    Page<ProcessTaskVo> page(ProcessTaskQuery query);
}

@Service
public class ProcessTaskServiceImpl extends ServiceImpl<ProcessTaskMapper, ProcessTask> 
    implements IProcessTaskService {
  
    @Override
    @Transactional
    public Page<ProcessTaskVo> page(ProcessTaskQuery query) {
        // 业务逻辑
    }
}
```

### 3. Mapper层规范

- **接口**: 继承 `BaseMapper<{实体类}>`
- **注解**: 使用 `@Mapper`
- **XML位置**: `/src/main/resources/mapper/{模块}Mapper.xml`

**示例**:

```java
@Mapper
public interface ProcessTaskMapper extends BaseMapper<ProcessTask> {
    List<ProcessTaskOrderDto> getNotCompletedProcessTaskOrder();
}
```

### 4. Entity层规范

- **注解**: `@Data`, `@EqualsAndHashCode(callSuper = false)`
- **表名**: `@TableName("emc_{模块名}")`
- **链式调用**: `@Accessors(chain = true)`
- **继承**: 继承 `BaseEntity`

**示例**:

```java
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("emc_process_task")
@Accessors(chain = true)
public class ProcessTask extends BaseEntity {
    private Long orderId;
    private ProcessTaskOrderType orderType;
    private ProcessTaskTypeEnum taskType;
    private ProcessTaskStatusEnum status;
}
```

### 5. VO层规范

- **用途**: 视图对象，用于前端展示
- **注解**: `@Data`
- **字段**: 包含展示所需的完整信息

**示例**:

```java
@Data
public class ProcessTaskVo {
    private Long id;
    private Long orderId;
    private ProcessTaskOrderType orderType;
    private ProcessTaskTypeEnum taskType;
    private String name;
    private ProcessTaskStatusEnum status;
    private String orderer;
    private String executor;
    private String workstation;
    private Map<String, Object> extractInfo;
}
```

### 6. DTO层规范

- **用途**: 数据传输对象，用于接口参数接收
- **校验**: 使用 `@NotNull`, `@Min` 等校验注解
- **扩展字段**: `Map<String, Object> extractInfo`

**示例**:

```java
@Data
public class ProcessTaskPlaceOrderDto {
    @NotNull(message = "工序任务ID不能为空")
    private Long processTaskId;
  
    @NotNull(message = "下单人不能为空")
    private Long ordererId;
  
    @NotNull(message = "工位ID不能为空")
    private Long workstationId;
  
    @Min(value = 1, message = "排序值必须大于0")
    private Integer order;
  
    private Map<String, Object> extractInfo;
}
```

### 7. BO层规范

- **用途**: 业务对象，用于封装查询条件
- **继承**: 继承 `BaseQuery`
- **查询**: 支持模糊查询和精确匹配

**示例**:

```java
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "工作台查询对象")
@Accessors(chain = true)
public class WorkstationQuery extends BaseQuery {
  
    @Schema(description = "工作台名称，支持模糊查询")
    private String workstationName;
  
    @Schema(description = "工作台类型，精确匹配")
    private WorkstationTypeEnum workstationType;
  
    @Schema(description = "IP地址，支持模糊查询")
    private String ipAddress;
}
```

## 统一返回格式

使用 `ResponseUtil` 工具类统一封装返回结果:

```java
public class ResponseUtil {
    public static <T> R<T> success(T result) {
        if (result instanceof PageHelper) {
            // 处理分页结果
            PageHelper<T> pageHelper = (PageHelper<T>) result;
            Page<T> pageResult = new Page<>(pageHelper.getPageNum(), 
                pageHelper.getPageSize(), pageHelper.getTotal());
            pageResult.setRecords(pageHelper.getResult());
            return R.ok(result, pageResult);
        }
        return R.ok(result);
    }
  
    public static <T> R<T> success() {
        return R.ok();
    }
}
```

## 错误码规范

使用 `ErrorMessage` 枚举定义错误码:

```java
@Getter
public enum ErrorMessage {
    E_0(0, "未定义错误"),
    E_401(401, "未登录"),
    E_403(403, "未授权"),
    E_1000(1000, "系统错误"),
    E_10001(10001, "参数错误");
  
    private final Integer code;
    private final String message;
}
```

## 异常处理

全局异常处理器 `GlobalExceptionHandler`:

```java
@ControllerAdvice
public class GlobalExceptionHandler {
  
    @ExceptionHandler(Exception.class)
    public ResponseEntity<R<String>> handleExceptions(Exception e) {
        // 统一处理各类异常，返回R<String>类型
        return ResponseEntity.status(HttpStatus.OK)
                .body(R.error(errorCode, errorMessage));
    }
}
```

## MyBatis XML映射规范

XML映射文件位置: `/src/main/resources/mapper/{模块}Mapper.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" 
    "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.matai.formula.dao.ProcessTaskMapper">
  
    <select id="getNotCompletedProcessTaskOrder" 
            resultType="com.matai.formula.pojo.dto.ProcessTaskOrderDto">
        <!-- SQL查询语句 -->
    </select>
  
</mapper>
```

## 配置文件规范

### application-dev.yml 主要配置

```yaml
server:
  port: 8080

spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://<host>:<port>/<database>?useUnicode=true&characterEncoding=utf-8&useSSL=false
    username: <username>
    password: <password>

mybatis-plus:
  mapper-locations: classpath:mapper/*.xml
  configuration:
    map-underscore-to-camel-case: true
    wrap-keyword: true
  global-config:
    db-config:
      table-prefix: emc_
      id-type: assign_id

pagehelper:
  helperDialect: mysql
  reasonable: true
  supportMethodsArguments: true
  params: count=countSql
```

## 命名约定

### 1. 包命名

- 基础包: `com.matai.formula`
- 子包按功能模块划分

### 2. 类命名

- 控制器: `{模块}Controller`
- 服务接口: `I{模块}Service`
- 服务实现: `{模块}ServiceImpl`
- Mapper接口: `{模块}Mapper`
- 实体类: `{模块}` (如: ProcessTask)
- VO对象: `{模块}Vo`
- DTO对象: `{模块}Dto`
- BO对象: `{模块}Query`

### 3. 数据库命名

- 表名: `emc_{模块名}` (如: emc_process_task)
- 字段名: 小写+下划线 (如: order_id)
- 主键: id

### 4. 方法命名

- 查询: `get*`, `list*`, `page*`
- 新增: `save*`, `create*`
- 修改: `update*`
- 删除: `delete*`, `remove*`

### 5. Mapper XML 命名

- 文件位置: `/src/main/resources/mapper/{模块}Mapper.xml`
- 命名规则: `{模块}Mapper.xml` (如: ProcessTaskMapper.xml)

## 最佳实践

1. **分层调用**: Controller → Service → Mapper，不允许跨层调用
2. **事务控制**: 在Service层使用 `@Transactional` 注解
3. **参数校验**: DTO层使用校验注解，Controller层使用 `@Valid`
4. **异常处理**: 统一由GlobalExceptionHandler处理
5. **日志记录**: 使用 `@Slf4j` 注解，记录关键操作
6. **代码复用**: 公共逻辑抽取到BaseService或工具类
7. **配置管理**: 使用Nacos进行配置中心管理
8. **批量查询优化N+1问题**：当需要为DTO列表填充关联数据时，避免在循环中逐条查询，应采用批量查询+Map映射方式
9. **订单状态管理**: 订单状态必须根据任务状态动态计算,不允许手动设置固定值
   - 创建独立的状态计算Service统一处理
   - 在所有任务状态变更点调用计算服务
   - 状态计算逻辑集中管理,避免分散在多处
10. **【重要】数据库索引设计规范**：
    - **禁止在索引中包含deleted字段**
    - MyBatis Plus逻辑删除插件自动追加`deleted=0`条件
    - 索引中包含deleted字段是冗余的，不会提升性能
    - 唯一键同理，不要包含deleted字段
    - 详细规范参见《服务端工程编码规范》第7.5节
11. **查询与命令分离**：查询方法（GET接口）不得含状态变更等写操作副作用；写操作须通过独立命令方法显式触发，禁止在查询时隐式修改数据库状态
12. **@Lazy解决循环依赖**：两个Service相互依赖时，在其中一方注入另一方时加 `@Lazy` 注解（如 `@Autowired @Lazy private IProcessTaskService processTaskService`）
13. **禁用parallelStream**：Service层对列表数据处理一律使用顺序 `stream()`；批量查询+Map映射消除N+1后无需借助 `parallelStream` 加速，且 `parallelStream` 存在共享容器线程安全隐患

**反例（N+1问题）**：
```java
proportions.forEach(item -> {
    Material material = materialMapper.selectById(item.getMaterialId());
    if (material != null) {
        item.setCost(material.getCost());
    }
});
```

**正例（批量查询）**：
```java
Set<Long> materialIds = proportions.stream()
        .map(MaterialProportionDto::getMaterialId)
        .filter(Objects::nonNull)
        .collect(Collectors.toSet());
if (CollectionUtil.isNotEmpty(materialIds)) {
    List<Material> materials = materialMapper.selectList(
            new LambdaQueryWrapper<Material>()
                    .select(Material::getId, Material::getMaterialName, Material::getCost)
                    .in(Material::getId, materialIds));
    Map<Long, Material> materialMap = materials.stream()
            .collect(Collectors.toMap(Material::getId, m -> m));
    proportions.forEach(item -> {
        Material material = materialMap.get(item.getMaterialId());
        if (material != null) {
            item.setCost(material.getCost());
        }
    });
}
```
