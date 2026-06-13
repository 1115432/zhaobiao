# 配方扩展信息 (`emc_formula.json`)
存储配方的计算属性及描述信息。

- **核心字段**：
  - `psd`: 配方计算得出的理论粒度分布
    - `datas`: 粒度指标列表
      - `name`: 指标名称 (如 "D10", "D50", "D90")
      - `value`: 计算数值
  - `description`: 配方描述信息
  - `formulaRemark`: 配方备注（汇总区域备注行内容）
    - 类型：String，最大500字符
    - 用途：存储Luckysheet表格中备注行的内容，每个配方版本独立
