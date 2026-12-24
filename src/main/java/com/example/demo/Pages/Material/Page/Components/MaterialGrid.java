package com.example.demo.Pages.Material.Page.Components;

import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.CommonGraphs;
import com.example.demo.Common.Logic.InternetScraper.Scraper;
import com.example.demo.Common.Logic.InternetScraper.DisplayScrapedData;
import com.example.demo.Common.Logic.SessionCrafter;
import com.example.demo.Common.Paganation;
import com.example.demo.Enums.Type;
import com.example.demo.FilterDTO.Material.MaterialViewOnProductUsageFilter;
import com.example.demo.DTOS.Material.MaterialBriefDto;
import com.example.demo.DTOS.StockMovement.StockMovementGrid;
import com.example.demo.DTOS.RelatedProducts;
import com.example.demo.Enums.ActiveInactive;
import com.example.demo.Enums.Category;
import com.example.demo.Services.Material.MaterialService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.badge.BadgeVariant;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.dom.Style;
import lombok.Setter;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Setter
public class MaterialGrid {

    CommonComponents commonComponents;
    Common common;
    SessionCrafter sessionCrafter;

    MaterialService materialService;
    CommonGraphs commonGraphs;


    DisplayScrapedData view;
    Scraper scraper;



    Long addOrRemove = 1L;
    Long newValue = 0L;

    // realoding works like thos there is dialogmemory which stores every dialog main dialog created it can be 30 at max and min of 5 if updated inside the main page the http will update the page that will cause this page to keep the memory but remake the grid than openthedialog will store the id which
    // dialog needs to be open it opens it
    Map<Long,Dialog> dialogMemory = new HashMap<>();
    List<Dialog> allDialogs = new ArrayList<>();
    Long openTheDialog = 0L;


    LocalDate currentDeliveryDate = null;

    // material stock traker
    VerticalLayout materialTrackerMain = new VerticalLayout();
    HorizontalLayout materialTrackerMemory = new HorizontalLayout();
    int materialStockHistoryPage = 0;



    Paganation paganation;
    MaterialViewOnProductUsageFilter filterData = new MaterialViewOnProductUsageFilter();

    public MaterialGrid(CommonComponents commonComponents, Common common, MaterialService materialService, DisplayScrapedData view, Scraper scraper,CommonGraphs commonGraphs) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.materialService = materialService;

        this.view = view;
        this.scraper = scraper;
        this.commonGraphs = commonGraphs;

        this.paganation = new Paganation();
        this.sessionCrafter = new SessionCrafter();


        materialTrackerMain.setPadding(false);
        materialTrackerMain.setHeight("1020px");


    }


//    public Button testForGridRemoval(Grid grid, String... columnsList ){
//
//
//        List<String> columns = List.of(columnsList);
//
//        Button target = new Button("Test");
//
//        Popover popover = new Popover();
//        popover.setModal(true);
//        popover.setBackdropVisible(true);
//        popover.setPosition(PopoverPosition.BOTTOM_END);
//        popover.setTarget(target);
//
//
//        VerticalLayout v = new VerticalLayout();
//
//        Button showAll = new Button("Show all");
//        Button reset = new Button("Reset");
//
//
//        CheckboxGroup<String> group = new CheckboxGroup<>();
//        group.setItems(columns);
//        group.addThemeVariants(CheckboxGroupVariant.LUMO_VERTICAL);
//
//        Set<String> defaultColumns = Set.of("Material", "Type", "Description",
//                "Status");
//        group.setValue(defaultColumns);
//
//
//        group.addValueChangeListener((e) -> {
//
//
//            for(var s : columns){
//                grid.getColumnByKey(s).setVisible(e.getValue().contains(s));
//            }
//
//
//        });
//
//        reset.addClickListener(e->{
//            group.setValue(defaultColumns);
//        });
//
//        showAll.addClickListener(e->{
//            group.setValue(new HashSet<>(columns));
//        });
//
//        v.add(
//                group,
//                reset,
//                showAll
//        );
//
//        popover.add(
//                v
//        );
//
//
//        return target;
//    }


    public VerticalLayout gridHolder(List<MaterialBriefDto> materiaData){


        for (var dialog : dialogMemory.values()) {
            dialog.close();
        }

        dialogMemory.clear();

        VerticalLayout vv = new VerticalLayout();
        vv.addClassName("smooth-panel");
        vv.setPadding(false);
        vv.setSpacing(false);
        vv.setWidthFull();

        vv.addDetachListener(ew -> {
            closeAllDialogs();
        });



        Grid<MaterialBriefDto> grid = new Grid<>(MaterialBriefDto.class,false);
        grid.setAllRowsVisible(true);
        grid.addThemeVariants(GridVariant.LUMO_WRAP_CELL_CONTENT);
        grid.setItems(materiaData);


        vv.add(grid);

        if(materiaData == null || materiaData.isEmpty()){
            grid.setVisible(false);
            vv.add(
                    commonComponents.noDataFound()
            );
        }
        else{
            grid.setVisible(true);
        }




        // ======================== Material pic and name =====================================
        grid.addComponentColumn(e->{


            HorizontalLayout h = new HorizontalLayout();
            h.setAlignItems(FlexComponent.Alignment.CENTER);
            Image image = commonComponents.imageCrafter(e.getImageUrl() == null ? "No_picture.png" : e.getImageUrl(),"90px","90px","10px");
            Span span = commonComponents.spanCrafterWordNoHide(e.getName() == null ? "Unknown" : e.getName(),"activityFeed-name");
            span.setMaxWidth("400px");
            Span span2 = commonComponents.spanCrafter(e.getUnitPrice() == null ? "Unknown" :   "Unit price: "+ e.getUnitPrice() + "Eur","stat-title");

            VerticalLayout v = new VerticalLayout();
            v.add(
                    span,
                    span2
            );

            h.add(
                    image,
                    v
            );

            return  h;
        }).setHeader("Material").setAutoWidth(true).setKey("Material");

        // ======================== Material type =====================================
        grid.addComponentColumn(e->{

            Span span = commonComponents.spanCrafter(e.getMaterialType() == null ? "Unknown" : String.valueOf(e.getMaterialType().getDisplayName()),"stat-example");
            span.getStyle().set("width", "fit-content");
            span.addClassName("stock-badge");

            if(e.getMaterialType() != null) {
                switch (e.getMaterialType()) {

                    case WOOD, RATTAN, CORK -> {
                        span.getStyle()
                                .set("background", "rgba(56, 189, 248, 0.15)")
                                .set("color", "#38bdf8") // sky blue
                                .set("border", "1px solid rgba(56,189,248,0.3)");
                    }

                    case METAL, CARBON_FIBER -> {
                        span.getStyle()
                                .set("background", "rgba(99, 102, 241, 0.15)")
                                .set("color", "#6366f1") // indigo
                                .set("border", "1px solid rgba(99,102,241,0.3)");
                    }

                    case GLASS, CERAMIC, PORCELAIN, ACRYLIC -> {
                        span.getStyle()
                                .set("background", "rgba(168, 85, 247, 0.15)")
                                .set("color", "#a855f7") // purple
                                .set("border", "1px solid rgba(168,85,247,0.3)");
                    }

                    case LEATHER, FABRIC, VELVET, LINEN, COTTON -> {
                        span.getStyle()
                                .set("background", "rgba(14, 165, 233, 0.15)")
                                .set("color", "#0ea5e9") // cyan-blue
                                .set("border", "1px solid rgba(14,165,233,0.3)");
                    }

                    case PLASTIC, RUBBER, FOAM -> {
                        span.getStyle()
                                .set("background", "rgba(236, 72, 153, 0.15)")
                                .set("color", "#ec4899") // pink
                                .set("border", "1px solid rgba(236,72,153,0.3)");
                    }

                    case STONE, MARBLE, GRANITE, CONCRETE -> {
                        span.getStyle()
                                .set("background", "rgba(100, 116, 139, 0.15)")
                                .set("color", "#64748b") // slate
                                .set("border", "1px solid rgba(100,116,139,0.3)");
                    }

                    case  PLYWOOD, PARTICLE_BOARD, LAMINATE -> {
                        span.getStyle()
                                .set("background", "rgba(20, 184, 166, 0.15)")
                                .set("color", "#14b8a6") // teal
                                .set("border", "1px solid rgba(20,184,166,0.3)");
                    }
                }
            }


            return  span;
        }).setHeader("Type").setAutoWidth(true).setKey("Type");

        // ======================== Material description=====================================
        grid.addComponentColumn(e->{


            Span span = commonComponents.spanCrafterWordNoHide(e.getDescription() == null ? "Unknown" : e.getDescription(),"stat-title");



            return  span;
        }).setHeader("Description").setResizable(true).setKey("Description");

        grid.addComponentColumn(e->{

            Span span = commonComponents.spanCrafter(e.getActiveInactive() == null ? "Unknown" : String.valueOf(e.getActiveInactive().getGetDisplayNames()),"activityFeed-name");
            span.addClassName("stock-badge");
            span.getStyle().set("width", "fit-content");

            switch (e.getActiveInactive()){
                case ACTIVE -> span.addClassName("stock-in");
                case INACTIVE -> span.addClassName("stock-out");
            }


            return  span;
        }).setHeader("Status").setAutoWidth(true).setKey("Status");


        // ======================== stock =====================================
        grid.addComponentColumn(e->{

            VerticalLayout v = new VerticalLayout();

            Span span = commonComponents.spanCrafter(e.getStock() == null ? "Unknown" : String.valueOf(e.getStock().getDisplayName()),"activityFeed-name");
            span.addClassName("stock-badge");
            span.getStyle().set("width", "fit-content");

            if(e.getStock() != null) {
                switch (e.getStock()) {
                    case In_Stock -> span.addClassName("stock-in");
                    case No_Stock -> span.addClassName("stock-out");
                    case Low_Stock -> span.addClassName("stock-low");
                }
            }


            Span span2 = commonComponents.spanCrafter(e.getAmountLeft() == null ? "Unknown" :  "Current stock: " + e.getAmountLeft(),"stat-title");
            Span span3 = commonComponents.spanCrafter(e.getMinThresh() == null ? "Unknown" : "Min threshold: " + e.getMinThresh(),"stat-title");
            Span span4 = commonComponents.spanCrafter(e.getMinThresh() == null ? "Unknown" : "Reserved: " + e.getReserved(),"stat-title");


            if(e.getReserved() == null){
                span4.setVisible(false);
            }




            v.add(
                    span,
                    span2,
                    span3,
                    span4
            );

            return  v;
        }).setHeader("Stock").setAutoWidth(true).setKey("Stock");

        // ======================== Material create date =====================================
        grid.addComponentColumn(e->{

            String date = common.dateFormatter(e.getCreated());

            Span span = commonComponents.spanCrafter(date,"stat-example");


            return  span;
        }).setHeader("Created").setAutoWidth(true).setKey("Created");


        // ======================== Material actions =====================================
        grid.addComponentColumn(e-> {








            Dialog dialog = new Dialog();
            allDialogs.add(dialog);
            dialog.setWidth("1000px");
            commonComponents.dialogCloseButton(dialog);





            Button openDialog = new Button("Actions");

            openDialog.addClickListener(ee->{
                dialog.open();
                openTheDialog = e.getId();
            });



            HorizontalLayout bothSides = new HorizontalLayout();
            bothSides.addClassName("layout-flex");
            bothSides.setWidthFull();


            VerticalLayout leftSide = new VerticalLayout();
            leftSide.setWidth("400px");

            VerticalLayout rightSide = new VerticalLayout();
            rightSide.setWidth("400px");





            bothSides.add(
                    leftSide,
                    rightSide
            );

            bothSides.expand(leftSide);


            // new stuff

            HorizontalLayout imageText = new HorizontalLayout();

            imageText.add(
                    commonComponents.imageCrafter(e.getImageUrl(),"100px","100px","10px")

            );

            Span stock = commonComponents.spanCrafter(e.getStock() == null ? "Unknown" : String.valueOf(e.getStock().getDisplayName()),"activityFeed-name");
            stock.addClassName("stock-badge");
            stock.getStyle().set("width", "fit-content");

            switch (e.getStock()) {
                case In_Stock -> stock.addClassName("stock-in");
                case No_Stock -> stock.addClassName("stock-out");
                case Low_Stock -> stock.addClassName("stock-low");
            }

            VerticalLayout textHolder = new VerticalLayout();
            textHolder.setPadding(false);
            textHolder.getStyle().setGap("10px");

            Span fullName = commonComponents.spanCrafterWordNoHide(e.getName(),"stat-value");
            fullName.setMaxWidth("550px");
            textHolder.add(
                    fullName,
                    commonComponents.spanCrafter(String.format("%s ● %s",e.getMaterialType().getDisplayName(),e.getMaterialTexture().getDisplayName()),"stat-description"),
                    stock
             );

            imageText.add(
                    textHolder
            );


            HorizontalLayout updateStockMaterial = quickActionCrafter(VaadinIcon.CUBE,"Update stock","Add or remove material stock");
            updateStockMaterial.addClickListener(bt->{
                updateStock(e);
            });

            HorizontalLayout changeDeliveryDate = quickActionCrafter(VaadinIcon.CALENDAR,"Change delivery date","set a new estimated delivery date");
            changeDeliveryDate.addClickListener(bt->{
                changeDeliveryDate(e);
            });



            VerticalLayout quickActions = new VerticalLayout();
            quickActions.setPadding(false);
            quickActions.add(
                    commonComponents.spanCrafter("Quick Actions","activityFeed-name"),
                    updateStockMaterial,
                    changeDeliveryDate
            );

            leftSide.add(
                    imageText,
                    specsOfTheMaterial(e),
                    quickActions
            );


            HorizontalLayout editMaterial = actions(VaadinIcon.PENCIL,"Edit material","Modify material details","BLUE");
            editMaterial.setWidthFull();

            editMaterial.addClickListener(ee->{
                dialog.close();
                common.customNavigate("MaterialEdit/" +e.getId());
            });

            HorizontalLayout searchOnline = actions(VaadinIcon.GLOBE_WIRE,"Search online","Find suppliers and prices","BLUE");
            searchOnline.setWidthFull();

            searchOnline.addClickListener(ee->{
                view.layout(e.getName(),false,null,false);
            });

            HorizontalLayout viewRelatedProducts = actions(VaadinIcon.CALENDAR,"View related products","See products using this material","BLUE");
            viewRelatedProducts.setWidthFull();

            viewRelatedProducts.addClickListener(ee->{
                connectedProducts(e);
            });


            HorizontalLayout viewStockHistoryHolder = quickActionCrafter(VaadinIcon.CLOCK,"View stock history","See all stock changes and movement");
            viewStockHistoryHolder.addClickListener(bt->{
                viewStockHistory(e);

            });

            HorizontalLayout priceTracker = quickActionCrafter(VaadinIcon.CHART_LINE,"Price analytics","Track all price changes of the material");
            priceTracker.addClickListener(bt->{
                Dialog dialog1 = new Dialog();
                commonComponents.dialogCloseButton(dialog1);
                dialog1.setWidth("1200px");
                dialog1.add(
                        commonGraphs.materialPriceTracker(e.getId())

                );
                dialog1.open();
            });



            HorizontalLayout deleteMaterial = actions(VaadinIcon.TRASH,"Delete material","Remove from the system 'If possible'","RED");
            deleteMaterial.setWidthFull();

            deleteMaterial.addClickListener(ee-> {
                common.deleteConfirmation(e.getName());
                common.setBooleanConsumer(canDelete -> {
                    if (canDelete) {
                        dialog.close();
                        materialService.removeProduct(e.getId());
                    }
                });
            });

            if(e.getActiveInactive().equals(ActiveInactive.INACTIVE)){
                deleteMaterial.setEnabled(false);
                deleteMaterial.addClassName("island-disabled");
                updateStockMaterial.addClassName("island-disabled");
                updateStockMaterial.setEnabled(false);
                changeDeliveryDate.addClassName("island-disabled");
                changeDeliveryDate.setEnabled(false);


            }




            VerticalLayout actions = new VerticalLayout();
            actions.setPadding(false);

            actions.add(
                    commonComponents.spanCrafter("Actions","activityFeed-name"),
                    editMaterial,
                    searchOnline,
                    viewRelatedProducts,
                    viewStockHistoryHolder,
                    priceTracker,
                    deleteMaterial

            );

            rightSide.add(
                    actions
            );



            dialog.add(
                    bothSides
            );


            dialogMemory.put(e.getId(),dialog);


            if(openTheDialog.equals(e.getId())){
                dialogMemory.get(e.getId()).open();
            }





            return openDialog;
        }).setHeader("Actions").setAutoWidth(true).setKey("Actions");




        vv.add(
                //testForGridRemoval(grid, "Material","Type","Description","Status","Stock","Actions","Created")
        );

        return vv;
    }


    public void viewStockHistory(MaterialBriefDto e){


        List<StockMovementGrid> stockMovementGrids = materialService.getMaterialMovementQuickAction(e.getId(), common.currentMonthStart(), common.nextMonthDate(), null,0L);

        Grid<StockMovementGrid> grid = new Grid(StockMovementGrid.class,false);
        grid.setAllRowsVisible(true);


        grid.addComponentColumn(ee->{

            Span stock = commonComponents.spanCrafter(ee.getType().getDisplayName(),"activityFeed-name");
            stock.addClassName("stock-badge");
            stock.getStyle().set("width", "fit-content");

            switch (ee.getType()) {
                case IN -> stock.addClassName("stock-in");
                case OUT -> stock.addClassName("stock-out");
            }

            HorizontalLayout h = new HorizontalLayout();
            h.add(
                    stock,
                    commonComponents.spanCrafter(String.format("%s%d %s",ee.getType().equals(Type.OUT) ? "-" : "+",ee.getQty() ,e.getUnit()),"stat-example")
            );

            return h;

        }).setAutoWidth(true).setHeader("Stock");



        grid.addComponentColumn(ee->{

            return commonComponents.spanCrafter(ee.getBalance().toString(),"stat-example");

        }).setAutoWidth(true).setHeader("Balance");






        grid.addComponentColumn(ee->{

            return commonComponents.spanCrafter(common.dateFormatter(ee.getCreated()),"stat-example");

        }).setAutoWidth(true).setHeader("Created");

        grid.setItems(stockMovementGrids);


        Dialog dialog = new Dialog();
        dialog.setWidth("1000px");
        commonComponents.dialogCloseButton(dialog);
        allDialogs.add(dialog);

        HorizontalLayout h = new HorizontalLayout();
        h.setWidthFull();
        h.addClassName("layout-flex");






        DatePicker fromDate = new DatePicker("From");
        fromDate.setValue(common.currentMonthStart());
        DatePicker toDate = new DatePicker("To");
        toDate.setValue(common.nextMonthDate());
        Button search = new Button("Search", VaadinIcon.SEARCH.create());
        search.addThemeVariants(ButtonVariant.PRIMARY);





        paganation.setOnPageChange(ee->{
            materialStockHistoryPage = ee-1;
            loadDataStockHistory(e.getId(),e.getName(),fromDate,toDate,grid);
        });

        search.addClickListener(ee->{

            paganation.updateUIFromExternal(1);
            materialStockHistoryPage = 0;
            loadDataStockHistory(e.getId(),e.getName(),fromDate,toDate,grid);

        });


        dialog.add(
                materialTrackerMain
        );

        materialTrackerMemory.removeAll();
        materialTrackerMemory.add(
                fromDate,
                toDate,
                search
        );
        materialTrackerMemory.setAlignItems(FlexComponent.Alignment.BASELINE);

        loadDataStockHistory(e.getId(),e.getName(),fromDate,toDate,grid);


        dialog.open();

    }

    public void loadDataStockHistory(Long id, String productName, DatePicker fromDate, DatePicker toDate, Grid<StockMovementGrid> grid){





            UI ui = UI.getCurrent();
            String jwt = sessionCrafter.extractSession("JWT", String.class);

            materialTrackerMain.removeAll();
            materialTrackerMain.add(
                    common.loadingOverlay("Searching material movement",ui)
            );

            CompletableFuture
                    .supplyAsync(()->{

                        List<StockMovementGrid> value = materialService.getMaterialMovementQuickAction(id, fromDate.getValue(), toDate.getValue(),jwt, (long) materialStockHistoryPage);
                        common.timer(250);
                        return value;
                    })
                    .thenAccept(eee->{
                        ui.access(() -> {
                            materialTrackerMain.removeAll();
                            grid.setItems(eee);
                            materialTrackerMain.add(
                                    commonComponents.descriptionCrafter("Stock history of " + productName,"All material movement history"),
                                    materialTrackerMemory,
                                    eee.isEmpty() ? commonComponents.noDataFound() : grid,
                                    paganation.buttonHolder(Math.toIntExact(materialService.getAllStockMovementGetPages(id,fromDate.getValue(),toDate.getValue(),jwt)))
                            );
                        });
                    });






    }


    public void connectedProducts(MaterialBriefDto e){

        Dialog dialog = new Dialog();
        commonComponents.dialogCloseButton(dialog);
        allDialogs.add(dialog);
        dialog.setWidth("700px");


        TextField prompt = new TextField("Search products");
        prompt.setWidthFull();
        prompt.setPrefixComponent(VaadinIcon.SEARCH.create());



        HorizontalLayout filters = new HorizontalLayout();
        filters.setWidthFull();
        filters.add(
                prompt
        );

        HorizontalLayout h = new HorizontalLayout();
        h.setWidthFull();
        h.addClassName("layout-flex");

        VerticalLayout main = new VerticalLayout();
        main.setPadding(false);


        prompt.addValueChangeListener(ee->{

            h.removeAll();
            main.removeAll();

            filterData.setId(e.getId());
            filterData.setPrompt(ee.getValue());
            List<RelatedProducts> relatedProducts = materialService.getRelatedProductsAccordingToMaterial(filterData);
            Long size = materialService.getRelatedProductsPages(filterData);

            for(var s : relatedProducts) {
                h.add(
                        productCrafter(dialog,s.getId(),s.getImageUrl(),s.getProductName(),s.getAmountUsed(),s.isCustom(), s.isMultiVariant())
                );

            }

            main.add(
                    commonComponents.descriptionCrafter(String.format("Related products of %s", e.getName()),"Products that use this material"),
                    filters,
                    h,
                    paganation.buttonHolder(Math.toIntExact(size))
            );


        });





        paganation.setOnPageChange(ee->{
            h.removeAll();
            main.removeAll();


            filterData.setId(e.getId());
            filterData.setPage(ee = ee - 1);
            List<RelatedProducts> relatedProducts = materialService.getRelatedProductsAccordingToMaterial(filterData);
            Long size = materialService.getRelatedProductsPages(filterData);

            for(var s : relatedProducts) {
                h.add(
                        productCrafter(dialog,s.getId(),s.getImageUrl(),s.getProductName(),s.getAmountUsed(),s.isCustom(), s.isMultiVariant())
                );

            }

            main.add(
                    commonComponents.descriptionCrafter(String.format("Related products of %s", e.getName()),"Products that use this material"),
                    filters,
                    h,
                    paganation.buttonHolder(Math.toIntExact(size))
            );
        });


        MaterialViewOnProductUsageFilter filterData = new MaterialViewOnProductUsageFilter();
        filterData.setId(e.getId());

        List<RelatedProducts> relatedProducts = materialService.getRelatedProductsAccordingToMaterial(filterData);
        Long size = materialService.getRelatedProductsPages(filterData);



        if(!relatedProducts.isEmpty()) {
            for (var s : relatedProducts) {
                h.add(
                        productCrafter(dialog, s.getId(), s.getImageUrl(), s.getProductName(), s.getAmountUsed(),s.isCustom(), s.isMultiVariant())
                );

            }

        }
        else{
            h.add(
                    commonComponents.noDataFound()
            );
        }


        main.add(
                commonComponents.descriptionCrafter(String.format("Related products of %s", e.getName()),"Products that use this material"),
                filters,
                h
        );

        if(!relatedProducts.isEmpty()) {
            main.add(paganation.buttonHolder(Math.toIntExact(size)));

        }

        dialog.add(

                main
        );


        dialog.open();

    }

    public HorizontalLayout productCrafter(Dialog dialog,Long id,String url, String productName, Long amount, boolean custom, boolean multiVariant){


        Icon icon = commonComponents.iconCrafter(VaadinIcon.ANGLE_RIGHT,"25px","Grey");
        icon.getStyle().set("position","absolute").set("right","10px").set("top","40%");

        HorizontalLayout h = new HorizontalLayout();
        h.addClassName("island-hover");
        h.getStyle().set("position","relative");

        Badge badge = new Badge("");
        badge.getStyle().setPosition(Style.Position.ABSOLUTE).setRight("10px").setTop("10px");

        if(custom){
            badge.addThemeVariants(BadgeVariant.ERROR);
            badge.setText("Custom");
            h.removeClassName("island-hover");
            h.addClassName("island-disabled");
            h.setEnabled(false);
        }
        if(multiVariant){
            badge.addThemeVariants(BadgeVariant.WARNING);
            badge.setText("Multi variant");
        }

        if(!multiVariant && !custom){
            badge.addThemeVariants(BadgeVariant.SUCCESS);
            badge.setText("Normal");
        }



        h.addClickListener(e->{
           common.customNavigate("ProductsEdit/" + id);
            dialog.close();
           dialogMemory.get(openTheDialog).close();
        });

        h.getStyle().set("flex", "1 1 252px");
        h.getStyle().set("max-width", "700px");
        h.getStyle().set("min-width", "252px");

        Image image = commonComponents.imageCrafter(url == null ? "No_picture.png" : url,"90px","90px","10px");

        VerticalLayout v = new VerticalLayout();
        v.setSpacing(false);
        v.add(
                commonComponents.spanCrafterWordNoHide(productName,"stat-example"),
                commonComponents.spanCrafterWordNoHide(String.format("%s %d","Amount used per unit",amount),"stat-description")

        );


        h.add(
                icon,
                image,
                v,
                badge
        );


        return h;
    }


    public void updateStock(MaterialBriefDto e){

        Dialog dialog = new Dialog();
        allDialogs.add(dialog);
        dialog.setWidth("500px");

        VerticalLayout main = new VerticalLayout();
        main.setPadding(false);

        main.getStyle().setGap("20px");

        Button close = new Button("Close", ee-> dialog.close());
        Button updateStock = new Button("Update stock");
        updateStock.addThemeVariants(ButtonVariant.PRIMARY);




        dialog.getFooter().add(close,updateStock);

        HorizontalLayout imageText = new HorizontalLayout();

        imageText.add(
                commonComponents.imageCrafter(e.getImageUrl(),"80px","80px","10px")

        );

        Span stock = commonComponents.spanCrafter(e.getStock() == null ? "Unknown" : String.valueOf(e.getStock().getDisplayName()),"activityFeed-name");
        stock.addClassName("stock-badge");
        stock.getStyle().set("width", "fit-content");

        switch (e.getStock()) {
            case In_Stock -> stock.addClassName("stock-in");
            case No_Stock -> stock.addClassName("stock-out");
            case Low_Stock -> stock.addClassName("stock-low");
        }

        VerticalLayout textHolder = new VerticalLayout();
        textHolder.setPadding(false);
        textHolder.getStyle().setGap("10px");
        textHolder.add(
                commonComponents.spanCrafter(e.getName(),"stat-example"),
                commonComponents.spanCrafter(String.format("%s ● %s",e.getMaterialType().getDisplayName(),e.getMaterialTexture().getDisplayName()),"stat-description"),
                stock
        );

        imageText.add(
                textHolder
        );


        // stock

        VerticalLayout currentStockHolder = new VerticalLayout();
        currentStockHolder.setPadding(false);
        currentStockHolder.setSpacing(false);

        HorizontalLayout currentStockDisplay = new HorizontalLayout();
        currentStockDisplay.setWidthFull();
        currentStockDisplay.addClassName("island");

        Span stockSpan = commonComponents.spanCrafter(String.format("%d %s",e.getAmountLeft(),e.getUnit()),"stat-example");
        currentStockDisplay.add(
                stockSpan
        );

        currentStockHolder.add(
                commonComponents.spanCrafter("Current stock","stat-example"),
                currentStockDisplay
        );

        // action

        VerticalLayout actionHolder = new VerticalLayout();
        actionHolder.setPadding(false);
        actionHolder.setSpacing(false);

        HorizontalLayout actionDisplay = new HorizontalLayout();
        actionDisplay.setWidthFull();


        Button addStock = new Button("Add stock", commonComponents.iconCrafter(VaadinIcon.PLUS,"20px","royalblue"));
        addStock.addClassNames("transparent-button","active");



        Button removeStock = new Button("Remove stock", commonComponents.iconCrafter(VaadinIcon.MINUS,"20px","royalblue"));
        removeStock.addClassName("transparent-button");

        List<Button> buttons = List.of(addStock,removeStock);


        actionDisplay.add(
                addStock,
                removeStock
        );

        actionDisplay.expand(addStock,removeStock);


        actionHolder.add(
                commonComponents.spanCrafter("Actions","stat-example"),
                actionDisplay
        );

        // add the amount

        IntegerField addAmount = new IntegerField("Amount");
        addAmount.setValue(0);
        addAmount.setStepButtonsVisible(true);
        addAmount.setStep(1);
        addAmount.setMin(0);
        addAmount.setWidthFull();
        addAmount.setSuffixComponent(new Span(e.getUnit()));
        addAmount.setValueChangeMode(ValueChangeMode.EAGER);

        // new stock after update

        VerticalLayout newStockAfterUpdateHolder = new VerticalLayout();
        newStockAfterUpdateHolder.setPadding(false);
        newStockAfterUpdateHolder.setSpacing(false);

        HorizontalLayout newStockAfterUpdateDisplay = new HorizontalLayout();
        newStockAfterUpdateDisplay.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        newStockAfterUpdateDisplay.setWidthFull();
        newStockAfterUpdateDisplay.addClassName("island");

        removeStock.addClickListener(ee->{
            addOrRemove = -1L;

            Integer value = addAmount.getValue();

            addAmount.setValue(value + 1);
            addAmount.setValue(value);


            for (var s : buttons){
                s.removeClassName("active");
            }
            removeStock.addClassName("active");

        });
        addStock.addClickListener(ee->{
            addOrRemove = 1L;

            Integer value = addAmount.getValue();

            addAmount.setValue(value + 1);
            addAmount.setValue(value);

            for (var s : buttons){
                s.removeClassName("active");
            }
            addStock.addClassName("active");

        });

        addAmount.addValueChangeListener(ee->{

            newStockAfterUpdateHolder.removeAll();
            newStockAfterUpdateDisplay.removeAll();

            if(addAmount.getValue() == null){
                newStockAfterUpdateHolder.removeAll();
                newStockAfterUpdateDisplay.removeAll();
                return;
            }


            VerticalLayout newStock = new VerticalLayout();
            newStock.setPadding(false);
            newStock.setSpacing(false);

            Icon icon;

            String operator = "";

            if(addOrRemove > 0){
                icon = commonComponents.iconCrafter(VaadinIcon.ARROW_UP,"25px","Green");
                operator = "+";
            }
            else{
                icon = commonComponents.iconCrafter(VaadinIcon.ARROW_DOWN,"25px","Red");
                operator = "-";
            }

             newValue = e.getAmountLeft() + (addAmount.getValue()) * addOrRemove;

            newStock.add(
                    commonComponents.spanCrafter(String.format("%d %s",newValue,e.getUnit()),"activityFeed-name"),
                    commonComponents.spanCrafter(String.format("%d %s %d %s %d",e.getAmountLeft(),operator,addAmount.getValue(),"=",newValue,e.getUnit()) ,"stat-description")

            );






            newStockAfterUpdateDisplay.add(
                    icon,
                    newStock
            );


            newStockAfterUpdateHolder.add(
                    commonComponents.spanCrafter("New stock (after update)","stat-example"),
                    newStockAfterUpdateDisplay
            );
        });







        main.add(
                commonComponents.descriptionCrafter("Update stock","Adjust the stock level for this material"),
                imageText,
                currentStockHolder,
                actionHolder,
                addAmount,
                newStockAfterUpdateHolder
        );


        dialog.add(
                main

        );


        updateStock.addClickListener(ew->{
            if(newValue < 0){
                commonComponents.showNotification("Stock cannot be less than zero", 3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.ERROR);
            }
            else {

                Long value = addAmount.getValue() * addOrRemove;
                dialog.close();
                materialService.updateMaterialStock(e.getId(),value);


                openTheDialog = e.getId();

                reloadDisplay();


            }
        });

        dialog.open();

    }

    public void changeDeliveryDate(MaterialBriefDto eee){

        Dialog dialog = new Dialog();
        allDialogs.add(dialog);
        dialog.setWidth("350px");


        Button close = new Button("Close");
        Button update = new Button("Set new date");
        update.addThemeVariants(ButtonVariant.PRIMARY);

        close.addClickListener(ee->{
            dialog.close();
        });

        update.addClickListener(ee->{
            dialog.close();
            materialService.updateMaterialDeliveryDate(eee.getId(),currentDeliveryDate);
            openTheDialog = eee.getId();
            reloadDisplay();
        });

        dialog.getFooter().add(
                close,
                update
        );

        VerticalLayout main = new VerticalLayout();
        main.setPadding(false);


        DatePicker datePicker = new DatePicker("Select custom date");
        datePicker.setValue(eee.getDeliveryDate());
        datePicker.setWidthFull();
        currentDeliveryDate = datePicker.getValue();

        Span currentDeliveryDateSpan = commonComponents.spanCrafterWordNoHide(currentDeliveryDate.toString(),"stat-description");
        Span inDays = commonComponents.spanCrafterWordNoHide(String.format("in %s days", ChronoUnit.DAYS.between(LocalDate.now(),currentDeliveryDate) < 0 ? "Date cannot be before today" :ChronoUnit.DAYS.between(LocalDate.now(),currentDeliveryDate) ),"stat-description");


        VerticalLayout v = new VerticalLayout();
        v.setSpacing(false);
        v.add(
                commonComponents.spanCrafterWordNoHide("Current delivery date","stat-example"),
                currentDeliveryDateSpan,
                inDays
        );

        HorizontalLayout currentlyDate = new HorizontalLayout();
        currentlyDate.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        currentlyDate.setAlignItems(FlexComponent.Alignment.CENTER);
        currentlyDate.addClassName("island");
        currentlyDate.setWidthFull();


        currentlyDate.add(
                commonComponents.itemInsideTheBox(VaadinIcon.TRUCK,"RoyalBlue","rgba(59, 130, 246, 0.18)"),
                v
        );








        Span threeDate = commonComponents.spanCrafter(currentDeliveryDate.plusDays(3).toString(), "stat-description");
        Span sevenDate = commonComponents.spanCrafter(currentDeliveryDate.plusDays(7).toString(), "stat-description");
        Span fourteenDate = commonComponents.spanCrafter(currentDeliveryDate.plusDays(14).toString(), "stat-description");
        Span thirtyDate = commonComponents.spanCrafter(currentDeliveryDate.plusDays(30).toString(), "stat-description");


        datePicker.addValueChangeListener(e -> {

            currentDeliveryDate = e.getValue();

            threeDate.setText(currentDeliveryDate.plusDays(3).toString());
            sevenDate.setText(currentDeliveryDate.plusDays(7).toString());
            fourteenDate.setText(currentDeliveryDate.plusDays(14).toString());
            thirtyDate.setText(currentDeliveryDate.plusDays(30).toString());
            currentDeliveryDateSpan.setText(e.getValue().toString());
            inDays.setText(String.format("in %d days", ChronoUnit.DAYS.between(LocalDate.now(),currentDeliveryDate)));
        });




        Button threeButton = new Button(buttonOverlay(3L,threeDate));
        threeButton.addClickListener(e->{
           LocalDate date = datePicker.getValue();
            date = date.plusDays(3);

           datePicker.setValue(date);
        });
        threeButton.setWidthFull();

        Button sevenButton = new Button(buttonOverlay(7L,sevenDate));
        sevenButton.setWidthFull();
        sevenButton.addClickListener(e->{
            LocalDate date = datePicker.getValue();
            date = date.plusDays(7);
            datePicker.setValue(date);
        });

        Button fourtheenButton = new Button(buttonOverlay(14L,fourteenDate));
        fourtheenButton.setWidthFull();
        fourtheenButton.addClickListener(e->{
            LocalDate date = datePicker.getValue();
            date = date.plusDays(14);
            datePicker.setValue(date);
        });

        Button thirtyButton = new Button(buttonOverlay(30L,thirtyDate));
        thirtyButton.setWidthFull();
        thirtyButton.addClickListener(e->{
            LocalDate date = datePicker.getValue();
            date = date.plusDays(30);
            datePicker.setValue(date);
        });



        VerticalLayout quickActions = new VerticalLayout();
        quickActions.setPadding(false);
        quickActions.add(
                commonComponents.spanCrafter("Quick options","stat-example"),
                threeButton,
                sevenButton,
                fourtheenButton,
                thirtyButton

        );










        main.add(
                commonComponents.descriptionCrafter("Change delivery date","set a new estimated delivery date for this material"),
                currentlyDate,
                quickActions,
                datePicker
        );

        dialog.add(
                main
        );


        dialog.open();
    }


    public HorizontalLayout buttonOverlay(Long days,Span span){
        HorizontalLayout leftSide = new HorizontalLayout();
        leftSide.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        leftSide.setAlignItems(FlexComponent.Alignment.CENTER);

        leftSide.add(
                commonComponents.iconCrafter(VaadinIcon.PLUS,"25px","Royalblue"),
                commonComponents.spanCrafter( days + " days","stat-example"),
                span
        );

        return leftSide;
    }


    public VerticalLayout specsOfTheMaterial(MaterialBriefDto mat){

        VerticalLayout island = new VerticalLayout();
        island.addClassName("island");
        island.setWidthFull();

        island.add(
                specCrafter(VaadinIcon.CUBES, "Current stock", String.format("%d %s", mat.getAmountLeft(), mat.getUnit())),

                specCrafter(VaadinIcon.EXCLAMATION_CIRCLE, "Minimum threshold", String.format("%d %s", mat.getMinThresh(), mat.getUnit())),

                specCrafter(VaadinIcon.EURO, "Unit price", String.format("€ %.2f / %s", mat.getUnitPrice(), mat.getUnit())),

                specCrafter(VaadinIcon.SCALE, "Unit", mat.getUnit()),

                specCrafter(VaadinIcon.TAGS, "Type", mat.getType().getDisplayName()),

                specCrafter(VaadinIcon.PICTURE, "Texture", mat.getMaterialTexture().getDisplayName())
        );

        return island;

    }
    public HorizontalLayout specCrafter(VaadinIcon icon, String name, String value){

        HorizontalLayout h = new HorizontalLayout();
        h.setWidthFull();

        h.add(
                commonComponents.iconCrafter(icon,"25px","grey"),
                commonComponents.spanCrafter(name,"stat-example"),
                commonComponents.spaceFiller(),
                commonComponents.spanCrafter(value,"stat-example")
        );


        return h;

    }




    public HorizontalLayout quickActionCrafter(VaadinIcon icon, String name, String desc){
        HorizontalLayout h = new HorizontalLayout();
        h.setAlignItems(FlexComponent.Alignment.CENTER);
        h.setWidthFull();
        h.addClassName("island-hover");
        h.addClassName("layout-flex");
        h.getStyle().set("position","relative");

        Icon pressIndicator = commonComponents.iconCrafter(VaadinIcon.ANGLE_RIGHT,"25px","grey");
        pressIndicator.getStyle().set("position","absolute").set("right","10px").set("top","40%");

        h.add(
                pressIndicator
        );




        h.add(
                commonComponents.itemInsideTheBox(icon,"RoyalBlue","rgba(59, 130, 246, 0.18)"),
                new Div(commonComponents.spanCrafter(name,"stat-example"),
                        commonComponents.spanCrafter(desc,"stat-description")),
                commonComponents.spaceFiller()
        );



        return h;
    }

    public HorizontalLayout actions(VaadinIcon icon, String name, String desc, String color){
        HorizontalLayout h = new HorizontalLayout();
        h.setAlignItems(FlexComponent.Alignment.CENTER);
        h.setWidthFull();
        h.addClassName("island-hover");

        h.getStyle().set("position","relative");

        Icon pressIndicator = commonComponents.iconCrafter(VaadinIcon.ANGLE_RIGHT,"25px","grey");
        pressIndicator.getStyle().set("position","absolute").set("right","10px").set("top","40%");

        String backgroundColor = "";
        String allColor = "";

        if(color.equals("BLUE")){
            backgroundColor = "rgba(59, 130, 246, 0.18)";
            allColor = "RoyalBlue";
        }
        if(color.equals("RED")){
            backgroundColor = "rgba(239, 68, 68, 0.18)";
            allColor = "Red";
        }


        h.add(
                commonComponents.itemInsideTheBox(icon,allColor,backgroundColor),
                new Div(commonComponents.spanCrafter(name,"stat-example"),
                        commonComponents.spanCrafterWordNoHide(desc,"stat-description")),
                pressIndicator
        );



        return h;
    }


    public void reloadDisplay(){
        Dialog dialog1 = dialogMemory.get(openTheDialog);
        dialog1.add(
                common.loadingOverlay("Reloading data", UI.getCurrent())
        );
    }

    public void closeAllDialogs() {

        allDialogs.forEach(dialog -> {
            if (dialog.isOpened()) {
                dialog.close();
            }
        });

        allDialogs.clear();
    }


}