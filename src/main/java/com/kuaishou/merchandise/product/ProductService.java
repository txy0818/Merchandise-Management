package com.kuaishou.merchandise.product;

import com.kuaishou.merchandise.storage.ProductFileRepository;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class ProductService {
    private final ProductFileRepository repository;
    private final ProductTypeService productTypeService;

    public ProductService(ProductFileRepository repository, ProductTypeService productTypeService) {
        this.repository = repository;
        this.productTypeService = productTypeService;
    }

    public List<Product> list(ProductStatus status, String productType, String keyword) {
        return repository.findAll().stream().map(this::withCompatibleType)
                .filter(p -> status == null || p.getStatus() == status)
                .filter(p -> productType == null
                        || productType.equals(p.getProductType() == null ? "PHYSICAL" : p.getProductType()))
                .filter(p -> keyword == null || keyword.isBlank() || p.getTitle().contains(keyword) || (
                        p.getShortTitle() != null && p.getShortTitle().contains(keyword)))
                .sorted(Comparator.comparing(Product::getUpdatedAt).reversed())
                .collect(java.util.stream.Collectors.toList());
    }

    public Product get(String id) {
        return repository.findAll().stream().map(this::withCompatibleType).filter(p -> p.getId().equals(id)).findFirst()
                .orElseThrow(() -> new NoSuchElementException("商品不存在"));
    }

    public synchronized Product create(ProductRequest request) {
        Product product = new Product();
        product.setId(UUID.randomUUID().toString());
        product.setCreatedAt(Instant.now());
        apply(product, request);
        persist(product);
        return product;
    }

    public synchronized Product update(String id, ProductRequest request) {
        Product product = get(id);
        apply(product, request);
        persist(product);
        return product;
    }

    public synchronized Product changeStatus(String id, ProductStatus status) {
        Product product = get(id);
        product.setStatus(status);
        product.setUpdatedAt(Instant.now());
        persist(product);
        return product;
    }

    private void apply(Product p, ProductRequest r) {
        productTypeService.validate(r.getProductType(), r.getAttributes());
        p.setProductType(r.getProductType());
        p.setAttributes(r.getAttributes());
        p.setTitle(r.getTitle().trim());
        p.setShortTitle(blankToNull(r.getShortTitle()));
        p.setPrice(r.getPrice());
        p.setDetail(blankToNull(r.getDetail()));
        p.setStock(r.getStock());
        p.setMainImage(r.getMainImage());
        p.setSecondaryImages(r.getSecondaryImages());
        p.setDeliveryMethod(r.getDeliveryMethod());
        p.setReturnPolicy(r.getReturnPolicy());
        p.setStatus(r.getStatus() == null ? ProductStatus.下架 : r.getStatus());
        p.setUpdatedAt(Instant.now());
    }

    public synchronized void deleteType(String type) {
        if (repository.findAll().stream().anyMatch(product -> type.equals(product.getProductType()))) {
            throw new IllegalArgumentException("该类型已被商品使用，不能删除");
        }
        productTypeService.delete(type);
    }

    private void persist(Product product) {
        List<Product> all = new ArrayList<>(repository.findAll());
        all.removeIf(p -> p.getId().equals(product.getId()));
        all.add(product);
        repository.saveAll(all);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private Product withCompatibleType(Product product) {
        if (product.getProductType() == null) {
            product.setProductType("PHYSICAL");
        }
        return product;
    }
}
