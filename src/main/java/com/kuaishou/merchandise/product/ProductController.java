package com.kuaishou.merchandise.product;

import javax.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService service;
    private final ProductTypeService productTypeService;

    public ProductController(ProductService service, ProductTypeService productTypeService) {
        this.service = service;
        this.productTypeService = productTypeService;
    }

    @GetMapping("/types")
    public List<ProductTypeDefinition> types() {
        return productTypeService.list();
    }

    @PostMapping("/types")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductTypeDefinition createType(@RequestBody ProductTypeDefinition definition) {
        return productTypeService.create(definition);
    }

    @PutMapping("/types/{type}")
    public ProductTypeDefinition updateType(@PathVariable String type,
            @RequestBody ProductTypeDefinition definition) {
        return productTypeService.update(type, definition);
    }

    @DeleteMapping("/types/{type}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteType(@PathVariable String type) {
        service.deleteType(type);
    }

    @GetMapping
    public List<Product> list(@RequestParam(required = false) ProductStatus status,
            @RequestParam(required = false) String productType, @RequestParam(required = false) String keyword) {
        return service.list(status, productType, keyword);
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable String id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody ProductRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable String id, @Valid @RequestBody ProductRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/status")
    public Product status(@PathVariable String id, @RequestBody Map<String, ProductStatus> body) {
        if (body.get("status") == null) {
            throw new IllegalArgumentException("状态不能为空");
        }
        return service.changeStatus(id, body.get("status"));
    }
}
