package com.example.demo.Enums;


public enum FilterItemsRules {

    MOST_POPULAR("Most popular"),
    LEAST_POPULAR("Least popular"),
    NAME_A_Z("Name: A–Z"),
    NAME_Z_A("Name: Z–A"),
    PRICE_HIGH_LOW("Price: High to low"),
    PRICE_LOW_HIGH("Price: Low to high");

    private final String displayName;

    FilterItemsRules(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}