package com.example.demo.Common.Logic;

import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.DTOS.Common.GraphDataStringValue;
import com.example.demo.Enums.PriceGraphType;
import com.example.demo.Services.Material.MaterialService;
import com.example.demo.Services.Products.ProductService;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommonGraphs {



    CommonComponents commonComponents;
    Common common;
    ProductService productService;
    MaterialService materialService;

    public CommonGraphs(CommonComponents commonComponents, Common common, ProductService productService, MaterialService materialService) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.productService = productService;
        this.materialService = materialService;
    }



    public Div productPriceTracker(Long productId, Long multiVariantId) {




        ComboBox<PriceGraphType> chooseDifferent =
                new ComboBox<>("Analytics");

        chooseDifferent.setItems(PriceGraphType.values());
        chooseDifferent.setValue(PriceGraphType.ALL_YEARS_MIN_AVG_MAX);
        chooseDifferent.setWidth("350px");
        chooseDifferent.setItemLabelGenerator(PriceGraphType::getDisplayName);
        chooseDifferent.setRenderer(new ComponentRenderer<>(type -> {

            HorizontalLayout h = new HorizontalLayout();

            Span name = new Span(type.getDisplayName());
            name.addClassName("stat-example");


            h.add(
                    commonComponents.iconCrafter(type.getIcon(),"25px",type.getColor()),
                    name
            );


            return h;
        }));


        Div chartDiv = new Div();
        chartDiv.setWidth("100%");
        chartDiv.setHeight("540px");



        // Header
        HorizontalLayout header = new HorizontalLayout();
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.END);




        header.add(chooseDifferent);

        // Statistics container
        Div statistics = new Div();

        statistics.getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "repeat(3, minmax(0, 1fr))")
                .set("gap", "12px")
                .set("margin-bottom", "20px");

        // Chart container
        Div chartArea = new Div();

        chartArea.setWidth("100%");
        chartArea.setHeight("335px");

        chartArea.getStyle()
                .set("position", "relative")
                .set("background", "#f8fbff")
                .set("border", "1px solid #e0ecff")
                .set("border-radius", "12px")
                .set("padding", "12px")
                .set("box-sizing", "border-box");

        chartDiv.add(header, statistics, chartArea);

        // Initialize chart data
        List<GraphDataStringValue> initialList =
                productService.getProductPriceTrackerInfo(
                        chooseDifferent.getValue(),productId,multiVariantId
                );

        // JavaScript chart initialization
        String initializeChart = """
    const host = this;

    host.innerHTML = `
        <canvas style="width:100%;height:100%;"></canvas>
    `;

    const ctx = host.querySelector("canvas").getContext("2d");

    if (host.priceChart) {
        host.priceChart.destroy();
    }

    host.priceChart = new Chart(ctx, {
        type: "line",

        data: {
            labels: $0,

            datasets: [{
                label: "Product Price",
                data: $1,

                borderColor: "#4169e1",
                borderWidth: 3,

                backgroundColor: (context) => {
                    const chart = context.chart;
                    const {ctx, chartArea} = chart;

                    if (!chartArea) return "rgba(65, 105, 225, 0.14)";

                    const gradient = ctx.createLinearGradient(
                        0,
                        chartArea.top,
                        0,
                        chartArea.bottom
                    );

                    gradient.addColorStop(0, "rgba(65, 105, 225, 0.28)");
                    gradient.addColorStop(0.7, "rgba(65, 105, 225, 0.08)");
                    gradient.addColorStop(1, "rgba(255, 255, 255, 0.0)");

                    return gradient;
                },

                fill: true,
                tension: 0.35,
                pointRadius: 3.5,
                pointHoverRadius: 7,
                pointBackgroundColor: "#4169e1",
                pointHoverBackgroundColor: "#1e40af",
                pointBorderColor: "#ffffff",
                pointBorderWidth: 2,
                pointHoverBorderWidth: 3,
                spanGaps: true
            }]
        },

        options: {
            responsive: true,
            maintainAspectRatio: false,

            interaction: {
                intersect: false,
                mode: "index"
            },

            animation: {
                duration: 900,
                easing: "easeOutQuart"
            },

            transitions: {
                active: {
                    animation: {
                        duration: 200
                    }
                }
            },

            plugins: {
                legend: {
                    display: true,
                    position: "top",
                    align: "start",
                    labels: {
                        color: "#1e293b",
                        usePointStyle: true,
                        pointStyle: "circle",
                        boxWidth: 10,
                        boxHeight: 10,
                        padding: 16,
                        font: {
                            size: 12,
                            weight: "600"
                        }
                    }
                },

                tooltip: {
                    backgroundColor: "#ffffff",
                    titleColor: "#1e40af",
                    bodyColor: "#0f172a",
                    borderColor: "#bfdbfe",
                    borderWidth: 1,
                    padding: 12,
                    cornerRadius: 10,
                    displayColors: true,
                    boxWidth: 8,
                    boxHeight: 8,
                    usePointStyle: true,

                    callbacks: {
                        label: (context) =>
                            " " + context.dataset.label + ": " + Number(context.parsed.y).toLocaleString(
                                undefined,
                                {maximumFractionDigits: 2}
                            )
                    }
                }
            },

            scales: {
                x: {
                    grid: {
                        display: false
                    },

                    border: {
                        display: false
                    },

                    ticks: {
                        color: "#475569",
                        maxRotation: 0,
                        autoSkip: true,
                        maxTicksLimit: 12,
                        font: {
                            size: 11
                        }
                    }
                },

                y: {
                    beginAtZero: false,

                    grid: {
                        color: "rgba(65, 105, 225, 0.10)",
                        drawBorder: false
                    },

                    border: {
                        display: false,
                        dash: [4, 4]
                    },

                    ticks: {
                        color: "#475569",
                        padding: 10,
                        font: {
                            size: 11
                        },
                        callback: (value) =>
                            Number(value).toLocaleString(undefined, {
                                maximumFractionDigits: 2
                            })
                    }
                }
            }
        }
    });
    """;

        // Update chart data
        java.util.function.Consumer<List<GraphDataStringValue>> updateChart =
                list -> {

                    List<String> labels = list.stream()
                            .map(GraphDataStringValue::getDate)
                            .toList();

                    List<Double> values = list.stream()
                            .map(GraphDataStringValue::getValue)
                            .toList();

                    // Update chart
                    chartArea.getElement().executeJs("""
                const chart = this.priceChart;

                if (!chart) return;

                chart.data.labels = $0;
                chart.data.datasets[0].data = $1;

                chart.update();
                """, labels, values);

                    // Update statistics
                    statistics.getElement().executeJs("""
                const values = $0.filter(v =>
                    v !== null && Number.isFinite(Number(v))
                ).map(Number);

                const average = values.length
                    ? values.reduce((a, b) => a + b, 0) / values.length
                    : 0;

                const highest = values.length
                    ? Math.max(...values)
                    : 0;

                const latest = values.length
                    ? values[values.length - 1]
                    : 0;

                const format = value =>
                    value.toLocaleString(undefined, {
                        maximumFractionDigits: 2
                    });

                const cards = [
                    { label: "Average", value: average },
                    { label: "Highest", value: highest },
                    { label: "Latest", value: latest }
                ];

                this.innerHTML = "";

                cards.forEach(card => {
                    const item = document.createElement("div");

                    item.style.padding = "12px 16px";
                    item.style.borderRadius = "12px";
                    item.style.background = "#f8fbff";
                    item.style.border = "1px solid #dbeafe";
                    item.style.borderLeft = "4px solid #4169e1";

                    const label = document.createElement("div");
                    label.textContent = card.label;
                    label.style.fontSize = "12px";
                    label.style.fontWeight = "600";
                    label.style.color = "#4169e1";
                    label.style.marginBottom = "4px";

                    const value = document.createElement("div");
                    value.textContent = format(card.value);
                    value.style.fontSize = "20px";
                    value.style.fontWeight = "700";
                    value.style.color = "#0f172a";

                    item.append(label, value);
                    this.appendChild(item);
                });
                """, values);
                };

        // Initial chart
        List<String> initialLabels = initialList.stream()
                .map(GraphDataStringValue::getDate)
                .toList();

        List<Double> initialValues = initialList.stream()
                .map(GraphDataStringValue::getValue)
                .toList();

        chartArea.getElement().executeJs(
                initializeChart,
                initialLabels,
                initialValues
        );

        // Initial statistics
        updateChart.accept(initialList);

        // Change graph type
        chooseDifferent.addValueChangeListener(event -> {

            if (!event.isFromClient() || event.getValue() == null) {
                return;
            }

            List<GraphDataStringValue> newList =
                    productService.getProductPriceTrackerInfo(
                            event.getValue(),productId,multiVariantId
                    );

            updateChart.accept(newList);
        });

        return chartDiv;
    }




    public Div materialPriceTracker(Long materialId) {

        ComboBox<PriceGraphType> chooseDifferent =
                new ComboBox<>("Analytics");

        chooseDifferent.setItems(PriceGraphType.values());
        chooseDifferent.setValue(PriceGraphType.ALL_YEARS_MIN_AVG_MAX);
        chooseDifferent.setItemLabelGenerator(PriceGraphType::getDisplayName);
        chooseDifferent.setWidth("350px");

        chooseDifferent.setRenderer(new ComponentRenderer<>(type -> {

            HorizontalLayout h = new HorizontalLayout();

            Span name = new Span(type.getDisplayName());
            name.addClassName("stat-example");


            h.add(
                    commonComponents.iconCrafter(type.getIcon(),"25px",type.getColor()),
                    name
            );


            return h;
        }));


        Div chartDiv = new Div();
        chartDiv.setWidth("100%");
        chartDiv.setHeight("540px");



        // Header
        Div header = new Div();
        header.getStyle()
                .set("display", "flex")
                .set("justify-content", "space-between")
                .set("align-items", "center")
                .set("flex-wrap", "wrap")
                .set("gap", "15px")
                .set("margin-bottom", "20px");

        Div heading = new Div();

        heading.getStyle()
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("gap", "4px");

        Span title = new Span("Price analytics");

        title.getStyle()
                .set("font-size", "20px")
                .set("font-weight", "700")
                .set("color", "#0f172a");

        Span subtitle = new Span("Track how product prices change over time");

        subtitle.getStyle()
                .set("font-size", "13px")
                .set("color", "#475569");

        heading.add(title, subtitle);

        header.add(heading, chooseDifferent);

        // Statistics container
        Div statistics = new Div();

        statistics.getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "repeat(3, minmax(0, 1fr))")
                .set("gap", "12px")
                .set("margin-bottom", "20px");

        // Chart container
        Div chartArea = new Div();

        chartArea.setWidth("100%");
        chartArea.setHeight("335px");

        chartArea.getStyle()
                .set("position", "relative")
                .set("background", "#f8fbff")
                .set("border", "1px solid #e0ecff")
                .set("border-radius", "12px")
                .set("padding", "12px")
                .set("box-sizing", "border-box");

        chartDiv.add(header, statistics, chartArea);

        // Initialize chart data
        List<GraphDataStringValue> initialList =
                materialService.getMaterialPriceTrackerInfo(
                        chooseDifferent.getValue(),materialId
                );

        // JavaScript chart initialization
        String initializeChart = """
    const host = this;

    host.innerHTML = `
        <canvas style="width:100%;height:100%;"></canvas>
    `;

    const ctx = host.querySelector("canvas").getContext("2d");

    if (host.priceChart) {
        host.priceChart.destroy();
    }

    host.priceChart = new Chart(ctx, {
        type: "line",

        data: {
            labels: $0,

            datasets: [{
                label: "Product Price",
                data: $1,

                borderColor: "#4169e1",
                borderWidth: 3,

                backgroundColor: (context) => {
                    const chart = context.chart;
                    const {ctx, chartArea} = chart;

                    if (!chartArea) return "rgba(65, 105, 225, 0.14)";

                    const gradient = ctx.createLinearGradient(
                        0,
                        chartArea.top,
                        0,
                        chartArea.bottom
                    );

                    gradient.addColorStop(0, "rgba(65, 105, 225, 0.28)");
                    gradient.addColorStop(0.7, "rgba(65, 105, 225, 0.08)");
                    gradient.addColorStop(1, "rgba(255, 255, 255, 0.0)");

                    return gradient;
                },

                fill: true,
                tension: 0.35,
                pointRadius: 3.5,
                pointHoverRadius: 7,
                pointBackgroundColor: "#4169e1",
                pointHoverBackgroundColor: "#1e40af",
                pointBorderColor: "#ffffff",
                pointBorderWidth: 2,
                pointHoverBorderWidth: 3,
                spanGaps: true
            }]
        },

        options: {
            responsive: true,
            maintainAspectRatio: false,

            interaction: {
                intersect: false,
                mode: "index"
            },

            animation: {
                duration: 900,
                easing: "easeOutQuart"
            },

            transitions: {
                active: {
                    animation: {
                        duration: 200
                    }
                }
            },

            plugins: {
                legend: {
                    display: true,
                    position: "top",
                    align: "start",
                    labels: {
                        color: "#1e293b",
                        usePointStyle: true,
                        pointStyle: "circle",
                        boxWidth: 10,
                        boxHeight: 10,
                        padding: 16,
                        font: {
                            size: 12,
                            weight: "600"
                        }
                    }
                },

                tooltip: {
                    backgroundColor: "#ffffff",
                    titleColor: "#1e40af",
                    bodyColor: "#0f172a",
                    borderColor: "#bfdbfe",
                    borderWidth: 1,
                    padding: 12,
                    cornerRadius: 10,
                    displayColors: true,
                    boxWidth: 8,
                    boxHeight: 8,
                    usePointStyle: true,

                    callbacks: {
                        label: (context) =>
                            " " + context.dataset.label + ": " + Number(context.parsed.y).toLocaleString(
                                undefined,
                                {maximumFractionDigits: 2}
                            )
                    }
                }
            },

            scales: {
                x: {
                    grid: {
                        display: false
                    },

                    border: {
                        display: false
                    },

                    ticks: {
                        color: "#475569",
                        maxRotation: 0,
                        autoSkip: true,
                        maxTicksLimit: 12,
                        font: {
                            size: 11
                        }
                    }
                },

                y: {
                    beginAtZero: false,

                    grid: {
                        color: "rgba(65, 105, 225, 0.10)",
                        drawBorder: false
                    },

                    border: {
                        display: false,
                        dash: [4, 4]
                    },

                    ticks: {
                        color: "#475569",
                        padding: 10,
                        font: {
                            size: 11
                        },
                        callback: (value) =>
                            Number(value).toLocaleString(undefined, {
                                maximumFractionDigits: 2
                            })
                    }
                }
            }
        }
    });
    """;

        // Update chart data
        java.util.function.Consumer<List<GraphDataStringValue>> updateChart =
                list -> {

                    List<String> labels = list.stream()
                            .map(GraphDataStringValue::getDate)
                            .toList();

                    List<Double> values = list.stream()
                            .map(GraphDataStringValue::getValue)
                            .toList();

                    // Update chart
                    chartArea.getElement().executeJs("""
                const chart = this.priceChart;

                if (!chart) return;

                chart.data.labels = $0;
                chart.data.datasets[0].data = $1;

                chart.update();
                """, labels, values);

                    // Update statistics
                    statistics.getElement().executeJs("""
                const values = $0.filter(v =>
                    v !== null && Number.isFinite(Number(v))
                ).map(Number);

                const average = values.length
                    ? values.reduce((a, b) => a + b, 0) / values.length
                    : 0;

                const highest = values.length
                    ? Math.max(...values)
                    : 0;

                const latest = values.length
                    ? values[values.length - 1]
                    : 0;

                const format = value =>
                    value.toLocaleString(undefined, {
                        maximumFractionDigits: 2
                    });

                const cards = [
                    { label: "Average", value: average },
                    { label: "Highest", value: highest },
                    { label: "Latest", value: latest }
                ];

                this.innerHTML = "";

                cards.forEach(card => {
                    const item = document.createElement("div");

                    item.style.padding = "12px 16px";
                    item.style.borderRadius = "12px";
                    item.style.background = "#f8fbff";
                    item.style.border = "1px solid #dbeafe";
                    item.style.borderLeft = "4px solid #4169e1";

                    const label = document.createElement("div");
                    label.textContent = card.label;
                    label.style.fontSize = "12px";
                    label.style.fontWeight = "600";
                    label.style.color = "#4169e1";
                    label.style.marginBottom = "4px";

                    const value = document.createElement("div");
                    value.textContent = format(card.value);
                    value.style.fontSize = "20px";
                    value.style.fontWeight = "700";
                    value.style.color = "#0f172a";

                    item.append(label, value);
                    this.appendChild(item);
                });
                """, values);
                };

        // Initial chart
        List<String> initialLabels = initialList.stream()
                .map(GraphDataStringValue::getDate)
                .toList();

        List<Double> initialValues = initialList.stream()
                .map(GraphDataStringValue::getValue)
                .toList();

        chartArea.getElement().executeJs(
                initializeChart,
                initialLabels,
                initialValues
        );

        // Initial statistics
        updateChart.accept(initialList);

        // Change graph type
        chooseDifferent.addValueChangeListener(event -> {

            if (!event.isFromClient() || event.getValue() == null) {
                return;
            }

            List<GraphDataStringValue> newList =
                    materialService.getMaterialPriceTrackerInfo(
                            event.getValue(),
                            materialId
                    );

            updateChart.accept(newList);
        });

        return chartDiv;
    }








}
