package com.kuaishou.merchandise.product;

import com.kuaishou.merchandise.storage.ProductTypeFileRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class ProductTypeService {
    private static final Set<String> INPUT_TYPES = Set.of("text", "number", "url", "textarea", "enum");
    private final ProductTypeFileRepository repository;

    public ProductTypeService(ProductTypeFileRepository repository) {
        this.repository = repository;
    }

    public List<ProductTypeDefinition> list() {
        return repository.findAll();
    }

    public synchronized ProductTypeDefinition create(ProductTypeDefinition definition) {
        normalizeAndValidate(definition);
        List<ProductTypeDefinition> all = new ArrayList<>(list());
        if (all.stream().anyMatch(item -> item.getType().equals(definition.getType()))) {
            throw new IllegalArgumentException("商品类型已存在");
        }
        all.add(definition);
        repository.saveAll(all);
        return definition;
    }

    public synchronized ProductTypeDefinition update(String type, ProductTypeDefinition definition) {
        definition.setType(type);
        normalizeAndValidate(definition);
        List<ProductTypeDefinition> all = new ArrayList<>(list());
        all.set(indexOf(all, type), definition);
        repository.saveAll(all);
        return definition;
    }

    public synchronized void delete(String type) {
        List<ProductTypeDefinition> all = new ArrayList<>(list());
        all.remove(indexOf(all, type));
        if (all.isEmpty()) {
            throw new IllegalArgumentException("至少保留一个商品类型");
        }
        repository.saveAll(all);
    }

    public void validate(String type, Map<String, String> attributes) {
        ProductTypeDefinition definition = get(type);
        Map<String, String> values = attributes == null ? Collections.emptyMap() : attributes;
        for (ProductTypeSchema field : definition.getFields()) {
            String value = values.get(field.getKey());
            if (field.isRequired() && (value == null || value.trim().isEmpty())) {
                throw new IllegalArgumentException("请填写" + field.getLabel());
            }
            validateField(field, value);
        }
    }

    private ProductTypeDefinition get(String type) {
        return list().stream().filter(item -> item.getType().equals(type)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("商品类型不存在"));
    }

    private int indexOf(List<ProductTypeDefinition> all, String type) {
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getType().equals(type)) {
                return i;
            }
        }
        throw new NoSuchElementException("商品类型不存在");
    }

    private void normalizeAndValidate(ProductTypeDefinition definition) {
        definition.setType(trim(definition.getType()));
        definition.setDisplayName(trim(definition.getDisplayName()));
        definition.setDescription(trim(definition.getDescription()));
        if (definition.getDisplayName().isEmpty()) {
            definition.setDisplayName(definition.getType());
        }
        if (definition.getType().isEmpty() || definition.getType().length() > 40
                || definition.getType().matches(".*[/\\\\?#].*")) {
            throw new IllegalArgumentException("商品类型需为 1-40 个字符，且不能包含 /、\\、?、#");
        }
        if (definition.getFields().isEmpty()) {
            throw new IllegalArgumentException("至少配置一个属性字段");
        }
        Set<String> keys = new HashSet<>();
        for (ProductTypeSchema field : definition.getFields()) {
            field.setKey(trim(field.getKey()));
            field.setLabel(trim(field.getLabel()));
            field.setInputType(trim(field.getInputType()));
            field.setPlaceholder(trim(field.getPlaceholder()));
            field.setOptions(normalizeOptions(field.getOptions()));
            if (!field.getKey().matches("[a-z][A-Za-z0-9]{1,39}")) {
                throw new IllegalArgumentException("属性 key 需为 2-40 位 camelCase 字符");
            }
            if (!keys.add(field.getKey())) {
                throw new IllegalArgumentException("属性 key 不能重复：" + field.getKey());
            }
            if (field.getLabel().isEmpty()) {
                throw new IllegalArgumentException("属性名称不能为空");
            }
            if (!INPUT_TYPES.contains(field.getInputType())) {
                throw new IllegalArgumentException("不支持的输入类型：" + field.getInputType());
            }
            if ("enum".equals(field.getInputType()) && field.getOptions().isEmpty()) {
                throw new IllegalArgumentException(field.getLabel() + "至少配置一个枚举选项");
            }
        }
    }

    private void validateField(ProductTypeSchema field, String value) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }
        if ("number".equals(field.getInputType())) {
            try {
                if (Double.parseDouble(value) < 0) {
                    throw new IllegalArgumentException(field.getLabel() + "不能小于0");
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(field.getLabel() + "必须为数字");
            }
        }
        if ("url".equals(field.getInputType())
                && !(value.startsWith("http://") || value.startsWith("https://"))) {
            throw new IllegalArgumentException(field.getLabel() + "必须以 http:// 或 https:// 开头");
        }
        if ("enum".equals(field.getInputType()) && !field.getOptions().contains(value)) {
            throw new IllegalArgumentException(field.getLabel() + "必须选择有效选项");
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private List<String> normalizeOptions(List<String> options) {
        if (options == null) {
            return new ArrayList<>();
        }
        List<String> normalized = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String option : options) {
            String value = trim(option);
            if (!value.isEmpty() && seen.add(value)) {
                normalized.add(value);
            }
        }
        return normalized;
    }

}
