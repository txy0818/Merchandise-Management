package com.kuaishou.merchandise.product;

import java.util.ArrayList;
import java.util.List;

public class ProductTypeSchema {
    private String key;
    private String label;
    private String inputType;
    private boolean required;
    private String placeholder;
    private List<String> options = new ArrayList<>();

    public ProductTypeSchema() {
    }

    public ProductTypeSchema(String key, String label, String inputType, boolean required, String placeholder) {
        this(key, label, inputType, required, placeholder, new ArrayList<>());
    }

    public ProductTypeSchema(String key, String label, String inputType, boolean required, String placeholder,
            List<String> options) {
        this.key = key;
        this.label = label;
        this.inputType = inputType;
        this.required = required;
        this.placeholder = placeholder;
        this.options = options;
    }

    public String getKey() {
        return key;
    }

    public String getLabel() {
        return label;
    }

    public String getInputType() {
        return inputType;
    }

    public boolean isRequired() {
        return required;
    }

    public String getPlaceholder() {
        return placeholder;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public void setInputType(String inputType) {
        this.inputType = inputType;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
    }

    public void setOptions(List<String> options) {
        this.options = options == null ? new ArrayList<>() : options;
    }
}
