package com.ruoyi.system.mapper;

import java.util.List;
import java.util.Map;
import com.ruoyi.system.domain.BidProject;
import org.apache.ibatis.annotations.Param;

/**
 * 招投标项目 数据层
 * 对应表：bid_project
 * 工作台聚合查询使用，按项目负责人过滤当前用户可见的项目
 *
 * @author system
 */
public interface BidProjectMapper
{
    /**
     * 查询当前用户参与的项目列表
     * 按截止日期升序排列，使紧急项目置顶
     *
     * @param userId 项目负责人用户ID
     * @param status 状态过滤，传 null 时返回全部状态
     * @return 项目列表
     */
    List<BidProject> selectProjectListByUser(@Param("userId") Long userId,
                                              @Param("status") String status);

    /**
     * 统计当前用户进行中的项目数量
     *
     * @param userId 项目负责人用户ID
     * @return 进行中项目数
     */
    int countActiveByUser(@Param("userId") Long userId);

    /**
     * 查询本周内截止的项目数量（用于工作台统计卡片）
     * 本周指：当前时间到 7 天后
     *
     * @param userId 项目负责人用户ID
     * @return 本周截止项目数
     */
    int countDeadlineThisWeekByUser(@Param("userId") Long userId);

    /**
     * 查询截止预警范围内的进行中项目列表
     * 用于 DeadlineWarningJob 和工作台截止预警面板
     * 条件：status='进行中' AND deadline BETWEEN NOW() AND NOW()+#{days}天
     *
     * @param days 预警提前天数（从 sys_config 读取）
     * @return 需要预警的项目列表
     */
    List<BidProject> selectDeadlineWarningProjects(@Param("days") int days);

    /**
     * 查询指定用户的截止预警项目列表，按剩余天数从少到多排序
     * 用于工作台"截止预警面板"展示
     *
     * @param userId 项目负责人用户ID
     * @param days   预警提前天数
     * @return 截止预警项目列表
     */
    List<BidProject> selectDeadlineListByUser(@Param("userId") Long userId,
                                               @Param("days") int days);

    // ============================================================
    // 以下为项目管理模块新增方法
    // ============================================================

    /**
     * 按主键查询项目详情
     * 返回项目完整信息，含扩展字段（priority/description/bidAmount/deptId）
     *
     * @param id 项目主键
     * @return 项目详情
     */
    BidProject selectBidProjectById(@Param("id") Long id);

    /**
     * 新建项目
     * 写入 bid_project 全部字段，projectId 由调用方生成
     *
     * @param project 项目实体
     * @return 影响行数
     */
    int insertBidProject(BidProject project);

    /**
     * 更新项目信息
     * 仅更新非空字段，不更新 projectId 和 createTime
     *
     * @param project 项目实体（projectId 必填）
     * @return 影响行数
     */
    int updateBidProject(BidProject project);

    /**
     * 更新项目状态
     * 仅更新 status 字段，用于状态变更场景
     *
     * @param id     项目主键
     * @param status 新状态
     * @return 影响行数
     */
    int updateBidProjectStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 按状态分组统计项目数量
     * 返回 Map key=status, value=count
     * 用于项目看板统计卡片
     *
     * @return 各状态项目数量列表
     */
    List<Map<String, Object>> selectStatusGroupCount();

    /**
     * 按成员关联查询项目（支持多条件筛选）
     * 通过 bid_project_member 关联判断用户参与的项目
     * 支持按状态、项目名称、负责人名称筛选
     *
     * @param userId       当前用户ID
     * @param status       状态筛选，传 null 时返回全部
     * @param projectName  项目名称模糊查询，传 null 时不过滤
     * @param managerName  负责人名称模糊查询，传 null 时不过滤
     * @return 项目列表
     */
    List<BidProject> selectProjectListByMember(@Param("userId") Long userId,
                                                @Param("status") String status,
                                                @Param("projectName") String projectName,
                                                @Param("managerName") String managerName);

    /**
     * 查询看板视图数据
     * 按状态分组返回项目列表，用于看板视图按列展示
     *
     * @return 项目列表（含所有状态）
     */
    List<BidProject> selectBoardKanbanData();

    /**
     * 查询时间轴视图数据
     * 返回项目时间跨度数据，用于 ECharts 甘特图展示
     * 仅返回有时间范围的项目（deadline 不为空）
     *
     * @return 项目列表（含创建时间和截止时间）
     */
    List<BidProject> selectBoardTimelineData();

    /**
     * 查询列表视图数据（支持状态筛选）
     *
     * @param status 状态筛选，传 null 时返回全部
     * @return 项目列表
     */
    List<BidProject> selectBoardListByStatus(@Param("status") String status);

    // ============================================================
    // 以下为数据统计模块新增方法
    // ============================================================

    /**
     * 按部门过滤的状态分组统计
     * 在 selectStatusGroupCount 基础上增加 dept_id 过滤条件
     * 部门经理仅能查看本部门项目状态分布
     *
     * @param deptId 部门ID，传 null 时不过滤（全公司）
     * @return 各状态项目数量列表
     */
    List<Map<String, Object>> selectStatusGroupCountByDept(@Param("deptId") Long deptId);

    /**
     * 全公司中标率统计（已中标数/未中标数）
     * 中标率 = 已中标 / (已中标 + 未中标) × 100
     * 进行中和已放弃的项目不计入中标率分母
     *
     * @param period 统计周期（月/季/年），传 null 时统计全部
     * @return Map 含 wonCount(已中标数) 和 lostCount(未中标数)
     */
    Map<String, Object> selectWinRateStats(@Param("period") String period);

    /**
     * 按部门过滤的中标率统计
     * 部门经理仅能查看本部门中标率
     *
     * @param deptId 部门ID
     * @param period 统计周期（月/季/年）
     * @return Map 含 wonCount 和 lostCount
     */
    Map<String, Object> selectWinRateStatsByDept(@Param("deptId") Long deptId, @Param("period") String period);

    /**
     * 全公司金额汇总（预算总额/中标总额）
     * 用于全景看板 KPI 卡片展示
     *
     * @param period 统计周期（月/季/年），传 null 时统计全部
     * @return Map 含 budgetTotal(预算总额) 和 bidAmountTotal(中标总额)
     */
    Map<String, Object> selectAmountSummary(@Param("period") String period);

    /**
     * 按部门过滤的金额汇总
     * 部门经理仅能查看本部门金额数据
     *
     * @param deptId 部门ID
     * @param period 统计周期（月/季/年）
     * @return Map 含 budgetTotal 和 bidAmountTotal
     */
    Map<String, Object> selectAmountSummaryByDept(@Param("deptId") Long deptId, @Param("period") String period);

    /**
     * 按时间段分组的项目数量统计
     * 按 DATE_FORMAT(create_time, 周期格式) 分组
     * 返回各时间段的投标数、已中标数、未中标数
     *
     * @param period 统计周期（月/季/年）
     * @param deptId 部门ID，传 null 时不过滤
     * @return List<Map> 含 period(时间段)、status(状态)、count(数量)
     */
    List<Map<String, Object>> selectTimeGroupCount(@Param("period") String period, @Param("deptId") Long deptId);

    /**
     * 按时间段分组的中标率
     * 返回各时间段的已中标数和未中标数，由 Service 层计算中标率
     *
     * @param period 统计周期（月/季/年）
     * @param deptId 部门ID，传 null 时不过滤
     * @return List<Map> 含 period(时间段)、wonCount、lostCount
     */
    List<Map<String, Object>> selectTimeWinRate(@Param("period") String period, @Param("deptId") Long deptId);

    /**
     * 按时间段分组的金额趋势
     * 返回各时间段的投标总额和中标金额
     *
     * @param period 统计周期（月/季/年）
     * @param deptId 部门ID，传 null 时不过滤
     * @return List<Map> 含 period(时间段)、budgetTotal、bidAmountTotal
     */
    List<Map<String, Object>> selectTimeAmountTrend(@Param("period") String period, @Param("deptId") Long deptId);

    /**
     * 按部门分组的项目数量统计（已中标/未中标）
     * 关联 sys_dept 查询部门名称
     *
     * @param deptId 部门ID，传 null 时统计全部部门；传具体ID时仅统计该部门
     * @return List<Map> 含 deptName(部门名)、status(状态)、count(数量)
     */
    List<Map<String, Object>> selectDeptGroupCount(@Param("deptId") Long deptId);

    /**
     * 按部门分组的中标率
     * 返回各部门的已中标数和未中标数，由 Service 层计算中标率
     *
     * @param deptId 部门ID，传 null 时统计全部部门
     * @return List<Map> 含 deptName(部门名)、wonCount、lostCount
     */
    List<Map<String, Object>> selectDeptWinRate(@Param("deptId") Long deptId);

    /**
     * 按金额区间分组的项目数量统计
     * 金额区间：100万以下 / 100-500万 / 500-1000万 / 1000万以上
     * 按 budget 字段划分区间
     *
     * @param deptId 部门ID，传 null 时不过滤
     * @return List<Map> 含 amountRange(区间名)、count(数量)
     */
    List<Map<String, Object>> selectAmountDistCount(@Param("deptId") Long deptId);

    /**
     * 按金额区间分组的中标率
     * 返回各金额区间的已中标数和未中标数
     *
     * @param deptId 部门ID，传 null 时不过滤
     * @return List<Map> 含 amountRange(区间名)、wonCount、lostCount
     */
    List<Map<String, Object>> selectAmountDistWinRate(@Param("deptId") Long deptId);

    /**
     * 导出数据查询
     * 按时间范围和部门范围筛选项目明细列表
     * 用于 Excel/PDF 导出功能
     *
     * @param timeStart 时间范围起始，传 null 时不限
     * @param timeEnd   时间范围结束，传 null 时不限
     * @param deptScope 部门范围，逗号分隔部门ID，传 null 时不限
     * @return 项目列表
     */
    List<BidProject> selectExportData(@Param("timeStart") String timeStart,
                                      @Param("timeEnd") String timeEnd,
                                      @Param("deptScope") String deptScope);
}
