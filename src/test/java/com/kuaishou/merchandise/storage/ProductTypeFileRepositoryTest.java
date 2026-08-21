package com.kuaishou.merchandise.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kuaishou.merchandise.product.ProductTypeDefinition;
import com.kuaishou.merchandise.product.ProductTypeSchema;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductTypeFileRepositoryTest {
    @TempDir
    Path tempDir;

    @Test
    void writesAndReadsTypeDefinitionsFromJsonFile() throws Exception {
        Path file = tempDir.resolve("data/product-types.json");
        ProductTypeFileRepository repository = new ProductTypeFileRepository(new ObjectMapper(), file);
        repository.initialize();
        assertEquals(3, repository.findAll().size());
        repository.saveAll(Collections.singletonList(new ProductTypeDefinition(
                "COURSE", "在线课程", "测试配置",
                Collections.singletonList(new ProductTypeSchema(
                        "courseName", "课程名称", "text", true, "请输入课程名称")))));

        assertEquals("COURSE", repository.findAll().get(0).getType());
        assertTrue(Files.readString(file).contains("courseName"));
    }
}
