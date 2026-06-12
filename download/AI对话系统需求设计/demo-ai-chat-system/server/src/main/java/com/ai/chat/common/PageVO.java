package com.ai.chat.common;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页封装PageVO<T>
 * 
 * 统一分页响应结构，包含数据列表、总记录数、当前页码、每页条数。
 * 与前端分页组件对齐：pageNum从1开始，pageSize默认10。
 * 所有分页查询接口返回R<PageVO<T>>格式。
 *
 * @param <T> 分页数据项类型
 */
@Data
public class PageVO<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 数据列表 */
    private List<T> list;

    /** 总记录数 */
    private Long total;

    /** 当前页码（从1开始） */
    private Integer pageNum;

    /** 每页条数 */
    private Integer pageSize;

    /**
     * 构建分页对象
     * @param list 数据列表
     * @param total 总记录数
     * @param pageNum 当前页码
     * @param pageSize 每页条数
     */
    public PageVO(List<T> list, Long total, Integer pageNum, Integer pageSize) {
        this.list = list;
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
    }
}
