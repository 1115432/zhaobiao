package com.singulo.agentmanager.server.dto;

import java.util.List;

/**
 * 知识库列表查询条件（DAO / Service 共用）
 */
public class RagKbListQuery {

    /**
     * 按单个 attr 精确筛选（如 global / project / personal），null 表示不筛选
     */
    private String attrEqual;

    /**
     * 多值 IN 筛选，可选
     */
    private List<String> attrIn;

    /**
     * true：仅本人创建 + 全局（列表默认）；false：本租户下可挂载范围（global/project）
     */
    private boolean userScopeFilter = true;

    public String getAttrEqual() {
        return attrEqual;
    }

    public void setAttrEqual(String attrEqual) {
        this.attrEqual = attrEqual;
    }

    public List<String> getAttrIn() {
        return attrIn;
    }

    public void setAttrIn(List<String> attrIn) {
        this.attrIn = attrIn;
    }

    public boolean isUserScopeFilter() {
        return userScopeFilter;
    }

    public void setUserScopeFilter(boolean userScopeFilter) {
        this.userScopeFilter = userScopeFilter;
    }
}
