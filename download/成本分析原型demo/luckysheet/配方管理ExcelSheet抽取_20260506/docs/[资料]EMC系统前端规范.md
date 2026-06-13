# EMC系统前端开发规范

## 项目概述

EMC系统是基于Angular + Ng-Zorro框架开发的材料行业MES系统，采用统一的前端开发规范和组件标准，确保代码一致性和可维护性。

## 技术栈

- **框架**: Angular 11+
- **UI组件库**: Ng-Zorro-Antd
- **样式**: Less
- **状态管理**: RxJS
- **构建工具**: Angular CLI

## 核心规范

### 1. 组件结构规范

#### 标准组件模板结构
```html
<div class="mat-layout-shadow" style="padding: 0 20px 20px 20px;">
  <div class="mat-layout-title">
    页面标题
  </div>
  <!-- 搜索表单区域 -->
  <div style="margin-top: 16px; height: calc(100vh - 170px);">
    <!-- 搜索表单 -->
    <nz-form [formGroup]="searchForm">
      <div nz-row [nzGutter]="16">
        <!-- 表单项 -->
      </div>
    </nz-form>
    
    <!-- 操作按钮 -->
    <div style="margin: 16px 0;">
      <!-- 操作按钮组 -->
    </div>
    
    <!-- 数据表格 -->
    <nz-table>
      <!-- 表格内容 -->
    </nz-table>
  </div>
</div>
```

#### 标准组件类结构
```typescript
@Component({
  selector: 'app-component-name',
  templateUrl: './component-name.component.html',
  styleUrls: ['./component-name.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ComponentName extends CheckBoxTable<EntityType> implements OnInit {
  
  searchForm: FormGroup;
  
  constructor(
    private fb: FormBuilder,
    private message: NzMessageService,
    private cdr: ChangeDetectorRef,
    private modalService: NzModalService,
    private apiService: ApiService
  ) {
    super();
    this.searchForm = this.fb.group({
      // 表单控件定义
    });
  }
  
  ngOnInit(): void {
    this.loading = true;
    this.loadData();
  }
}
```

### 2. 样式规范

#### 布局样式类
```less
// 主容器阴影和背景
.mat-layout-shadow {
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 0 2px 0 rgba(31, 31, 31, .2), 0 4px 6px 0 rgba(31, 31, 216, .05);
}

// 页面标题
.mat-layout-title {
  font-size: 16px;
  font-weight: 500;
  color: #262626;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
}
```

#### 颜色变量
```less
// 主题色
@theme-color: #338fe5;
@layout-bg-color: #f8f8f8;
@content-bg-color: #fff;
@text-title-color: #303030;
@text-content-size: #666;
@border-color: #e8e8e8;
@table-border-color: #f0f0f0;
```

#### 字体规范
```less
// 字体大小
@text-first-title: 18px;    // 系统标题
@text-second-title: 16px;  // 页面标题
@text-nav-title: 15px;     // 导航文字
@text-content-size: 14px;  // 正文内容
```

### 3. 列表页标准

#### 搜索区域规范
- **布局**: 使用 `nz-row[nzGutter="16"]` 布局
- **列宽**: 每列 `nzSpan="5"`，操作按钮列 `nzSpan="4"`
- **标签对齐**: `style="text-align: right;"`
- **表单控件**: 统一使用 `nz-form-control [nzSpan]="16"`

#### 表格规范
```html
<nz-table 
  #basicTable 
  [nzData]="dataSet" 
  [nzLoading]="loading" 
  [nzPageSize]="page.pageSize"
  [nzFrontPagination]="false"
  [nzPageIndex]="page.pageNum" 
  [nzTotal]="total" 
  [nzShowTotal]="totalTpl" 
  [nzShowPagination]="true"
  [nzShowSizeChanger]="true" 
  [nzPageSizeOptions]="[10, 20, 50, 100]" 
  [nzScroll]="{ x: '1000px', y: 'calc(100vh - 380px)' }"
  (nzPageIndexChange)="onPageIndexChange($event)" 
  (nzPageSizeChange)="onPageSizeChange($event)">
</nz-table>
```

#### 表格列宽标准
- **复选框列**: `nzWidth="60px" nzLeft="0"`
- **名称列**: `nzWidth="150px"`
- **状态列**: `nzWidth="80px"`
- **时间列**: `nzWidth="150px"`
- **操作列**: `nzWidth="200px" nzRight="0"`

### 4. 翻页组件规范

#### 翻页事件处理
```typescript
onPageIndexChange(pageIndex: number): void {
  this.page.pageNum = pageIndex;
  this.loadData();
}

onPageSizeChange(pageSize: number): void {
  this.page.pageSize = pageSize;
  this.page.pageNum = 1;
  this.loadData();
}
```

#### 翻页显示模板
```html
<ng-template #totalTpl let-total let-range="range">
  <span class="mci-table-total">
    共<span class="mat-color-primary">&nbsp;{{total}}&nbsp;</span>条记录
    &nbsp;第&nbsp;{{range[0]}}&nbsp;/&nbsp;{{range[1]}}&nbsp;页
  </span>
</ng-template>
```

### 5. 状态标签规范

#### 状态颜色映射
```typescript
getStatusColor(status: number): string {
  switch (status) {
    case 0: return 'blue';   // 草稿
    case 1: return 'green';  // 发布
    case 2: return 'red';    // 禁用
    default: return 'default';
  }
}
```

#### 状态文字映射
```typescript
getStatusText(status: number): string {
  switch (status) {
    case 0: return '草稿';
    case 1: return '已发布';
    case 2: return '禁用';
    default: return '未知';
  }
}
```

### 6. 操作按钮规范

#### 按钮尺寸和间距
- **主按钮**: `nzType="primary" nzSize="small"`
- **次按钮**: `nzSize="small"`
- **按钮间距**: `style="margin-left: 8px;"`
- **图标按钮**: 使用 `nz-icon` 组件

#### 批量操作规范
```html
<button nz-button nzSize="small" nz-dropdown [nzDropdownMenu]="batchMenu">
  批量操作
  <i nz-icon nzType="down"></i>
</button>
<nz-dropdown-menu #batchMenu="nzDropdownMenu">
  <ul nz-menu>
    <li nz-menu-item (click)="batchDelete()">
      <i nz-icon nzType="delete" style="color: red;"></i>
      批量删除
    </li>
  </ul>
</nz-dropdown-menu>
```

### 7. 模态框规范

#### 标准模态框配置
```typescript
const modal = this.modalService.create({
  nzTitle: '模态框标题',
  nzContent: ComponentName,
  nzWidth: '80vw',
  nzStyle: { top: '10vh', height: '80vh' },
  nzBodyStyle: { padding: '0', height: 'calc(80vh - 55px)' },
  nzData: {
    // 传递数据
  },
  nzFooter: [
    {
      label: '确认',
      type: 'primary',
      onClick: (instance: any) => {
        instance.save();
        return false;
      }
    },
    {
      label: '取消',
      onClick: () => modal.destroy()
    }
  ]
});
```

#### 确认弹窗与加载状态解耦

**场景**：操作前需二次确认（如保存前校验不通过弹窗），确认前不应进入加载态。

**错误模式**：
```typescript
async save() {
  this.saving = true;  // ✗ 弹窗前就设加载态
  const confirmed = await this.confirmAction();
  if (!confirmed) {
    // 取消后saving可能未复位
    return;
  }
  // ...
  this.saving = false;
}
```

**正确模式**：
```typescript
async save() {
  const confirmed = await this.confirmAction();  // 先确认
  if (!confirmed) {
    return;  // 取消时从未进入加载态
  }
  this.saving = true;  // 确认后才设加载态
  try {
    // 执行保存逻辑
  } finally {
    this.saving = false;  // finally统一复位
  }
}
```

**要点**：
- 加载标志（`saving`/`loading`等）应在用户确认**之后**才设为 `true`
- 取消路径直接 `return`，不进入加载态
- `finally` 中统一复位，保证所有路径都能恢复

### 8. 响应式设计

#### 表格滚动配置
```html
[nzScroll]="{ x: '1000px', y: 'calc(100vh - 380px)' }"
```

#### 高度计算公式
- **列表页高度**: `calc(100vh - 170px)`
- **表格高度**: `calc(100vh - 380px)`
- **模态框高度**: `calc(80vh - 55px)`

### 9. 工作台类页面开发规范

#### 9.1 页面布局模式
- **左右分栏布局**：左侧`flex: 1`，右侧固定`360px`
- **顶部区域**：欢迎栏+快捷入口（100%宽度）
- **左侧内容**：主要功能卡片（待办任务、数据统计看板）
- **右侧内容**：辅助信息卡片（提醒中心、设备状态、最近操作）

#### 9.2 性能优化要点
- **变更检测策略**：使用`ChangeDetectionStrategy.OnPush`
- **列表优化**：为所有`*ngFor`循环添加`trackBy`函数
- **滚动区域**：设置`max-height`限制，避免页面过长

#### 9.3 Tab切换筛选模式
- **Tab角标**：显示各类型数据数量
- **筛选逻辑**：点击Tab触发`filterTasks()`方法筛选数据
- **手动检测**：筛选后调用`cdr.detectChanges()`触发视图更新

#### 9.4 滚动区域限制
- **任务列表**：`max-height: 360px; overflow-y: auto;`
- **消息列表**：`max-height: 320px; overflow-y: auto;`
- **自定义滚动条**：宽度`6px`，颜色`rgba(0,0,0,.1)`

```less
.task-list {
  max-height: 360px;
  overflow-y: auto;
  &::-webkit-scrollbar { width: 6px; }
  &::-webkit-scrollbar-thumb { background: rgba(0,0,0,.1); border-radius: 3px; }
}
```

#### 9.5 状态标签样式规范
- **待处理**：蓝色`#338fe5`
- **进行中**：绿色`#52c41a`
- **待审核**：橙色`#faad14`
- **已超期**：红色`#f5222d`
- **已完成**：灰色`#d9d9d9`

#### 9.6 优先级色条标识
- **高优先级**：红色`#f5222d`，宽度`4px`
- **中优先级**：橙色`#faad14`，宽度`4px`
- **低优先级**：蓝色`#338fe5`，宽度`4px`
- **普通**：灰色`#d9d9d9`，宽度`4px`

```less
.priority-bar {
  width: 4px;
  height: 100%;
  border-radius: 2px;
  &.high { background: #f5222d; }
  &.medium { background: #faad14; }
  &.low { background: #338fe5; }
  &.normal { background: #d9d9d9; }
}
```

#### 9.7 卡片网格布局
- **统计卡片**：`grid-template-columns: repeat(4, 1fr); gap: 16px;`
- **响应式**：小屏幕自动调整列数
- **卡片间距**：统一使用`16px`

#### 9.8 设备状态网格
- **布局**：`grid-template-columns: repeat(2, 1fr); gap: 12px;`
- **状态圆点**：直径`8px`，圆角`50%`
- **状态颜色**：运行-绿色、待机-灰色、故障-红色、保养-橙色

#### 9.9 状态圆点动画
```less
@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}
.device-status.fault .status-dot {
  animation: blink 1.5s infinite;
}
```

#### 9.10 trackBy函数实现
```typescript
trackByTaskId(index: number, item: TaskItem): number {
  return item.id;
}

trackByNotifyId(index: number, item: NotifyItem): number {
  return item.id;
}

trackByDeviceName(index: number, item: DeviceItem): string {
  return item.name;
}
```

## 文件结构规范

```
src/app/routes/
├── module-name/
│   ├── component-name/
│   │   ├── component-name.component.ts
│   │   ├── component-name.component.html
│   │   ├── component-name.component.less
│   │   └── sub-components/
│   ├── interface/
│   └── service/
```

## 命名规范

### 文件命名
- 组件文件: `component-name.component.*`
- 接口文件: `interface.ts`
- 服务文件: `api.service.ts`

### 类命名
- 组件类: `ComponentNameComponent`
- 接口名: `EntityNameVo`, `EntityNameQuery`
- 服务类: `EntityNameApi`

### 样式类命名
- 布局类: `mat-layout-*`
- 表格类: `mci-table-*`
- 颜色类: `mat-color-*`

## 开发注意事项

1. **变更检测**: 统一使用 `ChangeDetectionStrategy.OnPush`
2. **样式穿透**: 使用 `::ng-deep` 谨慎处理组件样式覆盖
3. **响应式**: 所有组件必须支持响应式布局
4. **国际化**: 文本内容使用国际化配置
5. **性能优化**: 使用 `trackByFn` 优化列表渲染
6. **错误处理**: 统一的消息提示和错误处理机制
7. **导入语句规范**: 
   - 同一来源的多个导入必须合并为一个import语句
   - 多个导入项使用多行格式，提高可读性
   - 避免重复导入同一模块
   - 示例：
   ```typescript
   // ✗ 错误：重复导入
   import { ComponentA } from '@shared/biz';
   import { ComponentB } from '@shared/biz';
   import { ComponentC } from '@shared/biz';
   
   // ✓ 正确：合并导入
   import {
     ComponentA,
     ComponentB,
     ComponentC
   } from '@shared/biz';
   ```

## 常见问题与解决方案

### 1. 前后端字段名映射问题

**问题**：前端字段名与后端接口返回字段名不一致，导致数据显示为空。

**案例**：`startupNo` vs `startupOrder`、`qTime` vs `qtime`（大小写差异）

**解决**：
```typescript
// 兼容写法：优先使用后端实际字段名，保留原字段名作为备选
const startupNo = this.task.startupOrder || this.task.startupNo || '';
const qTime = this.task.qtime || this.task.qTime || '-';
```

**预防**：开发前通过Network面板确认接口实际返回的字段名

### 2. 表格单元格文本省略与悬停提示

**场景**：表格列内容过长时，需要省略显示并在鼠标悬停时显示完整内容。

**解决方案**：
```html
<td nzEllipsis [nzTooltipTitle]="item.fieldName" nz-tooltip>{{ item.fieldName }}</td>
```

**关键属性**：
- `nzEllipsis`：实现文本超出宽度自动省略，显示"..."
- `nz-tooltip` + `nzTooltipTitle`：实现鼠标悬停显示完整内容

**注意事项**：
- 列宽需要设置固定值（如 `nzWidth="200px"`）才能触发省略效果
- 数据源需要预先转换为字符串格式（如数组使用 `join(', ')` 转换）

### 3. 按钮防重复点击规范

**规范要求**：
在提交、新增、更新、保存、删除等会变化数据状态的按钮操作中，**必须**使用防抖（Debounce）和节流（Throttle）机制，防止因用户快速点击导致的重复请求或数据错误。

### 4. nz-table 分页模式配置

**规范**：在无特殊要求情况下，应该使用服务端分页方式来实现列表。

**配置**：`[nzFrontPagination]="false"` + `[nzTotal]` + `(nzPageIndexChange)` + `(nzPageSizeChange)`

### 5. 弹窗选择数据写入完整性

**场景**：从弹窗选择数据后写入列表，需要确保所有展示字段都被写入。

**问题案例**：配方列表需要展示`materialCode`，但`addMaterial`方法只写入了`materialId`、`materialName`、`cost`，导致后续展示为空。

**解决方案**：
```typescript
// 确保写入所有需要展示的字段
this.proportions.push({
  materialId: material.id,
  materialName: material.materialName,
  materialCode: material.materialCode,  // 不要遗漏
  proportion: 0,
  cost: material.cost
});
```

**预防**：修改展示字段时，同步检查数据写入逻辑是否完整。

### 6. 前后端DTO字段同步

**场景**：后端DTO新增字段后，前端接口类型定义需要同步更新。

**解决方案**：
- 后端DTO新增字段时，前端`interface.ts`中对应的接口定义也需要添加该字段
- 新增字段建议使用可选类型（`?`），保持向后兼容

**示例**：
```typescript
export interface MaterialProportionDto {
  materialId: number;
  materialName?: string;
  materialCode?: string; // 新增字段，使用可选类型
  proportion: number;
}
```

### 7. 删除按钮两种状态

```html
<!-- 可删除 -->
<a nz-popconfirm nzPopconfirmTitle="确定要删除吗？" (nzOnConfirm)="delete(item)" style="color: #ff4d4f;">删除</a>

<!-- 不可删除（置灰+提示） -->
<span nz-tooltip nzTooltipTitle="提示原因" style="color: #ccc; cursor: not-allowed;">删除</span>
```

### 8. 比例/百分比数据显示格式处理

**场景**：后端返回的数值数据带有多余小数位（如`0.0000`），前端需要显示为简洁格式（如`0`）。

**解决方案**：

**方案一：HTML模板中使用`+`运算符**
```html
<!-- 将字符串转换为数字，自动去掉多余小数位 -->
<span>{{ +item.proportion }}</span>
```

**方案二：数据加载时处理**
```typescript
// 加载数据时使用+运算符转换
this.proportions = (data.proportions || []).map((p: any) => ({
  ...p,
  proportion: p.proportion != null ? +p.proportion : 0
}));
```

**方案三：去掉nzPrecision限制**
```html
<!-- 不设置nzPrecision，让输入框显示原始数值 -->
<nz-input-number [(ngModel)]="item.proportion" [nzMin]="0" [nzStep]="0.1"></nz-input-number>
```

**适用场景**：
- 占比、比例等数值字段的显示
- 后端返回数据精度过高需要简化显示的场景

### 9. 条件显示字段实现模式

**场景**: 根据数据类型显示不同字段(如中间体订单vs配方订单)

**实现**:
```typescript
// TypeScript: 类型判断
const isTypeA = !!this.data?.typeAField;
this.info = {
  isTypeA: isTypeA,
  field: isTypeA ? (this.data?.fieldA ?? '-') : (this.data?.fieldB ?? '-')
};
```

```html
<!-- HTML: 条件渲染 -->
<div *ngIf="info.isTypeA">类型A字段</div>
<div *ngIf="!info.isTypeA">类型B字段</div>
```

**要点**: 使用布尔标识而非字符串比较,提供默认值`'-'`

### 10. Flex横向排列标准写法

**场景**: 信息字段横向排列,每行固定数量

**样式**:
```less
.basic-info {
  display: flex;
  flex-wrap: wrap;
  gap: 16px 40px;
  
  .info-item {
    width: calc(25% - 30px);  // 每行4个
    min-width: 200px;
  }
}
```

**每行数量公式**: 2个`50%-20px` | 3个`33.33%-27px` | 4个`25%-30px` | 5个`20%-32px`

### 11. 样式类统一规范

**问题**: 同一页面相同功能元素样式类不一致

**解决**: 
1. 识别重复样式,统一使用标准样式类
2. 删除不再使用的样式定义
3. 新增页面优先使用已有样式类

### 12. 下拉选择框标准实现

**场景**：表单中需要提供固定选项的下拉选择功能。

**标准实现**：
```typescript
// Component.ts
projectTypeOptions = [
  { label: '客户类', value: '客户类' },
  { label: '基础研究类', value: '基础研究类' }
];

// 表单控件定义
this.form = this.fb.group({
  projectType: [null]  // 可选字段
});
```

```html
<!-- Component.html -->
<nz-form-item>
  <nz-form-label>项目类型</nz-form-label>
  <nz-form-control>
    <nz-select 
      formControlName="projectType" 
      nzPlaceHolder="请选择项目类型" 
      nzAllowClear>
      <nz-option 
        *ngFor="let option of projectTypeOptions" 
        [nzValue]="option.value" 
        [nzLabel]="option.label">
      </nz-option>
    </nz-select>
  </nz-form-control>
</nz-form-item>
```

**关键属性**：
- `nzAllowClear`：允许清空选择
- `nzPlaceHolder`：占位提示文本
- `formControlName`：绑定表单控件

### 13. 前后端字段同步规范

**场景**：后端新增字段后，前端需要同步更新接口定义、表单控件、数据回填和提交逻辑。

**同步检查清单**：
1. **接口类型定义**（interface.ts）：添加新字段类型定义
2. **表单控件**（initForm）：添加表单控件定义
3. **数据回填**（patchFormValue）：添加数据回填逻辑
4. **数据提交**（save/update）：在payload中添加新字段
5. **页面展示**（HTML）：添加表单项或显示项

**示例**：
```typescript
// 1. 接口定义
export interface ProjectCreatePayload {
  projectType?: string;  // 新增字段
}

// 2. 表单控件
this.form = this.fb.group({
  projectType: [null]  // 新增控件
});

// 3. 数据回填
this.form.patchValue({
  projectType: this.projectInfo.projectType
});

// 4. 数据提交
const payload = {
  projectType: formValue.projectType
};
```

**注意事项**：
- 新增字段建议使用可选类型（`?`），保持向后兼容
- 确保新增、编辑、详情页面都同步更新
- 列表页面如需显示新字段，也需要在VO中添加

### 14. 自动补全/联想下拉列表数量限制

**场景**：使用本地缓存数据实现自动补全下拉框时，需要合理设置返回结果的上限。

**问题案例**：配方管理页面单元格联想下拉使用 `results.slice(0, 10)` 硬编码限制最多10条，导致实际匹配结果被截断。

**解决方案**：
```typescript
// 设置合理的上限（建议50条），配合下拉框滚动样式
return results.slice(0, 50);
```

**注意事项**：
- 下拉框必须设置 `max-height` + `overflow-y: auto` 支持滚动
- 本地缓存搜索的上限可适当放大（如50条），不影响性能
- 避免硬编码过小的限制值导致用户无法找到目标数据

### 15. 临时节点操作拦截规范

**场景**：树形结构中新增但未保存的节点使用临时ID（如`temp-{timestamp}-{counter}`），直接对其执行后端操作会导致类型转换异常（String→Long）。

**解决方案**：在涉及后端请求的操作方法开头，统一增加临时ID检测：
```typescript
const rawId = node?.data?.id ?? node?.id;
const isTempId = typeof rawId === 'string' && rawId.startsWith('temp-');
if (isTempId || node?._isNew) {
  this.showToast('请先保存后再执行此操作', 'warning');
  return;
}
```

**适用操作**：下单、删除、锁定等需要将ID传给后端的操作

**注意事项**：
- 使用 `node?.data?.id ?? node?.id` 兼容树节点的不同数据结构
- `_isNew` 标记作为辅助判断，覆盖临时ID格式变化的情况

### 16. 多步骤流程中状态变更时机控制

**场景**：多步骤操作流程（如下单流程：确认→检查→参数设置→最终确认）中，涉及后端状态变更的调用必须放在流程最终步骤成功后执行。

**问题案例**：配方下单流程中，在用户确认意图后立即调用 `lockFormula` 锁定配方，用户在后续步骤取消时配方已被锁定且无法恢复。

**解决方案**：
```typescript
// ✗ 错误：流程开始时提前变更状态
handleAction() {
  confirm → callStatusChange() → openStepModal();
}

// ✓ 正确：最终步骤成功后变更状态
handleAction() {
  confirm → openStepModal();
}
// 最终弹框 afterClose
modal.afterClose.subscribe(result => {
  if (result) {
    callStatusChange();  // 仅在成功后变更
  }
});
```

**要点**：
- 状态变更调用放在最终步骤的成功回调中
- 锁定失败需单独处理，给出明确提示但不影响已完成的业务操作

### 17. HTTP 200下业务错误码拦截规范

**场景**：后端`GlobalExceptionHandler`统一返回HTTP 200，业务错误通过JSON中`code`字段区分。前端使用`responseType: 'text'`时，HttpClient不会走error回调。

**解决方案**：在`map`操作符中校验业务码，非200时throw Error：
```typescript
map(text => {
  const res = JSON.parse(text);
  if (res.code !== 200) {
    throw new Error(res.message || '操作失败');
  }
  return res.data;
})
```

**注意事项**：
- `responseType: 'text'`场景下HTTP错误码不会触发error回调，必须手动校验`code`
- throw Error后Observable自动走订阅者的error回调
- error回调中需恢复UI状态（如`saving = false`）并调用`cdr.detectChanges()`

### 18. 数值单位展示规范

**要求**：数值字段的单位必须紧跟数值显示，Label中禁止包含单位。

**实现**：
- **Label**：仅描述字段名称。
- **Value**：非空时拼接单位，空值必须显示占位符 `-`。

**示例**：
```typescript
// 正确：
{ label: '磁选时间', value: time ? time + '分钟' : '-' }
```

### 19. 列表时间格式规范

**要求**：列表时间统一使用 `yyyy-MM-dd HH:mm:ss` 格式，空值显示 `-`，实现代码：`{{ (item.time | date:'yyyy-MM-dd HH:mm:ss') || '-' }}`。

### 20. 表单条件必填字段动态校验

**场景**：表单中某些字段根据其他字段值动态切换为必填/非必填。

**问题案例**：打饼需求弹窗中，客户送样类型下客户名称、联系方式、运输方式为必填，内部测试时非必填。仅在onSubmit中手动校验，无法触发表单级错误提示。

**解决方案**：
```typescript
// 监听类型字段变化，动态设置/清除校验器
this.form.get('type')!.valueChanges.subscribe(type => {
  const field = this.form.get('fieldName')!;
  if (type === 'needRequired') {
    field.setValidators([Validators.required, Validators.maxLength(30)]);
  } else {
    field.setValidators([Validators.maxLength(30)]);
    field.reset();
  }
  field.updateValueAndValidity();
});
```

**要点**：
- 切换后必须调用`updateValueAndValidity()`
- 非必填时`reset()`清空已填数据
- 使用OnPush策略时需`cdr.markForCheck()`

### 21. 数值输入框必须使用nz-input-number

**场景**：重量、价格、数量等数值字段的输入。

**问题案例**：目标重量使用普通`input`，用户可输入非数字字符。

**解决方案**：
```html
<nz-input-number formControlName="weight" [nzMin]="0" [nzStep]="0.1" 
  nzPlaceHolder="请输入" style="width: 100%;"></nz-input-number>
```

**要点**：必须设置`[nzMin]`和`[nzStep]`，`style="width: 100%"`撑满容器

### 22. 前后端对接API服务封装规范

**场景**：静态Mock页面改造为对接后端真实接口。

**标准做法**：
1. 新增独立`xxx-api.service.ts`文件，使用`@Injectable()`装饰器
2. 注入`_HttpClient`（from `@core/theme`），返回`DefaultResponse`类型
3. 在module的`providers`数组中注册service
4. 删除`mock-data.ts`文件

**枚举值对齐**：
```typescript
// ✗ 错误：字符串枚举
export enum Status { PENDING = 'pending' }

// ✓ 正确：数字枚举，与后端Java枚举对齐
export enum Status { PENDING = 1 }
```

**弹窗异步提交**：
```typescript
// onSubmit返回Promise，支持footer按钮等待
onSubmit(): Promise<boolean> {
  return new Promise<boolean>(resolve => {
    this.api.create(dto).subscribe(res => {
      resolve(res.code === 200);
    }, () => resolve(false));
  });
}
```

**分页total获取**：
```typescript
this.total = Number(res.page?.total) || 0;  // total在res.page中，可能为字符串类型，必须Number()转换
```

### 23. OnPush策略下分页数据刷新

**场景**：使用`ChangeDetectionStrategy.OnPush`的组件中，翻页后表格数据不更新。

**原因**：`markForCheck()`仅标记脏检查路径，不立即触发检测；nz-table内部可能未感知数据变化。

**解决方案**：
```typescript
// 在subscribe回调中使用detectChanges()替代markForCheck()
this.apiService.list(query).subscribe(res => {
  this.dataSet = res.data || [];
  this.total = Number(res.page?.total) || 0;
  this.loading = false;
  this.cdr.detectChanges();  // 不要用markForCheck()
});
```

**注意**：`res.page.total`可能为字符串类型，必须用`Number()`转换。

### 24. 全屏弹窗与弹窗链式交互模式

**场景**：弹窗A中点击操作打开全屏弹窗B，关闭B后需自动恢复弹窗A。

**全屏弹窗配置**：
```typescript
const modal = this.modalService.create({
  nzTitle: null,
  nzClosable: false,
  nzContent: DetailComponent,
  nzWidth: '100%',
  nzClassName: 'fullscreen-modal-class',
  nzStyle: { top: '0', padding: '0', maxWidth: '100vw' },
  nzBodyStyle: { padding: '0', height: '100vh', overflow: 'hidden' },
  nzData: { /* 数据 */ },
  nzFooter: null
});
```

**弹窗链式交互**：
```typescript
// 弹窗A中：关闭自身时传递标识
this.modalRef.destroy('openDetail');

// 父组件中：监听弹窗A关闭，若为链式操作则监听弹窗B关闭后重新打开A
modalA.afterClose.subscribe((result: any) => {
  if (result === 'openDetail') {
    const openModals = this.modalService.openModals;
    if (openModals.length > 0) {
      openModals[openModals.length - 1].afterClose.subscribe(() => {
        this.reopenModalA();
      });
    }
  }
});
```

**全屏弹窗样式穿透**：
```less
::ng-deep .fullscreen-modal-class {
  .ant-modal { max-width: 100vw; margin: 0; padding: 0; top: 0; }
  .ant-modal-content { border-radius: 0; box-shadow: none; }
  .ant-modal-header { display: none; }
  .ant-modal-body { padding: 0; }
}
```

**要点**：
- 全屏弹窗组件内部自带header和关闭按钮，不依赖NzModal默认标题栏
- 使用`nzClassName`添加自定义CSS类名，通过`::ng-deep`穿透样式
- `destroy('标识')`传递关闭原因，`afterClose`接收区分是正常关闭还是链式跳转

### 25. ng-template统一字段渲染避免代码重复

**场景**：同一组件中，多种布局模式（如vertical和grid）需要渲染相同的字段类型集合，导致字段渲染代码重复。

**解决方案**：使用`ng-template`提取字段渲染逻辑为统一模板，不同布局容器通过`*ngTemplateOutlet`引用：
```html
<!-- 定义字段渲染模板 -->
<ng-template #fieldTemplate let-field let-section="section">
  <div class="form-field" *ngIf="field.type === 'text'">...</div>
  <div class="form-field" *ngIf="field.type === 'date'">...</div>
  <!-- 其他字段类型 -->
</ng-template>

<!-- 垂直布局引用 -->
<div class="section-fields" *ngIf="!isGridLayout(section)">
  <ng-container *ngFor="let field of section.fields">
    <ng-container *ngTemplateOutlet="fieldTemplate; context: { $implicit: field, section: section }"></ng-container>
  </ng-container>
</div>

<!-- Grid布局引用 -->
<div class="section-fields-grid" *ngIf="isGridLayout(section)">
  <ng-container *ngFor="let field of section.fields">
    <div [style.grid-column]="'span ' + getFieldColSpan(field, section)">
      <ng-container *ngTemplateOutlet="fieldTemplate; context: { $implicit: field, section: section }"></ng-container>
    </div>
  </ng-container>
</div>
```

**要点**：
- `let-field`接收隐式上下文（`$implicit`），`let-section="section"`接收命名上下文
- 布局容器负责grid-column等布局属性，字段模板只负责渲染逻辑
- 新增字段类型时只需在一处模板中添加

### 26. 跨组件共享辅助方法抽取规范

**场景**：多个组件需要相同的辅助方法（如表格行数据处理、字段colSpan计算、行项目样式解析等），直接复制导致维护成本翻倍。

**解决方案**：将共享方法抽取为独立工具函数或Mixin类：
```typescript
// shared/utils/form-meta.utils.ts
export function getFieldColSpan(field: FormFieldVO, section: FormSectionVO): number {
  if (field.colSpan) return field.colSpan;
  if (['textarea', 'richtext', 'table', 'dev_experience'].includes(field.type)) {
    return section.columns || 2;
  }
  return 1;
}

export function isSequenceColumn(column: TableColumnVO): boolean {
  return column.key === 'seq' || column.label === '序号';
}
```

**要点**：
- 纯逻辑方法（无依赖注入）优先使用工具函数而非Service
- 涉及组件状态的方法使用Mixin或基类
- 工具函数放在`shared/utils/`目录下

### 27. 跨模块共享渲染组件规范

**场景**：多个Angular Module中的组件需要渲染相同的UI结构（如表单字段渲染），但因处于不同Module无法直接共享ng-template。

**解决方案**：创建独立的共享组件，通过`@Input() mode`控制渲染行为差异，在SharedModule中声明并导出：
```typescript
// project-shared/form-field-renderer/form-field-renderer.component.ts
export type FormRendererMode = 'preview' | 'edit' | 'view';

@Component({ selector: 'app-form-field-renderer' })
export class FormFieldRendererComponent {
  @Input() formMeta: FormMetaVO | null = null;
  @Input() mode: FormRendererMode = 'preview';
  @Input() formValues: Record<string, any> = {};
  @Output() formValuesChange = new EventEmitter<Record<string, any>>();
}
```

**使用方式**：
```html
<!-- 预览模式（流程配置） -->
<app-form-field-renderer [formMeta]="formMeta" [mode]="'preview'"></app-form-field-renderer>

<!-- 编辑模式（项目详情） -->
<app-form-field-renderer [formMeta]="formMeta" [mode]="'edit'"
  [formValues]="formValues" (formValuesChange)="onFormValuesChange($event)">
</app-form-field-renderer>
```

**要点**：
- 共享组件放在跨模块可访问的SharedModule中声明和导出
- 使用`mode`区分preview（禁用所有控件）、edit（可编辑）、view（只读）
- 辅助方法抽取为独立工具函数文件，组件内通过调用工具函数实现

### 28. 表单字段 maxLength 校验与字数提示

**场景**：formMeta中字段配置了`maxLength`属性，需要前端限制输入长度并显示实时字数。

**实现**：
```html
<input nz-input [maxLength]="field.maxLength || null"
  [ngModel]="formValues[field.key]"
  (ngModelChange)="setFieldValue(field.key, $event)" />
<span class="char-count" *ngIf="field.maxLength && !isPreview && !isFieldReadonly(field)">
  {{ getCharCount(field.key) }}/{{ field.maxLength }}
</span>
```

**要点**：
- 适用类型：text、textarea、richtext
- 使用HTML原生`maxLength`属性限制输入
- 字数提示仅在edit模式且非readonly时显示
- `getCharCount(key)`方法统计`formValues[key]`的字符长度

### 29. 表单footer可编辑字段与内联布局

**场景**：footer中"表单编号/版本"只读、"保存年限"在edit模式下可编辑，两者需放在同一行。

**实现**：
```html
<div class="footer-meta-inline">
  <div class="footer-meta-item">
    <span class="footer-label">表单编号/版本：</span>
    <span class="footer-value">{{ formMeta.fileCode }}/{{ formMeta.tplVersion }}</span>
  </div>
  <div class="footer-meta-item">
    <span class="footer-label">保存年限：</span>
    <nz-input-number *ngIf="isEditable" [ngModel]="formValues['_footer_retentionYears']"
      (ngModelChange)="setFieldValue('_footer_retentionYears', $event)"
      [nzMin]="1" [nzMax]="99" nzSize="small">
    </nz-input-number>
    <span *ngIf="!isEditable">{{ formValues['_footer_retentionYears'] }}年</span>
  </div>
</div>
```

**要点**：
- 使用flex内联布局（`.footer-meta-inline { display: flex; gap: 32px; }`）
- 表单编号/版本直接从`formMeta.fileCode/tplVersion`读取，不存入formValues
- 保存年限存入`formValues['_footer_retentionYears']`，默认值在`TaskEditDrawerComponent`中初始化

### 30. LESS文件禁止使用`~`前缀导入ng-zorro主题

**场景**：组件LESS文件中使用`@import '~ng-zorro-antd/style/themes/default.less'`导入Ng-Zorro主题变量。

**问题**：`~`前缀在Angular CLI新版本中不再支持，IDE和编译器均报`Cannot resolve directory`错误。

**解决**：直接在组件LESS文件中定义所需变量，不依赖Ng-Zorro主题文件：
```less
// ✗ 错误：使用~前缀导入
@import '~ng-zorro-antd/style/themes/default.less';

// ✓ 正确：直接定义所需变量
@primary-color: #338fe5;
```

**要点**：
- 全局主题变量已在`src/styles.less`或`angular.json`中配置，组件级LESS无需重复导入
- 仅定义组件实际使用到的变量，避免引入整个主题文件

### 31. TSLint member-ordering中private方法必须在public方法之后

**场景**：Angular组件中private方法放在了public方法之前，导致TSLint报`Declaration of public instance method not allowed after declaration of private instance method`。

**错误示例**：
```typescript
// ✗ 错误：private方法在public方法之前
initFormValues(): void {  // public
  this.autoFillDefaults();
}

private autoFillDefaults(): void { ... }  // private

onFormValuesChange(): void { ... }  // public → 报错
save(): void { ... }                // public → 报错
```

**正确顺序**：
```typescript
// ✓ 正确：所有public方法在前，private方法在后
initFormValues(): void { ... }      // public
onFormValuesChange(): void { ... }  // public
save(): void { ... }                // public

private autoFillDefaults(): void { ... }  // private（最后）
```

**完整排序规则**：public fields → private fields → constructor → lifecycle hooks → public methods → private methods

### 32. nz-table 纵向滚动 + 右侧固定列时表头与表体竖线错位

**场景**：`nz-table` 同时配置 `[nzScroll]` 的 `y` 与列 `nzRight`（如「操作」列）时，表头与数据区在固定列左侧竖线不对齐。

**原因**：`.ant-table-header` 与 `.ant-table-body` 纵向滚动条占位宽度不一致（`offsetWidth - clientWidth` 可能相差数像素），固定列 `right:0` 的参照宽度不同。

**处理**：对 `.ant-table-header.nz-table-hide-scrollbar` 与 `.ant-table-body` **同时**设置 `scrollbar-width: thin`、`scrollbar-gutter: stable`，并保持 `overflow-y: scroll`；横向滚动条高度可与全站 `::-webkit-scrollbar` 一致（如 `height: 10px`）。

**长文本列**：名称、代码等列需换行时，单元格设 `max-width` 与列 `nzWidth` 一致，并配合 `white-space: normal`、`word-break: break-all`（或 `overflow-wrap: anywhere`）。

### 33. 侧栏布局下页面填满 `nz-content`（减少 `calc(100vh)` 硬扣）

**场景**：`app-work-view` → 侧栏壳（如 `formula-sider`：`nz-layout` + `nz-content`）→ 业务页（如 `app-material-management`）需铺满右侧；仅子页使用 `height: calc(100vh - Npx)` 易与顶栏、侧栏、`padding` 叠算不一致，出现外层滚动或底部大块留白。

**做法**：
1. **work-view**：主内容区容器 `flex: 1; min-height: 0`，`min-height: 100vh` 撑满视口；对 **`router-outlet` 后紧邻的路由根节点**设 `flex: 1`、纵向 flex，使高度继续下传。
2. **侧栏壳**：`:host` 与带业务 class 的 `nz-layout` 横向 flex、`align-items: stretch`；**`nz-content.ant-layout-content`** 设 `flex: 1`、`display: flex; flex-direction: column`、`overflow: hidden`；其下 **`router-outlet + *`** 再 `flex: 1; min-height: 0`。
3. **业务页根组件**：`:host` 与内层主容器用 **`flex: 1; min-height: 0; height: 100%`** 填满 `nz-content`，避免与父级重复的 **`calc(100vh - 170px)`** 叠高。

**列表表格**：`nzScroll.y` 可用 **ResizeObserver** 按表格外包层高度减去表头、分页等占位得到像素高度；分页 **`margin-bottom`** 可压至 `0`，工具条 **`flex: 0 0 auto`**，表格外包 **`flex: 1`**，减少分页下空白。

## 版本历史

- **v1.0.0**: 初始版本，建立基础规范
- **v1.1.0**: 添加响应式设计和性能优化规范
- **v1.2.0**: 完善模态框和表单验证规范
- **v1.3.0**: 补充 nz-table 纵向滚动与固定列对齐、长单元格换行说明
- **v1.4.0**: 补充 work-view / nz-content 高度链与列表页留白处理要点
