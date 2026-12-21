package com.example.demo.Pages.EmployeePage.Page.Components;

import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.SessionCrafter;
import com.example.demo.Enums.ImageLogic;
import com.example.demo.Enums.Priority;
import com.example.demo.Enums.Role;
import com.example.demo.Services.EmployeeService.EmployeeActiveOrders;
import com.example.demo.Services.Orders.OrdersService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.shared.Tooltip;

import java.util.List;

public class DisplayActiveOrders {

    CommonComponents commonComponents;
    Common common;


    OrdersService ordersService;

    SessionCrafter sessionCrafter;

    public DisplayActiveOrders(CommonComponents commonComponents, Common common, OrdersService ordersService) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.ordersService = ordersService;

        this.sessionCrafter = new SessionCrafter();

    }

    public Component myActiveOrders(List<EmployeeActiveOrders> employeeActiveOrders, boolean includeExtraData){

        VerticalLayout v = new VerticalLayout();
        v.addClassName("animated-card");
        v.setWidthFull();
        v.addClassName("island");




        Span span = commonComponents.spanCrafter(ordersService.findHowManyItemsAreActive()+ " available","stat-example");
        span.addClassNames("new-badge","status-in-progress");


        Button viewAll = new Button("View all", e-> common.customNavigate("ActiveOrderPage"));
        viewAll.setSuffixComponent(VaadinIcon.ANGLE_RIGHT.create());

        HorizontalLayout h = new HorizontalLayout();
        h.setWidthFull();
        h.setPadding(false);
        h.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        h.add(
                commonComponents.doubleValueRow(commonComponents.spanCrafter("My active orders","activityFeed-name"),span),
                commonComponents.spaceFiller(),
                viewAll
        );


        Grid<EmployeeActiveOrders> grid = new Grid<>(EmployeeActiveOrders.class,false);
        grid.setItems(employeeActiveOrders);
        grid.setAllRowsVisible(true);

        grid.addComponentColumn(e->{


            VerticalLayout va = new VerticalLayout();
            va.setPadding(false);


            String mainImageUrl = "";
            Long totalSteps = 0L;
            Long totalStepsCompleted = 0L;


            totalSteps = 0L;
            totalStepsCompleted = 0L;

            String sku = "";

            Long totalItems = 0L;

            for(var product : e.getOrder().getProductsData()){


                totalItems++;

                if(product.getCustomProduct() == null) {
                    for (var images : product.getProduct().getImages()) {
                        if (images.getImageLogic().equals(ImageLogic.Main)) {
                            mainImageUrl = images.getImageUrl();
                        }
                    }
                }

                for(var steps : product.getOrderSteps()){

                    totalSteps += steps.getStepsNeeded();
                    totalStepsCompleted += steps.getStepsCompleted();

                }
                System.out.println(totalSteps + "TOTAL STEPS");

                if(product.getCustomProduct() == null) {
                    sku = product.getProduct().getSku();
                }
                else {
                    sku = "Custom product";
                }
            }


            va.add(activeOrdersPreview(e.getOrder().getPriority(), e.getOrder().getId(),mainImageUrl,"Product name","",totalItems,totalSteps,totalStepsCompleted));


            return va;


        }).setFlexGrow(1);







        if(employeeActiveOrders.isEmpty()){
            v.add(
                    h,
                    commonComponents.noDataFound()
            );
        }
        else{
            v.add(
                    h,
                    grid
            );
        }

        if(!includeExtraData){
            return grid;
        }
        else{
            return v;
        }




    }


    public VerticalLayout activeOrdersPreview(Priority priority, Long id, String mainImage, String productName, String productSKU, Long howMany, Long totalSteps, Long totalStepsCompleted){


        Role role = sessionCrafter.extractSession("user_role", Role.class);

        // REM
        HorizontalLayout stepsRequired = new HorizontalLayout();
        stepsRequired.setWidthFull();
        stepsRequired.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);







        HorizontalLayout h = new HorizontalLayout();
        h.setAlignItems(FlexComponent.Alignment.CENTER);
        h.setWidthFull();
        h.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        h.addClassName("layout-flex");

        Image image = commonComponents.imageCrafter(mainImage.isBlank()? "No_picture.png" : mainImage,"100px","100px","5px");

        VerticalLayout nameSku = new VerticalLayout();
        nameSku.setMaxWidth("150px");

        Span productNameSpan =  commonComponents.spanCrafterWordNoHide("order - #"+id,"stat-example");
        Tooltip.forComponent(productNameSpan)
                .withText(productName);

        Span productSKUSpan = commonComponents.spanCrafterWordNoHide(productSKU,"stat-description");
        Tooltip.forComponent(productSKUSpan)
                .withText(productSKU);

        nameSku.add(
                productNameSpan,
                productSKUSpan
        );

        Span pcs = new Span(String.format("%d %s",howMany,"Pcs"));
        pcs.getStyle().set("width", "fit-content");
        pcs.addClassNames("stock-badge","status-pending");


        // progress bar

        double percentage = 1;

        if(totalSteps != 0) {
            percentage = Double.valueOf(totalStepsCompleted) / Double.valueOf(totalSteps);

        }

        ProgressBar progressBar = new ProgressBar();
        progressBar.setHeight("10px");
        progressBar.setWidth("300px");

        progressBar.setValue(percentage);


        Span statusDisplay = commonComponents.spanCrafter(priority.getDisplayName(),"stat-example");
        statusDisplay.getStyle().set("width", "fit-content");
        statusDisplay.addClassName("stock-badge");

        switch (priority){

            case OVERDUE -> statusDisplay.addClassName("status-cancelled");
            case LOW_PRIORITY -> statusDisplay.addClassName("status-finished");
            case MEDIUM_PRIORITY -> statusDisplay.addClassName("status-in-progress");
            default -> statusDisplay.addClassName("status-none");


        }


        HorizontalLayout allHolder = new HorizontalLayout();
        allHolder.setAlignItems(FlexComponent.Alignment.CENTER);

        allHolder.setWidth("1000px");
        allHolder.setPadding(false);
        allHolder.addClassName("layout-flex");

        allHolder.add(
                image,
                nameSku,
                statusDisplay,
                pcs,
                progressBar,
                commonComponents.spanCrafter(String.format("%.0f %s",percentage*100,"%"),"stat-example"),
                commonComponents.spanCrafter(String.format("%d/%d",totalStepsCompleted,totalSteps),"stat-example")
        );

        Button viewDetails = new Button("Continue work");
        viewDetails.addThemeVariants(ButtonVariant.PRIMARY);
        viewDetails.addClickListener(e->{
            UI.getCurrent().navigate("OrderActive/" + id );
        });


        h.add(
                allHolder,
                viewDetails

        );

        VerticalLayout v = new VerticalLayout();


        v.add(
                h
        );

        if(role.equals(Role.ADMIN)){
            viewDetails.setText("Expand");
        }


        return v;
    }



}
