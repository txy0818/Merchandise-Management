package com.kuaishou.merchandise.product;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProductRequest {
    @NotBlank(message = "商品标题不能为空")
    @Size(max = 60, message = "商品标题不能超过60个字")
    private String title;
    @Size(max = 120, message = "商品短标题不能超过120个字")
    private String shortTitle;
    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.00", message = "价格不能小于0")
    private BigDecimal price;
    @Size(max = 2000, message = "商品详情不能超过2000个字")
    private String detail;
    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能小于0")
    @Max(value = Integer.MAX_VALUE, message = "库存值无效")
    private Integer stock;
    @NotBlank(message = "请上传商品主图")
    private String mainImage;
    @Size(max = 5, message = "商品副图最多5张")
    private List<String> secondaryImages = new ArrayList<>();
    @NotNull(message = "请选择发货方式")
    private DeliveryMethod deliveryMethod;
    @NotNull(message = "请选择退货规则")
    private ReturnPolicy returnPolicy;
    private ProductStatus status = ProductStatus.下架;
    @NotBlank(message = "请选择商品类型")
    private String productType = "PHYSICAL";
    private Map<String, String> attributes = new LinkedHashMap<>();

    public String getTitle() {
        return title;
    }

    public void setTitle(String v) {
        title = v;
    }

    public String getShortTitle() {
        return shortTitle;
    }

    public void setShortTitle(String v) {
        shortTitle = v;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal v) {
        price = v;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String v) {
        detail = v;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer v) {
        stock = v;
    }

    public String getMainImage() {
        return mainImage;
    }

    public void setMainImage(String v) {
        mainImage = v;
    }

    public List<String> getSecondaryImages() {
        return secondaryImages;
    }

    public void setSecondaryImages(List<String> v) {
        secondaryImages = v;
    }

    public DeliveryMethod getDeliveryMethod() {
        return deliveryMethod;
    }

    public void setDeliveryMethod(DeliveryMethod v) {
        deliveryMethod = v;
    }

    public ReturnPolicy getReturnPolicy() {
        return returnPolicy;
    }

    public void setReturnPolicy(ReturnPolicy v) {
        returnPolicy = v;
    }

    public ProductStatus getStatus() {
        return status;
    }

    public void setStatus(ProductStatus v) {
        status = v;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(String v) {
        productType = v;
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }

    public void setAttributes(Map<String, String> v) {
        attributes = v == null ? new LinkedHashMap<>() : v;
    }
}
