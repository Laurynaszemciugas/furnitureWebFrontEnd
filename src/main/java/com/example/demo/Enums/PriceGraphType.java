package com.example.demo.Enums;


import com.vaadin.flow.component.icon.VaadinIcon;

public enum PriceGraphType {

    CURRENT_YEAR_RECORDED_PRICES(
            "Current Year Recorded Prices",
            VaadinIcon.CALENDAR,
            "#6366f1"
    ),

    CURRENT_YEAR_DAILY_PRICES(
            "Current Year Daily Prices",
            VaadinIcon.CHART_LINE,
            "#0ea5e9"
    ),

    ALL_YEARS_MIN_AVG_MAX(
            "All Years Min / Avg / Max",
            VaadinIcon.CHART,
            "#10b981"
    );

    private final String displayName;
    private final VaadinIcon icon;
    private final String color;

    PriceGraphType(String displayName, VaadinIcon icon, String color) {
        this.displayName = displayName;
        this.icon = icon;
        this.color = color;
    }

    public String getDisplayName() {
        return displayName;
    }

    public VaadinIcon getIcon() {
        return icon;
    }

    public String getColor() {
        return color;
    }
}
