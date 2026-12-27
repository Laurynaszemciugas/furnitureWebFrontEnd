package com.example.demo.Pages;

import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.ObjectConverter;
import com.example.demo.Common.Logic.SessionCrafter;
import com.example.demo.DTOS.BreadCrums.BreadCrumsDto;
import com.example.demo.DTOS.Client.Cart;
import com.example.demo.DTOS.Orders.OrderAddProducts;
import com.example.demo.Entity.*;
import com.example.demo.Entity.OrderJoin.OrderProducts;
import com.example.demo.Enums.ImageLogic;
import com.example.demo.Enums.PayMethod;
import com.example.demo.MainLayouts.Client.ClientMainLayout;
import com.example.demo.Pages.ClientPages.ClientHome;
import com.example.demo.Pages.ClientPages.Components.ProductUI;
import com.example.demo.Pages.Login.LoginPage;
import com.example.demo.Pages.Orders.OrderAdd.Components.OrderAddProductListAddRemove;
import com.example.demo.Services.LoginService.LoginService;
import com.example.demo.Services.Material.MaterialService;
import com.example.demo.Services.Orders.OrdersService;
import com.example.demo.Services.Products.ProductService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

import java.util.ArrayList;
import java.util.List;

@Route(value = "ClientOrder", layout = ClientMainLayout.class)

public class ClientOrderPage extends VerticalLayout implements BeforeEnterObserver {

    CommonComponents commonComponents;
    Common common;
    SessionCrafter sessionCrafter;
    OrdersService ordersService;
    OrderAddProductListAddRemove orderAddProductListAddRemove;
    ProductUI productUI;


    VerticalLayout main = new VerticalLayout();
    Orders order = new Orders();



    int orderStage = 1;
    Div orderStepHolder = new Div();



    // memory of oder details

    private Binder<Void> binder = new Binder<>();

    TextField fullname = new TextField("Full name");
    TextField email = new TextField("Email");
    TextField phoneNumber = new TextField("Phone");
    TextArea notes = new TextArea("Notes");
    TextArea address = new TextArea("Address");
    ComboBox<PayMethod> payMethodComboBox = new ComboBox<>("Payment method");

    String productionTime = "";

    boolean autoLoaded = false;




    LoginService loginService;
    ProductService productService;
    MaterialService materialService;
    ObjectConverter objectConverter;
    public ClientOrderPage(CommonComponents commonComponents, Common common, ProductService productService, MaterialService materialService,ProductUI productUI,OrdersService ordersService) {


        this.commonComponents = commonComponents;
        this.common = common;
        this.sessionCrafter = new SessionCrafter();
        this.materialService = materialService;
        this.productService = productService;
        this.objectConverter = new ObjectConverter();
        this.productUI = productUI;
        this.orderAddProductListAddRemove = new OrderAddProductListAddRemove(commonComponents,common,productService,materialService,objectConverter,productUI);
        this.ordersService = ordersService;


        address.setWidthFull();
        address.setHeight("120px");
        payMethodComboBox.setItems(PayMethod.values());
        payMethodComboBox.setItemLabelGenerator(PayMethod::name);
        notes.setWidthFull();
        notes.setHeight("250px");


        orderStepHolder.setWidthFull();

        setPadding(false);
        setSpacing(false);
        setSizeFull();
        setAlignItems(Alignment.CENTER);


        addClassName("animation-page");

        createBinder();



    }


    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {


        if(sessionCrafter.extractSession("Cart", List.class) == null || sessionCrafter.extractSession("Cart", List.class).isEmpty()){
            beforeEnterEvent.rerouteTo(ClientHome.class);
            commonComponents.cartIsEmpty();
            return;
        }

        removeAll();


        add(mainLayout());




    }

    public void stepTracker(){
        // preload order step traker
        orderStepHolder.removeAll();
        orderStepHolder.add(
                orderStage()
        );

        if(orderStage == 1){
            orderSummary();
        }
        if(orderStage == 2){
            orderDetails();
        }
        if(orderStage == 3){
            reviewPlaceOrder();
        }

    }

    public VerticalLayout mainLayout() {



        main.setMaxWidth("1650px");
        main.getStyle().set("margin-top", "5px");
        stepTracker();




        return main;
    }

    public void reviewPlaceOrder(){

        HorizontalLayout h = new HorizontalLayout();
        h.setWidthFull();



        VerticalLayout v = new VerticalLayout();
        v.setPadding(false);

        VerticalLayout customerInfo =new VerticalLayout();
        customerInfo.setPadding(false);
        customerInfo.setWidthFull();
        customerInfo.addClassName("island");

        customerInfo.add(
                commonComponents.doubleValueRow(commonComponents.iconCrafter(VaadinIcon.USER,"30px","RoyalBlue"),commonComponents.spanCrafter("Customer information", "activityFeed-name")),
                clientInfo(fullname.getLabel(),fullname.getValue()),
                clientInfo(email.getLabel(),email.getValue()),
                clientInfo(phoneNumber.getLabel(),phoneNumber.getValue()),
                clientInfo(notes.getLabel(),notes.getValue())

        );


        VerticalLayout otherInformation =new VerticalLayout();
        otherInformation.setPadding(false);
        otherInformation.setWidthFull();
        otherInformation.addClassName("island");
        otherInformation.add(
                commonComponents.doubleValueRow(commonComponents.iconCrafter(VaadinIcon.PACKAGE,"30px","RoyalBlue"),commonComponents.spanCrafter("Order information", "activityFeed-name")),
                clientInfo(address.getLabel(),address.getValue()),
                clientInfo(payMethodComboBox.getLabel(),payMethodComboBox.getValue().name())

        );

        v.add(
                customerInfo,
                otherInformation
        );

        h.add(
                v,
                orderAddProductListAddRemove.consumerOrderItemsPlaceOrder(order)

        );

        main.removeAll();
        main.add(
                commonComponents.breadCrums(new BreadCrumsDto("Home", "ClientFrontPage"),new BreadCrumsDto("Place order", null)),
                commonComponents.biefPageExplanation("Review & place order"),
                orderStepHolder,
                h,
                frontBackButtons()
        );
    }

    public HorizontalLayout clientInfo(String name, String value){

        HorizontalLayout h = new HorizontalLayout();

        h.add(
                commonComponents.spanCrafter(name,"stat-example"),
                commonComponents.spanCrafter(" - ", "stat-example"),
                commonComponents.spanCrafter(value,"stat-example-bold")
        );


        return h;
    }


    public void orderDetails(){
        VerticalLayout v =new VerticalLayout();
        v.setPadding(false);
        v.setWidthFull();

        if(!autoLoaded){

            if(common.isUserLoggedIn()){
                User user = sessionCrafter.extractSession("user_data", User.class);
                fullname.setValue(user.getFullName() == null ? "" : user.getFullName());
                email.setValue(user.getGmail() == null ? "" : user.getGmail());
                phoneNumber.setValue(user.getPhoneNumber() == null ? "" : user.getPhoneNumber());
                address.setValue(user.getAddress() == null ? "" :  user.getAddress());

            }
            autoLoaded = true;
        }

        FormLayout formLayout1 = new FormLayout();

        formLayout1.setWidthFull();
        formLayout1.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2),
                new FormLayout.ResponsiveStep("850px", 3)
        );

        formLayout1.add(fullname,email,phoneNumber,notes);

        formLayout1.setColspan(notes, 3);

        VerticalLayout customerInformation = new VerticalLayout();
        customerInformation.setWidthFull();
        customerInformation.addClassName("island");
        customerInformation.add(
                commonComponents.spanCrafter("Customer information", "activityFeed-name"),
                formLayout1
        );




        FormLayout formLayout2 = new FormLayout();

        formLayout2.setWidthFull();
        formLayout2.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2),
                new FormLayout.ResponsiveStep("850px", 3)
        );

        formLayout2.add(address, payMethodComboBox);

        formLayout2.setColspan(address, 3);

        VerticalLayout orderInformation = new VerticalLayout();
        orderInformation.setWidthFull();
        orderInformation.addClassName("island");
        orderInformation.add(
                commonComponents.spanCrafter("Order information", "activityFeed-name"),
                formLayout2
        );




        v.add(
                customerInformation,
                orderInformation
        );


        main.removeAll();
        main.add(
                commonComponents.breadCrums(new BreadCrumsDto("Home", "ClientFrontPage"),new BreadCrumsDto("Place order", null)),
                commonComponents.biefPageExplanation("Order details"),
                orderStepHolder,
                v,
                frontBackButtons()
        );
    }


    public void orderSummary(){
        main.removeAll();

        // start an order

        List<Cart> items = sessionCrafter.extractSession("Cart", List.class);

        // convert form cart to orderaddproduts to be able to add custom in the future
        List<OrderProducts> orderProducts = new ArrayList<>();
        for(var s : items){
            OrderProducts orderNewItem = new OrderProducts();
            orderNewItem.setAmountOfProduct(s.getAmountSelected());


            List<ProductImageData> productImageData = new ArrayList<>();
            ProductImageData images = new ProductImageData();
            images.setImageUrl(s.getImageUrl());
            images.setImageLogic(ImageLogic.Main);
            productImageData.add(images);



            // multi product
            if(s.getMultiVariantId() != null){


                ProductMultiple productMultiple = new ProductMultiple();
                productMultiple.setImages(productImageData);
                productMultiple.setProductName(s.getProductName());
                productMultiple.setId(s.getMultiVariantId());
                productMultiple.setPrice(s.getPrice());
                productMultiple.setColor(s.getColor());
                productMultiple.setUuid(s.getUuid());
                productMultiple.setSku(s.getSku());
                productMultiple.setCategory(s.getCategory());
                productMultiple.setDiscount(Double.valueOf(s.getDiscount()));
                orderNewItem.setAmountOfProduct(s.getAmountSelected());

                orderNewItem.setProductMultiple(productMultiple);

            }
            //Normal product
            else{

                Product product = new Product();
                product.setImages(productImageData);
                product.setProductName(s.getProductName());
                product.setId(s.getProductId());
                product.setPrice(s.getPrice());
                product.setColor(s.getColor());
                product.setCategory(s.getCategory());
                product.setUuid(s.getUuid());
                product.setSku(s.getSku());
                product.setDiscount(Double.valueOf(s.getDiscount()));
                orderNewItem.setAmountOfProduct(s.getAmountSelected());

                orderNewItem.setProduct(product);



            }



            orderProducts.add(
                    orderNewItem
            );

        }

        order.setProductsData(orderProducts);




        VerticalLayout v = new VerticalLayout();
        v.setPadding(false);

        VerticalLayout productEstimatedTime = new VerticalLayout();
        productEstimatedTime.setPadding(false);
        productEstimatedTime.add(
                commonComponents.spanCrafter("Production (estimated)", "stat-example")
        );




        HorizontalLayout lastHolder = new HorizontalLayout();
        lastHolder.setWidthFull();
        lastHolder.setJustifyContentMode(JustifyContentMode.BETWEEN);
        lastHolder.add(
                productEstimatedTime,
                frontBackButtons()
        );


        v.add(
                orderAddProductListAddRemove.consumerOrderItems(order,true),
                lastHolder
        );



        main.add(
                commonComponents.breadCrums(new BreadCrumsDto("Home", "ClientFrontPage"),new BreadCrumsDto("Place order", null)),
                commonComponents.biefPageExplanation("Place order"),
                orderStepHolder,
                v
        );



    }

    public HorizontalLayout frontBackButtons(){

        HorizontalLayout h = new HorizontalLayout();
        h.setWidthFull();
        h.setJustifyContentMode(JustifyContentMode.END);

        Button front = new Button("Continue" , VaadinIcon.ARROW_RIGHT.create());
        front.addThemeVariants(ButtonVariant.PRIMARY);
        front.addClickListener(e->{


            if(orderStage == 1 || orderStage == 3){
                orderStage++;
                stepTracker();
                return;
            }

            if (orderStage == 2 && binder.validate().isOk()) {
                orderStage++;
                stepTracker();
            }
            if(!binder.validate().isOk()){
                commonComponents.showNotification("Form is not filled properly", 3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.ERROR);
            }




        });


        Button back = new Button("Back" , VaadinIcon.ARROW_LEFT.create());
        back.addThemeVariants(ButtonVariant.PRIMARY);
        back.addClickListener(e->{
            orderStage--;
            stepTracker();
        });


        Button addOrder = new Button("Add order" , VaadinIcon.PLUS.create());
        addOrder.addThemeVariants(ButtonVariant.PRIMARY);
        addOrder.addClickListener(e->{

            order.setOrderCreatedByName(fullname.getValue());
            order.setOrderCreatedByGmail(email.getValue());
            order.setPhoneNumber(phoneNumber.getValue());
            order.setUserNote(notes.getValue());
            order.setBillingAddress(address.getValue());
            order.setPayMethod(payMethodComboBox.getValue());



            ordersService.saveNewOrder(order);

        });

        if(orderStage == 1){
            h.add(
                    front
            );
        }

        if(orderStage == 2){
            h.add(
                    back,front
            );
        }

        if(orderStage == 3){
            h.add(
                    back,
                    addOrder
            );
        }



        return h;
    }


    // order stages that displays where user is
    public HorizontalLayout orderStage(){

        HorizontalLayout h = new HorizontalLayout();
        h.setJustifyContentMode(JustifyContentMode.BETWEEN);
        h.addClassName("island");
        h.setWidthFull();

        h.add(
                bubbleCrafter(1,"Order items"),
                bubbleCrafter(2,"Order details"),
                bubbleCrafter(3,"Review & place order")
        );



        return h;
    }

    // creaftes the stages
    public HorizontalLayout bubbleCrafter(int step, String stepName){

        Span span = commonComponents.spanCrafter(String.valueOf(step),"stat-example-bold");
        span.getStyle().setColor("White");

        VerticalLayout v = new VerticalLayout(span);
        v.getStyle().setPosition(Style.Position.RELATIVE);
        v.setAlignItems(Alignment.CENTER);
        v.setJustifyContentMode(JustifyContentMode.CENTER);

        v.setHeight("50px");
        v.setWidth("50px");
        v.getStyle().setBorderRadius("50%");

        if(orderStage == step || orderStage > step){
            v.getStyle().setBackgroundColor("RoyalBlue");

            if(orderStage > step) {
                v.removeAll();
                v.add(
                        commonComponents.iconCrafter(VaadinIcon.CHECK, "25px", "white")
                );
            }
        }
        else{
            v.getStyle().setBackgroundColor("Grey");

        }

        HorizontalLayout h = new HorizontalLayout();

        h.setAlignItems(Alignment.CENTER);
        h.setJustifyContentMode(JustifyContentMode.CENTER);
        h.setWidthFull();

        Span stepNameHolder =  commonComponents.spanCrafter(stepName,"stat-example");
        stepNameHolder.setWidth("150px");

        h.add(
                v,
                stepNameHolder
        );

        if(step  <= 2){

            VerticalLayout line = new VerticalLayout();
            line.setHeight("20px");
            line.addClassName("island");

            h.add(
            );
        }


        return h;
    }


    private void createBinder() {

        binder.forField(fullname)
                .asRequired("Full name is required")
                .bind(value -> "", (bean, value) -> {});

        binder.forField(email)
                .asRequired("Email is required")
                .withValidator(value -> value.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"),
                        "Invalid email")
                .bind(value -> "", (bean, value) -> {});

        binder.forField(phoneNumber)
                .asRequired("Phone is required")
                .bind(value -> "", (bean, value) -> {});

        binder.forField(address)
                .asRequired("Address is required")
                .bind(value -> "", (bean, value) -> {});

        binder.forField(payMethodComboBox)
                .asRequired("Payment method is required")
                .bind(value -> PayMethod.values()[0], (bean, value) -> {});
    }


}
