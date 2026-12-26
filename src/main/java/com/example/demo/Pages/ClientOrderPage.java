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
import com.example.demo.Enums.OrderStatus;
import com.example.demo.MainLayouts.Client.ClientMainLayout;
import com.example.demo.Pages.ClientPages.Components.ProductUI;
import com.example.demo.Pages.Orders.OrderAdd.Components.OrderAddProductListAddRemove;
import com.example.demo.Pages.Orders.OrderAdd.Components.OrderGridProductRemoveAdd;
import com.example.demo.Services.LoginService.LoginService;
import com.example.demo.Services.Material.MaterialService;
import com.example.demo.Services.Products.ProductService;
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
import com.vaadin.flow.component.textfield.IntegerField;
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
    OrderAddProductListAddRemove orderAddProductListAddRemove;
    ProductUI productUI;


    int orderStage = 1;


    LoginService loginService;
    ProductService productService;
    MaterialService materialService;
    ObjectConverter objectConverter;
    public ClientOrderPage(CommonComponents commonComponents, Common common, ProductService productService, MaterialService materialService,ProductUI productUI) {


        this.commonComponents = commonComponents;
        this.common = common;
        this.sessionCrafter = new SessionCrafter();
        this.materialService = materialService;
        this.productService = productService;
        this.objectConverter = new ObjectConverter();
        this.productUI = productUI;
        this.orderAddProductListAddRemove = new OrderAddProductListAddRemove(commonComponents,common,productService,materialService,objectConverter,productUI);





        setPadding(false);
        setSpacing(false);
        setSizeFull();
        setAlignItems(Alignment.CENTER);


        addClassName("animation-page");





    }


    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {

        removeAll();


        add(mainLayout());




    }

    public VerticalLayout mainLayout() {


        VerticalLayout verticalLayout = new VerticalLayout();
        verticalLayout.setMaxWidth("1650px");
        verticalLayout.getStyle().set("margin-top", "5px");


        verticalLayout.add(
                commonComponents.breadCrums(new BreadCrumsDto("Home", "ClientFrontPage"),new BreadCrumsDto("Place order", null)),
                commonComponents.biefPageExplanation("Place order"),
                orderStage(),
                orderSummary()
        );



        return verticalLayout;
    }




    public VerticalLayout orderSummary(){

        // start an order
        Orders order = new Orders();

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

        Grid<OrderAddProducts> orderItems  = new Grid<>();







        VerticalLayout v = new VerticalLayout();
        v.setPadding(false);


        Button addCustomProduct = new Button("Add custom request", VaadinIcon.PLUS.create());
        addCustomProduct.addThemeVariants(ButtonVariant.PRIMARY);



        v.add(
                orderAddProductListAddRemove.consumerOrderItems(order,true)
        );



        return v;
    }

    public void assembleGrid(Grid<OrderAddProducts> orderItems, List<OrderAddProducts> selectedProducts, Orders orders){


        orderItems.addComponentColumn(e->{

            Image image = commonComponents.imageCrafter(e.getMainImage() == null ? "No_picture.png" : e.getMainImage() ,"80px","80px","15px");

            Span productName = commonComponents.spanCrafterWordNoHide(e.getProductName() == null ? "None" : e.getProductName(),"stat-example");
            Span productSku = commonComponents.spanCrafterWordNoHide(e.getSku() == null ? "None" : e.getSku(),"stat-title");






            VerticalLayout nameHolder = new VerticalLayout();
            nameHolder.add(
                    productName,
                    productSku

            );

            if(e.getColor() != null){
                VerticalLayout circle = new VerticalLayout();
                circle.setWidth("25px");
                circle.setHeight("25px");
                circle.getStyle().setBorderRadius("50%");
                circle.getStyle().setBackgroundColor(e.getColor());

                nameHolder.add(
                        circle
                );
            }

            HorizontalLayout productHolder = new HorizontalLayout();
            productHolder.setAlignItems(FlexComponent.Alignment.CENTER);
            productHolder.add(
                    image,
                    nameHolder
            );



            return  productHolder;
        }).setAutoWidth(true).setHeader("Product");




        orderItems.addComponentColumn(e->{

            Span productPrice = commonComponents.spanCrafterWordNoHide(e.getPrice() == null ? "None" : String.format("%.2f %s",e.getPrice(),"Eur"),"stat-example");

            return  productPrice;
        }).setAutoWidth(true).setHeader("Price");

        orderItems.addComponentColumn(e->{

            IntegerField quantity = new IntegerField();
            quantity.setStep(1);
            quantity.setMin(1);
            quantity.setMax(100);
            quantity.setValue(e.getAmountSelected() == null ? 1: e.getAmountSelected().intValue());
            quantity.setStepButtonsVisible(true);


            quantity.addValueChangeListener(ee->{

                if(ee.isFromClient()) {
                    e.setAmountSelected(Long.valueOf(String.valueOf(ee.getValue())));
                    updateGrid(orderItems, selectedProducts);
//                    calculateTotal(selectedProducts);

                    if (orders.getProductsData() != null) {
                        orders.getProductsData().clear();
                    }
                    List<OrderProducts> orderProducts = new ArrayList<>();
                    for (var s : selectedProducts) {


                        // Normal product
                        Product product = new Product();
                        product.setId(s.getId());


                        // Multi variant product
                        ProductMultiple productMultiple = new ProductMultiple();
                        productMultiple.setId(s.getId());

                        // Custom product
                        CustomProduct customProduct = new CustomProduct();
                        customProduct.setId(s.getId());
                        customProduct.setUuid(s.getUuid());
                        customProduct.setColor(s.getColor());
                        customProduct.setMaterialType(s.getMaterialType());
                        customProduct.setProductName(s.getProductName());
                        customProduct.setProductDescription(s.getProductDescription());
                        customProduct.setNotes(s.getNotes());
                        customProduct.setWidth(s.getWidth());
                        customProduct.setHeight(s.getHeight());
                        customProduct.setDepth(s.getDepth());
                        customProduct.setPrice(s.getPrice());
                        customProduct.setImages(s.getImages());
                        customProduct.setMaterials(s.getMaterials());
                        customProduct.setProductFinishSteps(s.getProductFinishSteps());



                        OrderProducts orderProducts1 = new OrderProducts();
                        orderProducts1.setAmountOfProduct(s.getAmountSelected());


                        if(s.getVariant()){
                            orderProducts1.setProduct(null);
                            orderProducts1.setProductMultiple(productMultiple);
                            orderProducts1.setCustomProduct(null);
                        }
                        if(!s.getVariant()){
                            orderProducts1.setProduct(product);
                            orderProducts1.setProductMultiple(null);
                            orderProducts1.setCustomProduct(null);
                        }
                        if(s.getCustomProduct()){
                            orderProducts1.setProduct(null);
                            orderProducts1.setProductMultiple(null);
                            orderProducts1.setCustomProduct(customProduct);
                        }

                        orderProducts.add(orderProducts1);
                    }
                    orders.setProductsData(orderProducts);
                }
            });

            return  quantity;
        }).setAutoWidth(true).setHeader("Quantity");




        orderItems.addComponentColumn(e->{
//            calculateTotal(selectedProducts);
            Button deleteProduct = new Button("", commonComponents.iconCrafter(VaadinIcon.TRASH,"25px","red"));
            Button moveToProduct = new Button("Search for product", VaadinIcon.GLASSES.create());



            moveToProduct.addClickListener(ee -> {
                UI.getCurrent().getPage().open("ProductPreview/" + e.getId(), "_blank");
            });


            deleteProduct.addClickListener(ee->{
                selectedProducts.removeIf(item-> item.getUuid().equals(e.getUuid()));
                updateGrid(orderItems, selectedProducts);
//                calculateTotal(selectedProducts);

                if(orders.getProductsData() != null) {
                    orders.getProductsData().clear();
                }

                List<OrderProducts> orderProducts = new ArrayList<>();
                for (var s : selectedProducts) {

                    Product product = new Product();
                    ProductMultiple productMultiple = new ProductMultiple();

                    productMultiple.setId(s.getId());
                    productMultiple.setUuid(s.getUuid());
                    product.setId(s.getId());
                    product.setUuid(s.getUuid());



                    CustomProduct customProduct = new CustomProduct();
                    customProduct.setId(s.getId());
                    customProduct.setUuid(s.getUuid());
                    customProduct.setColor(s.getColor());
                    customProduct.setMaterialType(s.getMaterialType());
                    customProduct.setProductName(s.getProductName());
                    customProduct.setProductDescription(s.getProductDescription());
                    customProduct.setNotes(s.getNotes());
                    customProduct.setWidth(s.getWidth());
                    customProduct.setHeight(s.getHeight());
                    customProduct.setDepth(s.getDepth());
                    customProduct.setPrice(s.getPrice());
                    customProduct.setImages(s.getImages());
                    customProduct.setMaterials(s.getMaterials());
                    customProduct.setProductFinishSteps(s.getProductFinishSteps());


                    OrderProducts orderProducts1 = new OrderProducts();
                    orderProducts1.setAmountOfProduct(s.getAmountSelected());
                    if(s.getVariant()){
                        orderProducts1.setProduct(null);
                        orderProducts1.setProductMultiple(productMultiple);
                        orderProducts1.setCustomProduct(null);

                    }
                    if(!s.getVariant()){
                        orderProducts1.setProduct(product);
                        orderProducts1.setProductMultiple(null);
                        orderProducts1.setCustomProduct(null);
                    }
                    if(s.getCustomProduct()){
                        orderProducts1.setProduct(null);
                        orderProducts1.setProductMultiple(null);
                        orderProducts1.setCustomProduct(customProduct);
                    }

                    orderProducts.add(orderProducts1);
                }
                orders.setProductsData(orderProducts);

            });

            OrderStatus status = orders.getOrderStatus();
            if (status == OrderStatus.Finished
                    || status == OrderStatus.LACK_OF_SUPPLY) {
                deleteProduct.setEnabled(false);
            }


            return  new HorizontalLayout(deleteProduct,moveToProduct);
        }).setAutoWidth(true).setHeader("Actions");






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


    public void updateGrid(Grid<OrderAddProducts> orderItems, List<OrderAddProducts> selectedProducts){

        orderItems.setItems(selectedProducts);
    }



}
