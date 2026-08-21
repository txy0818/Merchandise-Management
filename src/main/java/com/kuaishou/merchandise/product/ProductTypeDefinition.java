package com.kuaishou.merchandise.product;

import java.util.ArrayList;
import java.util.List;

public class ProductTypeDefinition {
    private String type;
    private String displayName;
    private String description;
    private List<ProductTypeSchema> fields = new ArrayList<>();

    public ProductTypeDefinition() {
    }

    public ProductTypeDefinition(String type, String displayName, String description,
            List<ProductTypeSchema> fields) {
        this.type = type;
        this.displayName = displayName;
        this.description = description;
        this.fields = fields;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<ProductTypeSchema> getFields() {
        return fields;
    }

    public void setFields(List<ProductTypeSchema> fields) {
        this.fields = fields == null ? new ArrayList<>() : fields;
    }
}
