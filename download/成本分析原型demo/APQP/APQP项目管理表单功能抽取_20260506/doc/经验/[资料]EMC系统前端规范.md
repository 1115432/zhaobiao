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

### 8. 响应式设计

#### 表格滚动配置
```html
[nzScroll]="{ x: '1000px', y: 'calc(100vh - 380px)' }"
```

#### 高度计算公式
- **列表页高度**: `calc(100vh - 170px)`
- **表格高度**: `calc(100vh - 380px)`
- **模态框高度**: `calc(80vh - 55px)`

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

## 版本历史

- **v1.0.0**: 初始版本，建立基础规范
- **v1.1.0**: 添加响应式设计和性能优化规范
- **v1.2.0**: 完善模态框和表单验证规范
