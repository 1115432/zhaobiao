package com.matai.formula.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.matai.core.exception.MataiException;
import com.matai.formula.pojo.vo.sheet.TemplateBinding;
import com.matai.formula.pojo.vo.sheet.TemplateDescriptor;
import com.matai.formula.pojo.vo.sheet.TemplateSheet;
import com.matai.formula.service.ITemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 基于 classpath 的模板仓储
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TemplateRepositoryImpl implements ITemplateRepository {

    private static final String MANIFEST_PATH = "apqp-sheet/manifest.json";
    private static final String RESOURCE_ROOT = "apqp-sheet/";

    private final ObjectMapper objectMapper;

    private volatile Map<String, TemplateDescriptor> descriptors;
    private final Map<String, TemplateSheet> templateCache = new ConcurrentHashMap<>();
    private final Map<String, TemplateBinding> bindingCache = new ConcurrentHashMap<>();

    @Override
    public boolean supports(String pageKey) {
        return pageKey != null && loadDescriptorMap().containsKey(pageKey);
    }

    @Override
    public TemplateDescriptor loadDescriptor(String pageKey) {
        TemplateDescriptor descriptor = loadDescriptorMap().get(pageKey);
        if (descriptor == null) {
            throw new MataiException("未找到标准页模板配置，pageKey: " + pageKey);
        }
        return descriptor;
    }

    @Override
    public TemplateSheet loadTemplate(String pageKey) {
        return templateCache.computeIfAbsent(pageKey, key -> {
            TemplateDescriptor descriptor = loadDescriptor(key);
            return readJson(descriptor.getTemplate(), TemplateSheet.class);
        });
    }

    @Override
    public TemplateBinding loadBinding(String pageKey) {
        return bindingCache.computeIfAbsent(pageKey, key -> {
            TemplateDescriptor descriptor = loadDescriptor(key);
            return readJson(descriptor.getBinding(), TemplateBinding.class);
        });
    }

    @Override
    public List<TemplateDescriptor> listDescriptors() {
        return new ArrayList<>(loadDescriptorMap().values());
    }

    private Map<String, TemplateDescriptor> loadDescriptorMap() {
        if (descriptors != null) {
            return descriptors;
        }
        synchronized (this) {
            if (descriptors != null) {
                return descriptors;
            }
            List<TemplateDescriptor> list = readJson(MANIFEST_PATH, new TypeReference<List<TemplateDescriptor>>() {});
            Map<String, TemplateDescriptor> map = new ConcurrentHashMap<>();
            list.forEach(item -> {
                item.setTemplate(normalizeResourcePath(item.getTemplate()));
                item.setBinding(normalizeResourcePath(item.getBinding()));
                map.put(item.getPageKey(), item);
            });
            descriptors = Collections.unmodifiableMap(map);
            return descriptors;
        }
    }

    private String normalizeResourcePath(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            return resourcePath;
        }
        String normalized = resourcePath.replace("\\", "/");
        if (normalized.startsWith(RESOURCE_ROOT)) {
            return normalized;
        }
        return RESOURCE_ROOT + normalized;
    }

    private <T> T readJson(String resourcePath, Class<T> clazz) {
        try (InputStream inputStream = new ClassPathResource(resourcePath).getInputStream()) {
            return objectMapper.readValue(inputStream, clazz);
        } catch (IOException e) {
            log.error("读取模板资源失败: {}", resourcePath, e);
            throw new MataiException("读取模板资源失败: " + resourcePath);
        }
    }

    private <T> T readJson(String resourcePath, TypeReference<T> typeReference) {
        try (InputStream inputStream = new ClassPathResource(resourcePath).getInputStream()) {
            return objectMapper.readValue(inputStream, typeReference);
        } catch (IOException e) {
            log.error("读取模板资源失败: {}", resourcePath, e);
            throw new MataiException("读取模板资源失败: " + resourcePath);
        }
    }
}
