package com.kuaishou.merchandise.product;

import com.kuaishou.merchandise.storage.ProductTypeFileRepository;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductTypeServiceTest {
    @Test
    void createsConfigurableTypeWithoutEnum() {
        ProductTypeFileRepository repository = mock(ProductTypeFileRepository.class);
        when(repository.findAll()).thenReturn(Collections.emptyList());
        ProductTypeService service = new ProductTypeService(repository);
        ProductTypeDefinition definition = definition("courseLive", "在线课程");

        ProductTypeDefinition created = service.create(definition);

        assertEquals("courseLive", created.getType());
        verify(repository).saveAll(anyList());
    }

    @Test
    void validatesRequiredDynamicAttribute() {
        ProductTypeFileRepository repository = mock(ProductTypeFileRepository.class);
        ProductTypeDefinition definition = definition("在线课程", "在线课程");
        when(repository.findAll()).thenReturn(List.of(definition));
        ProductTypeService service = new ProductTypeService(repository);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.validate("在线课程", new LinkedHashMap<>()));

        assertEquals("请填写课程名称", error.getMessage());
    }

    @Test
    void validatesEnumAttributeValue() {
        ProductTypeFileRepository repository = mock(ProductTypeFileRepository.class);
        ProductTypeDefinition definition = new ProductTypeDefinition("COURSE", "在线课程", "测试配置",
                Collections.singletonList(new ProductTypeSchema(
                        "courseLevel", "课程等级", "enum", true, "请选择课程等级",
                        List.of("入门", "进阶"))));
        when(repository.findAll()).thenReturn(List.of(definition));
        ProductTypeService service = new ProductTypeService(repository);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.validate("COURSE", Map.of("courseLevel", "专家")));

        assertEquals("课程等级必须选择有效选项", error.getMessage());
    }

    private ProductTypeDefinition definition(String type, String name) {
        return new ProductTypeDefinition(type, name, "测试配置",
                Collections.singletonList(new ProductTypeSchema(
                        "courseName", "课程名称", "text", true, "请输入课程名称")));
    }
}
