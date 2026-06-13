package com.matai.formula.service.form;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 处理器注册表
 */
@Component
@RequiredArgsConstructor
public class FormProcessorRegistry {

    private final List<FormProcessor> processors;

    public FormProcessor get(String pageKey) {
        Map<String, FormProcessor> map = new HashMap<>();
        FormProcessor generic = null;
        for (FormProcessor processor : processors) {
            if ("*".equals(processor.pageKey())) {
                generic = processor;
                continue;
            }
            map.put(processor.pageKey(), processor);
        }
        return map.getOrDefault(pageKey, generic);
    }
}
