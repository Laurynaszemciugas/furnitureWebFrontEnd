package com.example.demo.Pages.ClientPages;

import com.example.demo.ClientUIUpdater;
import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.SessionCrafter;
import com.example.demo.Common.Paganation;
import com.example.demo.DTOS.Client.ClientCategorys;
import com.example.demo.DTOS.Client.ProductsClients;
import com.example.demo.Enums.Category;
import com.example.demo.Enums.FilterItemsRules;
import com.example.demo.Enums.Stock;
import com.example.demo.FilterDTO.Client.ClientProductsFilter;
import com.example.demo.FilterDTO.Material.MaterialFilterHolder;
import com.example.demo.MainLayouts.Client.ClientMainLayout;
import com.example.demo.Pages.ClientPages.Components.ProductUI;
import com.example.demo.Services.Products.ProductService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.details.DetailsVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.component.slider.IntegerRangeSlider;
import com.vaadin.flow.component.slider.IntegerRangeSliderValue;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import org.jetbrains.kotlin.it.unimi.dsi.fastutil.doubles.A;


import java.util.*;
import java.util.concurrent.CompletableFuture;

@Route(value = "ClientProducts/:Prompt/:Category" , layout = ClientMainLayout.class)
public class ClientProducts extends VerticalLayout implements BeforeEnterObserver {


    CommonComponents commonComponents;
    Common common;
    ProductUI productUI;
    SessionCrafter sessionCrafter;

    ProductService productService;

    Paganation paganation;

    ClientUIUpdater clientUIUpdater;

    // client pages filters

    ClientProductsFilter clientProductsFilter = new ClientProductsFilter();


    VerticalLayout productMemory = new VerticalLayout();


    // filter memory
    VerticalLayout filterHolder = new VerticalLayout();


    Button mobileFilterButton = new Button(
            "Filters",
            VaadinIcon.FILTER.create()
    );




    Dialog mobileFilterDialog = new Dialog();


    String category = null;
    String prompt = "";

    HorizontalLayout topLayerMemory = new HorizontalLayout();


    public ClientProducts(CommonComponents commonComponents, Common common, ProductUI productUI, ProductService productService,ClientUIUpdater clientUIUpdater) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.productUI = productUI;
        this.productService = productService;
        this.paganation = new Paganation();
        this.sessionCrafter = new SessionCrafter();
        this.clientUIUpdater = clientUIUpdater;


        setPadding(false);
        setSpacing(false);
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);


        addClassName("animation-page");


        filterHolder.removeAll();

        filterHolder.setSpacing(false);
        filterHolder.setPadding(false);

        // default settings
        productMemory.setPadding(false);

        mobileFilterButton.addClassName("mobile");
        mobileFilterButton.addThemeVariants(ButtonVariant.PRIMARY);

        mobileFilterDialog.setHeaderTitle("Filters");
        mobileFilterDialog.setWidth("90vw");
        mobileFilterDialog.setMaxWidth("450px");
        mobileFilterDialog.setMaxHeight("90vh");

        VerticalLayout dialogFilters = new VerticalLayout();
        dialogFilters.setPadding(false);
        dialogFilters.setWidthFull();


// Build filters inside dialog


// Open dialog when button is clicked
        mobileFilterButton.addClickListener(e ->
                mobileFilterDialog.open()
        );

        clientUIUpdater.setUpdateProducts(e->{
            updateProducts();
        });

    }

    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {

        removeAll();


        //extract data from the url
        prompt = beforeEnterEvent.getRouteParameters().get("Prompt").orElse("All");
        category = beforeEnterEvent.getRouteParameters().get("Category").orElse("All");

        boolean hasPreMadeFilters = !prompt.equals("All") ||  !category.equals("All");

        if(hasPreMadeFilters) {


            clientProductsFilter = new ClientProductsFilter();

            prompt = common.capitalize(prompt);
            category = common.capitalize(category);


            clientProductsFilter.setPrompt(prompt);
            List<String> cate = new ArrayList<>();
            cate.add(
                    category
            );
            clientProductsFilter.setCategories(cate);
        }
        else {

            //extract filters
            clientProductsFilter = sessionCrafter.extractSession("ClientProducts", ClientProductsFilter.class) == null ?
                    new ClientProductsFilter() :
                    sessionCrafter.extractSession("ClientProducts", ClientProductsFilter.class);
        }

        filterHolder.removeAll();
        filterHolder.add(filteringLayout());

        mobileFilterDialog.removeAll();
        mobileFilterDialog.add(filteringLayout());
        topLayerMemory = topLayerOfProductDisplay();

        add(mainLayout());


    }



    public VerticalLayout mainLayout() {




        VerticalLayout verticalLayout = new VerticalLayout();
        verticalLayout.setMaxWidth("1650px");
        verticalLayout.getStyle().set("margin-top", "5px");



        verticalLayout.add(
            leftRightHolder()
        );




        return verticalLayout;
    }



    public HorizontalLayout leftRightHolder(){





        HorizontalLayout holder = new HorizontalLayout();
        holder.addClassName("layout-flex");
        holder.setWidthFull();


        VerticalLayout left = new VerticalLayout();
        left.setPadding(false);
        left.addClassName("island");
        left.addClassName("desktop");
        left.setWidth("350px");


        // add the filters
        filteringLayout();
        left.add(
                filterHolder
        );


        VerticalLayout right = new VerticalLayout();
        right.setPadding(false);
        right.setWidth("100px");


        // update products
        updateProducts();

        right.add(
                mobileFilterButton, // mobile item
                productMemory
        );


        holder.add(left, right);
        holder.expand(right);

        return holder;

    }

    public VerticalLayout filteringLayout(){

        // clear all to stop dublicates


        VerticalLayout main = new VerticalLayout();



        // =====================================================
        // first part filter name and reset button
        // =====================================================

        HorizontalLayout resetHolder = new HorizontalLayout();
        resetHolder.setJustifyContentMode(JustifyContentMode.BETWEEN);
        resetHolder.setAlignItems(Alignment.CENTER);
        resetHolder.setWidthFull();

        Button resetFilters = new Button("Reset all");
        resetFilters.addThemeVariants(ButtonVariant.TERTIARY);
        resetFilters.addClickListener(e->{

            UI.getCurrent().getPage().getHistory().replaceState(
                    null,
                    "/ClientProducts/All/All"
            );




            // reset filter layout
            filteringLayout();

            // reset filter
            clientProductsFilter = new ClientProductsFilter();

            // reset sorter
            topLayerMemory.removeAll();
            topLayerMemory = topLayerOfProductDisplay();

            // reload data
            updateProducts();

            filterHolder.removeAll();
            filterHolder.add(filteringLayout());

            mobileFilterDialog.removeAll();
            mobileFilterDialog.add(filteringLayout());

        });

        resetHolder.add(
                new HorizontalLayout(
                        commonComponents.iconCrafter(VaadinIcon.FILTER,"25px","RoyalBlue"),
                        commonComponents.spanCrafter("Filters","stat-example-bold")),
                resetFilters

        );

        // =====================================================
        // category selection
        // =====================================================

        Accordion accordion = new Accordion();
        accordion.setWidthFull();

        AccordionPanel categoryPanel = accordion.add("Category", categoryFilterBuilder());
        categoryPanel.addThemeVariants(DetailsVariant.REVERSE);


        // =====================================================
        // price selection
        // =====================================================

        Accordion accordion2 = new Accordion();
        accordion2.setWidthFull();

        AccordionPanel pricePanel = accordion2.add("Price", RangeSliderBasic());
        pricePanel.addThemeVariants(DetailsVariant.REVERSE);

        // =====================================================
        // Material selection
        // =====================================================

        Accordion accordion3 = new Accordion();
        accordion3.setWidthFull();

        AccordionPanel materialPanel = accordion3.add("Material", materialFilterBuilder());
        materialPanel.addThemeVariants(DetailsVariant.REVERSE);


        // =====================================================
        // color selection
        // =====================================================

        Accordion accordion4 = new Accordion();
        accordion4.setWidthFull();

        AccordionPanel colorPanel = accordion4.add("Colors", colorsFilterBuilder());
        colorPanel.addThemeVariants(DetailsVariant.REVERSE);



        // =====================================================
        // discount selection
        // =====================================================

        Accordion accordion6 = new Accordion();
        accordion6.setWidthFull();

        AccordionPanel discountPanel = accordion6.add("Discount", discountFilterBuilder());
        discountPanel.addThemeVariants(DetailsVariant.REVERSE);



        // =====================================================
        // availability selection
        // =====================================================

        Accordion accordion5 = new Accordion();
        accordion5.setWidthFull();

        AccordionPanel availabilityPanel = accordion5.add("Availability", stockFilterBuilder());
        availabilityPanel.addThemeVariants(DetailsVariant.REVERSE);


        // =====================================================
        // review selection
        // =====================================================

        Accordion accordion7 = new Accordion();
        accordion7.setWidthFull();

        AccordionPanel reviewPanel = accordion7.add("Review (stars)", reviewFilterBuilder());
        reviewPanel.addThemeVariants(DetailsVariant.REVERSE);







        // Apply filters
        Button applyFilters = new Button("Apply filters");
        applyFilters.setWidthFull();
        applyFilters.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        applyFilters.addClickListener(e->{

            UI.getCurrent().getPage().getHistory().replaceState(
                    null,
                    "/ClientProducts/All/All"
            );

            updateProducts();

        });




        main.addClassName("layout-aslong");
        main.add(
                resetHolder,
                commonComponents.lineCrafter("100%"),
                accordion,
                commonComponents.lineCrafter("100%"),
                accordion2,
                commonComponents.lineCrafter("100%"),
                accordion3,
                commonComponents.lineCrafter("100%"),
                accordion4,
                commonComponents.lineCrafter("100%"),
                accordion6,
                commonComponents.lineCrafter("100%"),
                accordion5,
                commonComponents.lineCrafter("100%"),
                accordion7,
                commonComponents.lineCrafter("100%"),
                applyFilters

        );

        return main;

    }



    public VerticalLayout reviewFilterBuilder(){

        VerticalLayout reviewHolder =  new VerticalLayout();
        reviewHolder.setPadding(false);

        RadioButtonGroup<String> checkboxGroup = new RadioButtonGroup<>();

        checkboxGroup.setItems("1","2","3","4","5","All");


        // default choice

        if(clientProductsFilter.getStars().equals("All")) {
            checkboxGroup.setValue("All");
        }
        else{
            checkboxGroup.setValue(clientProductsFilter.getStars());
        }


        checkboxGroup.addValueChangeListener(e->{

            clientProductsFilter.setStars(e.getValue());

        });


        reviewHolder.add(
                checkboxGroup
        );


        return reviewHolder;

    }







    public VerticalLayout materialFilterBuilder(){

        VerticalLayout categoryHolder =  new VerticalLayout();
        categoryHolder.setPadding(false);

        List<String> materialNames = new ArrayList<>(productService.findAllAvailableMaterialNames());
        // add the last one as All always
        materialNames.add("All");

        CheckboxGroup<String> checkboxGroup = new CheckboxGroup<>();
        checkboxGroup.setItems(materialNames);



        // default choice

        if(clientProductsFilter.getMaterials()
                .stream()
                .anyMatch(c -> c.equalsIgnoreCase("All"))) {

            checkboxGroup.setValue(Collections.singleton("All"));
        }
        else{
            Set<String> materialSet = new HashSet<>(clientProductsFilter.getMaterials());
            checkboxGroup.setValue(materialSet);
        }



        checkboxGroup.addValueChangeListener(e->{


            if(!e.isFromClient()) return;




            if(e.getOldValue().contains("All")){
                checkboxGroup.deselect("All");
                e.getValue().remove("All");
            }

            if(e.getValue().isEmpty()){

                checkboxGroup.setValue(Collections.singleton("All"));


            }

            if(e.getValue().contains("All") && !e.getOldValue().contains("All")){
                checkboxGroup.clear();
                checkboxGroup.setValue(Collections.singleton("All"));


            }

            Set<String> set = e.getValue();

            clientProductsFilter.setMaterials(set.stream().toList());





        });


        categoryHolder.add(
                checkboxGroup
        );


        return categoryHolder;

    }


    public VerticalLayout stockFilterBuilder(){

        VerticalLayout categoryHolder =  new VerticalLayout();
        categoryHolder.setPadding(false);

        RadioButtonGroup<Stock> checkboxGroup = new RadioButtonGroup<>();

        checkboxGroup.setItems(Stock.values());

        checkboxGroup.setItemLabelGenerator(Stock::getDisplayName);

        // default choice

        if(clientProductsFilter.getStocks().equals(Stock.ALL.toString())) {
            checkboxGroup.setValue(Stock.ALL);
        }
       if(clientProductsFilter.getStocks().equals(Stock.In_Stock.toString())){
            checkboxGroup.setValue(Stock.In_Stock);
        }
        if(clientProductsFilter.getStocks().equals(Stock.No_Stock.toString())){
            checkboxGroup.setValue(Stock.No_Stock);
        }
        if(clientProductsFilter.getStocks().equals(Stock.Low_Stock.toString())){
            checkboxGroup.setValue(Stock.Low_Stock);
        }



        checkboxGroup.addValueChangeListener(e->{


            clientProductsFilter.setStocks(e.getValue().toString());


        });


        categoryHolder.add(
                checkboxGroup
        );


        return categoryHolder;

    }



    public VerticalLayout discountFilterBuilder(){

        VerticalLayout categoryHolder =  new VerticalLayout();
        categoryHolder.setPadding(false);

        RadioButtonGroup<String> checkboxGroup = new RadioButtonGroup<>();

        checkboxGroup.setItems("Discounted","No discount", "All");

        // default choice

        if(clientProductsFilter.getDiscount() == null) {
            checkboxGroup.setValue("All");
        }
        else {
            if (clientProductsFilter.getDiscount() == true) {
                checkboxGroup.setValue("Discounted");
            }
            if (clientProductsFilter.getDiscount() == false) {
                checkboxGroup.setValue("No discount");
            }
        }



        checkboxGroup.addValueChangeListener(e->{


            if(e.getValue().equals("Discounted")){
                clientProductsFilter.setDiscount(Boolean.TRUE);
            }
            else if(e.getValue().equals("No discount")){
                clientProductsFilter.setDiscount(Boolean.FALSE);
            }
            else{
                clientProductsFilter.setDiscount(null);
            }





        });


        categoryHolder.add(
                checkboxGroup
        );


        return categoryHolder;

    }





    public HorizontalLayout colorsFilterBuilder(){


        String defaultColor = "#00000000";

        Icon icon = commonComponents.iconCrafter(VaadinIcon.CHECK,"25px","White");
        Icon allColors = commonComponents.iconCrafter(VaadinIcon.GLOBE,"25px","RoyalBlue");

        HorizontalLayout h = new HorizontalLayout();
        h.addClassName("layout-flex");
        h.setWidthFull();

        List<String> colors = new ArrayList<>(productService.findAllAvailableColors());

        colors.add(
                defaultColor
        );


        for(var s : colors){

            // load choice



            VerticalLayout v = productUI.colorTemplates(s,"25px");
            v.setJustifyContentMode(JustifyContentMode.CENTER);
            v.setAlignItems(Alignment.CENTER);
            v.getStyle().setBackground(s);

            v.addClassName("island-hover");

            // All colors indictor
            if(s.equals(defaultColor)){
                v.add(
                        allColors
                );

                v.getStyle().setBorder("0px RoyalBlue solid");

                Tooltip.forComponent(v)
                        .withText("All colors");

            }
            else{
                Tooltip.forComponent(v)
                        .withText("Color hex: " + s);
            }

            // filter memory
            if(!clientProductsFilter.getColor().equals("All")){
                if(s.equals(clientProductsFilter.getColor())) {
                    icon.setVisible(true);
                    v.add(icon);
                    clientProductsFilter.setColor(s);
                    allColors.setColor("grey");
                }
            }

            v.addClickListener(e->{

                if(s.equals(defaultColor)){
                    icon.setVisible(false);
                    v.add(icon);
                    clientProductsFilter.setColor("All");
                    allColors.setColor("RoyalBlue");
                }
                else{
                    icon.setVisible(true);
                    v.add(icon);
                    clientProductsFilter.setColor(s);
                    allColors.setColor("grey");
                }



            });


            h.add(
                    v
            );

        }



        return h;
    }


    public VerticalLayout categoryFilterBuilder(){

        VerticalLayout categoryHolder =  new VerticalLayout();
        categoryHolder.setPadding(false);


        List<ClientCategorys> clientCategorys = productService.getClientCategorysWithCount();

        CheckboxGroup<String> checkboxGroup = new CheckboxGroup<>();
        List<String> categoryList = clientCategorys.stream().map(s -> s.getCategory().getDisplayName()).toList();
        checkboxGroup.setItems(categoryList);

        System.out.println("Category memory");
        System.out.println(clientProductsFilter.getCategories());

        // default choice
        if(clientProductsFilter.getCategories()
                .stream()
                .anyMatch(c -> c.equalsIgnoreCase("All"))) {

            checkboxGroup.setValue(Collections.singleton("All"));
        }
        else{



            Set<String> materialSet = new HashSet<>(clientProductsFilter.getCategories());
            checkboxGroup.setValue(materialSet);
        }



        checkboxGroup.setRenderer(new ComponentRenderer<>(category ->{

            HorizontalLayout h = new HorizontalLayout();


            Long count  = clientCategorys.stream().filter(s -> s.getCategory().getDisplayName().equals(category)).map(s -> s.getCount()).findFirst().orElse(0L);

            h.add(
                new Span(category),
                    commonComponents.spanCrafterWordNoHide(
                            String.format("(%s)",count),
                            "stat-description"
                    )


            );

            return h;

        }));

        checkboxGroup.addValueChangeListener(e->{



            if(!e.isFromClient()) return;

            if(e.getOldValue().contains("All")){
                checkboxGroup.deselect("All");
                e.getValue().remove("All");
            }

            if(e.getValue().isEmpty()){

                checkboxGroup.setValue(Collections.singleton("All"));


            }

            if(e.getValue().contains("All") && !e.getOldValue().contains("All")){
                checkboxGroup.clear();
                checkboxGroup.setValue(Collections.singleton("All"));


            }


            Set<String> set = e.getValue();


            clientProductsFilter.setCategories(set.stream().toList());




        });


        categoryHolder.add(checkboxGroup);




        return categoryHolder;
    }


        public VerticalLayout RangeSliderBasic() {

            Long minValue = 0L;
            Long maxValue = 10000L;


            VerticalLayout v = new VerticalLayout();
            v.setSpacing(false);
            v.setPadding(false);
            v.setWidthFull();

            IntegerRangeSlider rangeSlider = new IntegerRangeSlider(
                    Math.toIntExact(0), Math.toIntExact(10000));
            rangeSlider.setWidth("100%");
            rangeSlider.setValueChangeMode(ValueChangeMode.EAGER);
            rangeSlider.setValue(new IntegerRangeSliderValue(Math.toIntExact(minValue), Math.toIntExact(maxValue)));
            rangeSlider.setAccessibleNameStart("Minimum price");
            rangeSlider.setAccessibleNameEnd("Maximum price");
            add(rangeSlider);


            HorizontalLayout fieldHolder = new HorizontalLayout();
            fieldHolder.setWidthFull();
            fieldHolder.setJustifyContentMode(JustifyContentMode.BETWEEN);
            fieldHolder.setAlignItems(Alignment.CENTER);

            IntegerField fromPrice = new IntegerField();
            fromPrice.setValueChangeMode(ValueChangeMode.EAGER);
            fromPrice.setSuffixComponent(new Span("€"));
            fromPrice.setWidth("100px");

            IntegerField toPrice = new IntegerField();
            toPrice.setValueChangeMode(ValueChangeMode.EAGER);
            toPrice.setSuffixComponent(new Span("€"));
            toPrice.setWidth("100px");



            // change the value from the fields
            fromPrice.addValueChangeListener(e->{
                if(e.isFromClient()) {
                    try {
                        rangeSlider.setValue(new IntegerRangeSliderValue(e.getValue(), toPrice.getValue()));
                    } catch (IllegalArgumentException ex) {
                        rangeSlider.setValue(new IntegerRangeSliderValue(Math.toIntExact(minValue), toPrice.getValue()));
                    }
                }
            });

            toPrice.addValueChangeListener(e->{
                if(e.isFromClient()) {
                    rangeSlider.setValue(new IntegerRangeSliderValue(fromPrice.getValue(), e.getValue()));
                    if (e.getValue() > maxValue) {
                        rangeSlider.setValue(new IntegerRangeSliderValue(fromPrice.getValue(), Math.toIntExact(maxValue)));
                    }
                }

            });

            fieldHolder.add(
                    fromPrice,toPrice
            );



            rangeSlider.addValueChangeListener(e->{

                fromPrice.setValue(e.getValue().start());
                toPrice.setValue(e.getValue().end());



                clientProductsFilter.setPriceFrom(Double.valueOf(fromPrice.getValue()));
                clientProductsFilter.setPriceTo(Double.valueOf(toPrice.getValue()));

                System.out.println(clientProductsFilter.getPriceFrom());
                System.out.println(clientProductsFilter.getPriceTo());
            });

            v.add(
                    fieldHolder,
                    rangeSlider
            );


            // memory
            int savedMin = clientProductsFilter.getPriceFrom().intValue();
            int savedMax = clientProductsFilter.getPriceTo().intValue();

            rangeSlider.setValue(new IntegerRangeSliderValue(
                    savedMin,
                    savedMax
            ));

            fromPrice.setValue(savedMin);
            toPrice.setValue(savedMax);


            return v;

    }


    public HorizontalLayout topLayerOfProductDisplay(){

        HorizontalLayout main = new HorizontalLayout();
        main.setWidthFull();
        main.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);


        HorizontalLayout actions = new HorizontalLayout();
        actions.setAlignItems(Alignment.CENTER);

        ComboBox<FilterItemsRules> filter = new ComboBox<>();
        filter.setItemLabelGenerator(FilterItemsRules::getDisplayName);
        filter.setItems(FilterItemsRules.values());

        System.out.println("TOPlAYERRRRRRRRRRRRRRRRRRRRRR");
        System.out.println(clientProductsFilter.getFilterItemsRules());

        if(!clientProductsFilter.getFilterItemsRules().equals(FilterItemsRules.MOST_POPULAR)) {
            System.out.println("gaaaaaaaaaaaaaaaaa");
            filter.setValue(clientProductsFilter.getFilterItemsRules());
        }
        else{
            filter.setValue(FilterItemsRules.MOST_POPULAR);
        }


        filter.addValueChangeListener(e->{
            clientProductsFilter.setFilterItemsRules(e.getValue());
            updateProducts();
        });



        actions.add(
                commonComponents.spanCrafter("Sort by: ","stat-example"),
                filter

        );




        main.add(
                new Div(commonComponents.spanCrafter("Products","activityFeed-name"),
                        commonComponents.spanCrafter("Explore vast options","stat-description")),
                actions
        );

        return main;
    }


    // update and show loading thingy
    public void updateProducts(){

        UI ui = UI.getCurrent();
        String jwt = sessionCrafter.extractSession("JWT", String.class);

        productMemory.removeAll();
        productMemory.add(
                topLayerMemory,
                commonComponents.shimmer(5)
        );

        CompletableFuture
                .supplyAsync(()->{

                    List<ProductsClients> items = productService.getProductsAccordingToFilter(clientProductsFilter,jwt);
                    common.timer(250);
                    return items;
                })
                .thenAccept(e->{
                    ui.access(() -> {
                        productMemory.removeAll();

                        productMemory.add(
                                topLayerMemory,
                                productUI.productDisplay(e, "350px","450px","350px"),
                                paganation.buttonHolder(10)
                        );
                    });
                });

                sessionCrafter.createSession("ClientProducts",clientProductsFilter);


    }




}
