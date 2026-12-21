package com.example.demo.Pages.Products.Components;

import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.SessionCrafter;
import com.example.demo.DTOS.Common.ListExtraDetailsGrid;
import com.example.demo.DTOS.Common.ListStepsToPrepare;
import com.example.demo.DTOS.Material.MaterialInfo;
import com.example.demo.DTOS.Orders.OrdersFeedData;
import com.example.demo.Enums.SpecTypes;
import com.example.demo.Services.Material.MaterialService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;


@Setter
public class Grids {


    CommonComponents commonComponents;
    Common common;
    SessionCrafter sessionCrafter;

    MaterialService materialService;

    Consumer<Long> consumer;

    List<MaterialInfo> materialInfos = new ArrayList<>();

    Span totalPrice = new Span("Total material cost - 0.0 Eur");


    public Grids(CommonComponents commonComponents, Common common, MaterialService materialService) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.materialService = materialService;
        this.sessionCrafter = new SessionCrafter();


        totalPrice.addClassName("stat-example");

    }


// grid crafters

    public VerticalLayout materialGridCrafter(Grid<MaterialInfo> productFeedModelGrid, List<MaterialInfo> listMaterialGrids){

        VerticalLayout v = new VerticalLayout();
        v.addClassName("island");
        v.setPadding(false);


        productFeedModelGrid.removeAllColumns();

        materialInfos = listMaterialGrids;

        Button addNewMaterial = new Button("Add new material", VaadinIcon.PLUS.create());
        addNewMaterial.addThemeVariants(ButtonVariant.PRIMARY);

        addNewMaterial.addClickListener(e->{
           callDialog(listMaterialGrids);
        });




        productFeedModelGrid.addComponentColumn(row -> {

                    HorizontalLayout h = new HorizontalLayout();
                    h.setAlignItems(FlexComponent.Alignment.CENTER);
                    Span span = commonComponents.spanCrafter(row.getMaterialName(),"stat-example");
                    Image image = commonComponents.imageCrafter(row.getImageUrl(), "70px","70px","5px");

                    h.add(
                            image,
                            span
                    );

                    return h;
                })
                .setHeader("Material")
                .setAutoWidth(true);



        productFeedModelGrid.addComponentColumn(row -> {

                    Span span = commonComponents.spanCrafter(row.getInStock().toString(),"stat-example");

                    return span;

                })
                .setHeader("Material stock")
                .setAutoWidth(true);


        productFeedModelGrid.addComponentColumn(row -> {

                    Span span = commonComponents.spanCrafter(row.getUnitPrice() + " Eur", "stat-example");

                    return span;
                })
                .setHeader("Material unit cost")
                .setAutoWidth(true);


        productFeedModelGrid.addComponentColumn(row -> {

                    IntegerField textField = new IntegerField();
                    textField.setStepButtonsVisible(true);
                    textField.setMin(0);
                    textField.setValue(Math.toIntExact(row.getAmountTaken()));

                    textField.addValueChangeListener(e->{
                       for(var s : listMaterialGrids){
                           if(s.getId().equals(row.getId())){
                               s.setAmountTaken(Long.valueOf(textField.getValue()));
                           }
                       }
                        calculateTotal();
                        upgradeMaterialGrid(productFeedModelGrid,listMaterialGrids);
                    });

                    return textField;
                })
                .setHeader("Amount of material")
                .setAutoWidth(true);



        productFeedModelGrid.addComponentColumn(row ->{

            Button remove = new Button("", commonComponents.iconCrafter(VaadinIcon.TRASH,"25px","red"));

            HorizontalLayout h = new HorizontalLayout();
            h.setWidthFull();
            h.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
            h.add(remove);


            remove.addClickListener(e->{
                listMaterialGrids.remove(row);
                upgradeMaterialGrid(productFeedModelGrid,listMaterialGrids);

            });


            return h;

        }).setHeader("Actions").setAutoWidth(true);


        calculateTotal();

        productFeedModelGrid.setHeight("600px");

        HorizontalLayout h = new HorizontalLayout();
        h.setAlignItems(FlexComponent.Alignment.CENTER);
        h.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        h.setWidthFull();
        h.add(
                addNewMaterial,
                totalPrice
        );

        v.add(
                commonComponents.spanCrafter("Required Materials","activityFeed-name"),
                productFeedModelGrid,
                h

        );

        return v;


    }

    // material list dialog where user can select
    public void callDialog(List<MaterialInfo> materialInfoList){

        Dialog dialog = new Dialog();
        dialog.removeAll();
        dialog.close();
        dialog.setWidth("800px");
        commonComponents.dialogCloseButton(dialog);

        VerticalLayout main = new VerticalLayout();
        main.setHeight("500px");
        main.setPadding(false);

        List<MaterialInfo> materialInfos = materialService.getAllAvailableMaterials("All");

        Grid<MaterialInfo> productFeedModelGrid = new Grid<>(MaterialInfo.class,false);
        productFeedModelGrid.setItems(materialInfos);


        productFeedModelGrid.addComponentColumn(row -> {


                    HorizontalLayout h = new HorizontalLayout();
                    h.setAlignItems(FlexComponent.Alignment.CENTER);
                    Span span = commonComponents.spanCrafter(row.getMaterialName(),"stat-example");
                    Image image = commonComponents.imageCrafter(row.getImageUrl(), "70px","70px","5px");

                    h.add(
                            image,
                            span
                    );

                    return h;
                })
                .setHeader("Material")
                .setAutoWidth(true);



        productFeedModelGrid.addComponentColumn(row -> {

                    Span span = commonComponents.spanCrafter(row.getInStock().toString(),"stat-example");

                    return span;
                })
                .setHeader("Stock of the material")
                .setAutoWidth(true);



        productFeedModelGrid.addComponentColumn(row ->{

            Span span = commonComponents.spanCrafter(String.format("%.2f Eur", row.getUnitPrice()),"stat-example");

            return span;

        }).setHeader("Cost per unit").setAutoWidth(true);


        productFeedModelGrid.addComponentColumn(row ->{

            Button select = new Button("Select");

            if(materialInfoList.stream().anyMatch(p-> p.getId().equals(row.getId()))){
                select.setText("Selected");
            }

            select.addClickListener(e->{

                    if (materialInfoList.stream().anyMatch(p -> p.getId().equals(row.getId()))) {
                        commonComponents.showNotification("Material already selected", 3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.WARNING);

                    }

                else {

                    consumer.accept(row.getId());
                }
                dialog.close();
            });

            return select;

        }).setHeader("Actions").setAutoWidth(true);

        productFeedModelGrid.setHeight("600px");



        TextField field = new TextField("Search");
        field.setWidth("400px");
        field.setClearButtonVisible(true);
        field.setPrefixComponent(VaadinIcon.SEARCH.create());
        field.setValueChangeMode(ValueChangeMode.EAGER);













        field.addValueChangeListener(e->{

            UI ui = UI.getCurrent();
            String jwt = sessionCrafter.extractSession("JWT", String.class);

            main.removeAll();
            main.add(common.loadingOverlay("Searching materials",ui));



            CompletableFuture
                    .supplyAsync(()->{

                        List<MaterialInfo> items = materialService.getAllAvailableMaterialsJWT(e.getValue().isBlank() ? "All" : e.getValue(),jwt);
                        common.timer(250);
                        return items;
                    })
                    .thenAccept(ee->{
                        ui.access(() -> {
                            main.removeAll();
                            if(ee.isEmpty()){
                                main.add(
                                        commonComponents.noDataFound()
                                );
                            }
                            else{
                                productFeedModelGrid.setItems(ee);
                                main.add(
                                        productFeedModelGrid
                                );
                            }


                        });
                    });

        });

        main.add(
                productFeedModelGrid
        );

        dialog.add(
                field,
                main
        );




        dialog.open();
    }

    public void calculateTotal(){
        Double sum = 0.0;
        for(var s : materialInfos){
            sum+= s.getUnitPrice()*s.getAmountTaken();
        }
        totalPrice.setText("Total material cost - " + sum + " Eur");
    }

    public Grid<ListExtraDetailsGrid> extraDetailsGridCrafter(List<ListExtraDetailsGrid> listExtraDetailsGrids,Grid<ListExtraDetailsGrid> extraDetailsGrid){

        extraDetailsGrid.removeAllColumns();

        extraDetailsGrid.addComponentColumn(ListExtraDetailsGrid::getSpecName)
                .setHeader("Specification name").setAutoWidth(true);

        extraDetailsGrid.addComponentColumn(ListExtraDetailsGrid::getSpecDescription)
                .setHeader("Specification description").setAutoWidth(true);


        extraDetailsGrid.addComponentColumn(e->{

            e.getSpecTypes().addValueChangeListener(ee->{

                boolean widthExists = false;
                boolean heightExists = false;
                boolean depthExists = false;

                for(var s : listExtraDetailsGrids){




                    //skip the current item
                    if(e.getSpecTypes().equals(s.getSpecTypes())){
                        continue;
                    }



                    if(s.getSpecTypes().getValue().equals(SpecTypes.DEPTH)){
                        depthExists = true;
                    }
                    if(s.getSpecTypes().getValue().equals(SpecTypes.HEIGHT)){
                        heightExists = true;
                    }
                    if(s.getSpecTypes().getValue().equals(SpecTypes.WIDTH)){
                        widthExists = true;
                    }

                }



                if(ee.isFromClient() && depthExists && ee.getValue().equals(SpecTypes.DEPTH)){
                    commonComponents.showNotification("Depth is already used ",3000, Notification.Position.BOTTOM_CENTER,NotificationVariant.LUMO_SUCCESS);
                    e.getSpecTypes().setValue(SpecTypes.DEFAULT);
                }
                if(ee.isFromClient() && heightExists && ee.getValue().equals(SpecTypes.HEIGHT)){
                    commonComponents.showNotification("Height is already used ",3000, Notification.Position.BOTTOM_CENTER,NotificationVariant.LUMO_SUCCESS);
                    e.getSpecTypes().setValue(SpecTypes.DEFAULT);
                }

                if(ee.isFromClient() && widthExists && ee.getValue().equals(SpecTypes.WIDTH)){
                    commonComponents.showNotification("Width is already used ",3000, Notification.Position.BOTTOM_CENTER,NotificationVariant.LUMO_SUCCESS);
                    e.getSpecTypes().setValue(SpecTypes.DEFAULT);
                }




            });


            return e.getSpecTypes();

        }).setHeader("Specification type").setAutoWidth(true);

        extraDetailsGrid.addComponentColumn(row ->{

            Button remove = commonComponents.buttonThemeAndIconNoNavigate("",ButtonVariant.SMALL,VaadinIcon.TRASH,"RED");

            HorizontalLayout h = new HorizontalLayout();
            h.setWidthFull();
            h.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
            h.add(remove);


            remove.addClickListener(e->{
                listExtraDetailsGrids.remove(row);
                upgradeExtraDetailsGrid(listExtraDetailsGrids,extraDetailsGrid);
            });


            return h;

        }).setHeader("Actions").setAutoWidth(true);

        return extraDetailsGrid;

    }

    public Grid<ListStepsToPrepare> preparationSteps(List<ListStepsToPrepare> listStepsToPrepares, Grid<ListStepsToPrepare> listStepsToPrepareGrid){

        listStepsToPrepareGrid.removeAllColumns();

        listStepsToPrepareGrid.addComponentColumn(e->{


                    int i = 1;
                    for(var s : listStepsToPrepares){
                        s.setStep(Long.valueOf(i++));
                    }

                return commonComponents.spanCrafter(e.getStep().toString(), "stat-example");


                })
                .setHeader("Step").setAutoWidth(true);

        listStepsToPrepareGrid.addComponentColumn(ListStepsToPrepare::getStepName)
                .setHeader("Step name").setAutoWidth(true);

        listStepsToPrepareGrid.addComponentColumn(ListStepsToPrepare::getStepDescription)
                .setHeader("Step description").setAutoWidth(true);

        listStepsToPrepareGrid.addComponentColumn(row ->{

            Button remove = new Button("", commonComponents.iconCrafter(VaadinIcon.TRASH,"25px","red"));

            HorizontalLayout h = new HorizontalLayout();
            h.setWidthFull();
            h.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
            h.add(remove);


            remove.addClickListener(e->{
                listStepsToPrepares.remove(row);
                int i = 1;
                for(var s : listStepsToPrepares){
                    s.setStep(Long.valueOf(i++));
                }

                updateStepGrid(listStepsToPrepares,listStepsToPrepareGrid);
            });


            return h;

        }).setHeader("Actions").setAutoWidth(true);

        return listStepsToPrepareGrid;

    }




// update

    public void upgradeMaterialGrid(Grid<MaterialInfo> productFeedModelGrid, List<MaterialInfo> listMaterialGrids){
        productFeedModelGrid.setItems(listMaterialGrids);
    }

    public void upgradeExtraDetailsGrid(List<ListExtraDetailsGrid> listExtraDetailsGrids,Grid<ListExtraDetailsGrid> extraDetailsGrid){
        extraDetailsGrid.setItems(listExtraDetailsGrids);
    }

    public void updateStepGrid(List<ListStepsToPrepare> listExtraDetailsGrids,Grid<ListStepsToPrepare> extraDetailsGrid){

        extraDetailsGrid.setItems(listExtraDetailsGrids);
    }






}
