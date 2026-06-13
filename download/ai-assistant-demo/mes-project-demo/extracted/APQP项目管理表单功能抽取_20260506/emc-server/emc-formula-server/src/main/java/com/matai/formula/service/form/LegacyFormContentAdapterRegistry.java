package com.matai.formula.service.form;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 旧版表单内容适配器注册表
 */
@Component
@RequiredArgsConstructor
public class LegacyFormContentAdapterRegistry {

    private final List<LegacyFormContentAdapter> adapters;

    public LegacyFormContentAdapter get(String pageKey) {
        LegacyFormContentAdapter generic = null;
        for (LegacyFormContentAdapter adapter : adapters) {
            if ("*".equals(adapter.pageKey())) {
                generic = adapter;
                continue;
            }
            if (adapter.supports(pageKey)) {
                return adapter;
            }
        }
        return generic;
    }
}
