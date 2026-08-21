package com.kuaishou.merchandise.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kuaishou.merchandise.product.ProductTypeDefinition;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Repository
public class ProductTypeFileRepository {
    private final ObjectMapper objectMapper;
    private final Path file;

    @Autowired
    public ProductTypeFileRepository(ObjectMapper objectMapper) {
        this(objectMapper, Path.of("data", "product-types.json"));
    }

    ProductTypeFileRepository(ObjectMapper objectMapper, Path file) {
        this.objectMapper = objectMapper;
        this.file = file;
    }

    @PostConstruct
    void initialize() throws IOException {
        Files.createDirectories(file.getParent());
        if (!Files.exists(file)) {
            try (var input = new ClassPathResource("default-product-types.json").getInputStream()) {
                Files.copy(input, file);
            }
        }
    }

    public synchronized List<ProductTypeDefinition> findAll() {
        try {
            return objectMapper.readValue(file.toFile(), new TypeReference<>() {
            });
        } catch (IOException e) {
            throw new IllegalStateException("读取本地商品类型配置失败", e);
        }
    }

    public synchronized void saveAll(List<ProductTypeDefinition> definitions) {
        Path temp = file.resolveSibling("product-types.json.tmp");
        try {
            Files.createDirectories(file.getParent());
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(temp.toFile(), definitions);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new IllegalStateException("保存本地商品类型配置失败", e);
        }
    }
}
