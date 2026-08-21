package com.kuaishou.merchandise.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kuaishou.merchandise.product.Product;

import javax.annotation.PostConstruct;

import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ProductFileRepository {
    private final ObjectMapper objectMapper;
    private final Path file = Path.of("data", "products.json");

    public ProductFileRepository(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    void initialize() throws IOException {
        Files.createDirectories(file.getParent());
        if (!Files.exists(file)) {
            Files.writeString(file, "[]");
        }
    }

    public synchronized List<Product> findAll() {
        try {
            return objectMapper.readValue(file.toFile(), new TypeReference<>() {
            });
        } catch (IOException e) {
            throw new IllegalStateException("读取本地商品数据失败", e);
        }
    }

    public synchronized void saveAll(List<Product> products) {
        Path temp = file.resolveSibling("products.json.tmp");
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(temp.toFile(), products);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new IllegalStateException("保存本地商品数据失败", e);
        }
    }
}
