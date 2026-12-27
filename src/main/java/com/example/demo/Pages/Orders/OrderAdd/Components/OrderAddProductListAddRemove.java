package com.example.demo.Pages.Orders.OrderAdd.Components;

import com.example.demo.Common.ColorSelector;
import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.ObjectConverter;
import com.example.demo.Common.Logic.ComponentImagesUploadHandler;
import com.example.demo.Common.Logic.SessionCrafter;
import com.example.demo.DTOS.Client.Cart;
import com.example.demo.DTOS.Common.CommonImagesData;
import com.example.demo.DTOS.Common.ListStepsToPrepare;
import com.example.demo.DTOS.Material.MaterialInfo;
import com.example.demo.Entity.*;
import com.example.demo.Entity.OrderJoin.OrderProducts;
import com.example.demo.DTOS.Orders.OrderAddProducts;
import com.example.demo.Entity.ProductJoin.ProductFinishSteps;
import com.example.demo.Entity.ProductJoin.ProductMaterials;
import com.example.demo.Enums.ImageLogic;
import com.example.demo.Enums.MaterialType;
import com.example.demo.Enums.OrderStatus;
import com.example.demo.Enums.Stock;
import com.example.demo.Pages.ClientPages.Components.ProductUI;
import com.example.demo.Pages.Products.Components.Grids;
import com.example.demo.Pages.Products.Components.MaterialAndDetails;
import com.example.demo.Services.Material.MaterialService;
import com.example.demo.Services.Products.ProductService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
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
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class OrderAddProductListAddRemove {


    CommonComponents commonComponents;
    Common common;
    ProductService productService;
    ColorSelector colorSelector;
    MaterialService materialService;
    ObjectConverter objectConverter;
    SessionCrafter sessionCrafter;
    ProductUI productUI;

    OrderGridProductRemoveAdd orderGridProductRemoveAdd;


    List<OrderAddProducts> selectedProducts = new ArrayList<>();
    Grid<OrderAddProducts> orderItems;

    Span totalValueOfItems = new Span();;
    List<Product> listOfProducts = new ArrayList<>();
    List<CustomProduct> listOfCustomProducts = new ArrayList<>();

    ComponentImagesUploadHandler productEditImage;


    // image memory
    List<CommonImagesData> customProductExamples = new ArrayList<>();

    // steps to complete the product
    Grids grids;
    List<ListStepsToPrepare> listStepsToPrepares = new ArrayList<>();
    Grid<ListStepsToPrepare> listStepsToPrepareGrid = new Grid<>(ListStepsToPrepare.class,false);
    MaterialAndDetails materialAndDetails;

    // materials
    Grid<MaterialInfo> productFeedModelGrid = new Grid<>(MaterialInfo.class,false);
    List<MaterialInfo> materialInfoList = new ArrayList<>();

    Button addNewMaterial = new Button("Add material");
    Span totalMaterialCost = new Span();


    public OrderAddProductListAddRemove(CommonComponents commonComponents, Common common,ProductService productService,MaterialService materialService,ObjectConverter objectConverter, ProductUI productUI) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.productService = productService;
        this.orderGridProductRemoveAdd = new OrderGridProductRemoveAdd(commonComponents,common);
        this.colorSelector = new ColorSelector();
        this.productEditImage = new ComponentImagesUploadHandler(commonComponents,common);
        this.materialService = materialService;
        this.grids = new Grids(commonComponents,common,materialService);
        this.materialAndDetails = new MaterialAndDetails(commonComponents,common,materialService,grids);
        this.objectConverter = objectConverter;
        this.sessionCrafter = new SessionCrafter();
        this.productUI = productUI;



        listOfCustomProducts.clear();
        if(common.isUserLoggedIn()) {
            listOfCustomProducts.addAll(productService.getAllCustomProductsAccordingToTheUser());
        }
        loadNewData();

        totalMaterialCost.addClassName("stat-example");


    }



    // Load data
    public VerticalLayout consumerOrderItems(Orders orders, boolean clientSide){

        // load data its gonna work only on the edit page cuz it checks if its null on new order its always null


        VerticalLayout v = new VerticalLayout();
        if(!clientSide) {
            v.addClassName("animated-card");
        }
        v.setWidthFull();
        v.addClassName("island");


        orderItems = new Grid<>(OrderAddProducts.class,false);

        if(clientSide){
            orderItems.setAllRowsVisible(true);
        }

        if(orders.getProductsData()!=null) {

            //FILL DATA BY HAND PERHAPS ??????????????

            selectedProducts.clear();


            for(var s : orders.getProductsData()){

                if(s.getCustomProduct() != null){

                    String mainImage = "No_picture.png";
                    for(var images : s.getCustomProduct().getImages()){
                        if(images.getImageLogic().equals(ImageLogic.Main)){
                            mainImage = images.getImageUrl();
                        }
                    }


                    OrderAddProducts orderAddProducts = new OrderAddProducts();
                    orderAddProducts.setId(s.getCustomProduct().getId());
                    orderAddProducts.setMainImage(mainImage);
                    orderAddProducts.setUuid(s.getCustomProduct().getUuid());
                    orderAddProducts.setProductName(s.getCustomProduct().getProductName());
                    orderAddProducts.setSku("Custom product");
                    orderAddProducts.setCategory(null);
                    orderAddProducts.setStockQuantity(s.getCustomProduct().getStockQuantity());
                    orderAddProducts.setLowStockThreshold(s.getCustomProduct().getLowStockThreshold());
                    orderAddProducts.setStock(s.getCustomProduct().getStock());
                    orderAddProducts.setPrice(s.getCustomProduct().getPrice());
                    orderAddProducts.setAmountSelected(s.getAmountOfProduct());
                    orderAddProducts.setColor(s.getCustomProduct().getColor());
                    orderAddProducts.setVariant(false);
                    orderAddProducts.setDiscount(0.0);

                    orderAddProducts.setCustomProduct(true);
                    orderAddProducts.setNotes(s.getCustomProduct().getNotes());
                    orderAddProducts.setMaterialType(s.getCustomProduct().getMaterialType());
                    orderAddProducts.setHeight(s.getCustomProduct().getHeight());
                    orderAddProducts.setWidth(s.getCustomProduct().getWidth());
                    orderAddProducts.setDepth(s.getCustomProduct().getDepth());
                    orderAddProducts.setProductDescription(s.getCustomProduct().getProductDescription());
                    orderAddProducts.setImages(s.getCustomProduct().getImages());
                    orderAddProducts.setMaterials(s.getCustomProduct().getMaterials());
                    orderAddProducts.setProductFinishSteps(s.getCustomProduct().getProductFinishSteps());



                    selectedProducts.add(orderAddProducts);
                }

                if(s.getProductMultiple() != null){

                    String mainImage = "No_picture.png";
                    for(var images : s.getProductMultiple().getImages()){
                        if(images.getImageLogic().equals(ImageLogic.Main)){
                            mainImage = images.getImageUrl();
                        }
                    }

                    OrderAddProducts orderAddProducts = new OrderAddProducts();
                    orderAddProducts.setId(s.getProductMultiple().getId());
                    orderAddProducts.setMainImage(mainImage);
                    orderAddProducts.setUuid(s.getProductMultiple().getUuid());
                    orderAddProducts.setProductName(s.getProductMultiple().getProductName());
                    orderAddProducts.setSku(s.getProductMultiple().getSku());
                    orderAddProducts.setCategory(s.getProductMultiple().getCategory());
                    orderAddProducts.setStockQuantity(s.getProductMultiple().getStockQuantity());
                    orderAddProducts.setLowStockThreshold(s.getProductMultiple().getLowStockThreshold());
                    orderAddProducts.setStock(s.getProductMultiple().getStock());
                    orderAddProducts.setPrice(s.getProductMultiple().getPrice());
                    orderAddProducts.setAmountSelected(s.getAmountOfProduct());
                    orderAddProducts.setColor(s.getProductMultiple().getColor());
                    orderAddProducts.setVariant(true);
                    orderAddProducts.setCustomProduct(false);
                    orderAddProducts.setDiscount(s.getProductMultiple().getDiscount());

                    selectedProducts.add(orderAddProducts);
                }
                if(s.getProduct() != null  && s.getProductMultiple() == null) {

                    String mainImage = "No_picture.png";
                    for(var images : s.getProduct().getImages()){
                        if(images.getImageLogic().equals(ImageLogic.Main)){
                            mainImage = images.getImageUrl();
                        }
                    }

                    OrderAddProducts orderAddProducts = new OrderAddProducts();
                    orderAddProducts.setId(s.getProduct().getId());
                    orderAddProducts.setUuid(s.getProduct().getUuid());
                    orderAddProducts.setMainImage(mainImage);
                    orderAddProducts.setProductName(s.getProduct().getProductName());
                    orderAddProducts.setSku(s.getProduct().getSku());
                    orderAddProducts.setCategory(s.getProduct().getCategory());
                    orderAddProducts.setStockQuantity(s.getProduct().getStockQuantity());
                    orderAddProducts.setLowStockThreshold(s.getProduct().getLowStockThreshold());
                    orderAddProducts.setStock(s.getProduct().getStock());
                    orderAddProducts.setPrice(s.getProduct().getPrice());
                    orderAddProducts.setAmountSelected(s.getAmountOfProduct());
                    orderAddProducts.setColor(s.getProduct().getColor());
                    orderAddProducts.setVariant(false);
                    orderAddProducts.setCustomProduct(false);
                    orderAddProducts.setDiscount(s.getProduct().getDiscount());

                    selectedProducts.add(orderAddProducts);

                }





            }



            //selectedProducts = new ArrayList<>(productService.getExisitingData(orders.getId()));
        }

        updateGrid(orderItems, selectedProducts);
        calculateTotal(selectedProducts);


        assembleGrid(orderItems,selectedProducts,orders, clientSide);



        totalValueOfItems = commonComponents.spanCrafterWordNoHide(String.format("%s: %.2f %s","Total", 0.0,"Eur"),"stat-example-bold");
        Button addProduct = commonComponents.buttonThemeAndIconNoNavigate("Add product", ButtonVariant.LUMO_PRIMARY, VaadinIcon.PLUS,"white");
        Button addCustomProduct = commonComponents.buttonThemeAndIconNoNavigate("Add custom product", ButtonVariant.LUMO_ICON, VaadinIcon.PLUS,"RoyalBlue");
        OrderStatus status = orders.getOrderStatus();

        if (status == OrderStatus.Finished
                || status == OrderStatus.LACK_OF_SUPPLY) {
            addProduct.setEnabled(false);
        }

        addProduct.addClickListener(e->{
            showAddOrderDialog(orders,clientSide);
        });

        addCustomProduct.addClickListener(e->{
            showCustomProductOptionsAddNewOrSelectAlreadyExistingOne(orders, clientSide);
        });

        HorizontalLayout h = new HorizontalLayout();
        h.setWidthFull();
        h.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        h.add(
                new HorizontalLayout(
                        addProduct,
                        addCustomProduct
                ),
                totalValueOfItems
        );

        v.add(
                commonComponents.spanCrafterWordNoHide("Order products","activityFeed-name"),
                orderItems,
                h
        );

        return  v;
    }



    public VerticalLayout consumerOrderItemsPlaceOrder(Orders orders){

        // load data its gonna work only on the edit page cuz it checks if its null on new order its always null


        VerticalLayout v = new VerticalLayout();
        v.setWidthFull();
        v.addClassName("island");


        orderItems = new Grid<>(OrderAddProducts.class,false);
        orderItems.setAllRowsVisible(true);


        if(orders.getProductsData()!=null) {

            //FILL DATA BY HAND PERHAPS ??????????????

            selectedProducts.clear();


            for(var s : orders.getProductsData()){

                if(s.getCustomProduct() != null){

                    String mainImage = "No_picture.png";
                    for(var images : s.getCustomProduct().getImages()){
                        if(images.getImageLogic().equals(ImageLogic.Main)){
                            mainImage = images.getImageUrl();
                        }
                    }


                    OrderAddProducts orderAddProducts = new OrderAddProducts();
                    orderAddProducts.setId(s.getCustomProduct().getId());
                    orderAddProducts.setMainImage(mainImage);
                    orderAddProducts.setUuid(s.getCustomProduct().getUuid());
                    orderAddProducts.setProductName(s.getCustomProduct().getProductName());
                    orderAddProducts.setSku("Custom product");
                    orderAddProducts.setCategory(null);
                    orderAddProducts.setStockQuantity(s.getCustomProduct().getStockQuantity());
                    orderAddProducts.setLowStockThreshold(s.getCustomProduct().getLowStockThreshold());
                    orderAddProducts.setStock(s.getCustomProduct().getStock());
                    orderAddProducts.setPrice(s.getCustomProduct().getPrice());
                    orderAddProducts.setAmountSelected(s.getAmountOfProduct());
                    orderAddProducts.setColor(s.getCustomProduct().getColor());
                    orderAddProducts.setVariant(false);
                    orderAddProducts.setDiscount(0.0);

                    orderAddProducts.setCustomProduct(true);
                    orderAddProducts.setNotes(s.getCustomProduct().getNotes());
                    orderAddProducts.setMaterialType(s.getCustomProduct().getMaterialType());
                    orderAddProducts.setHeight(s.getCustomProduct().getHeight());
                    orderAddProducts.setWidth(s.getCustomProduct().getWidth());
                    orderAddProducts.setDepth(s.getCustomProduct().getDepth());
                    orderAddProducts.setProductDescription(s.getCustomProduct().getProductDescription());
                    orderAddProducts.setImages(s.getCustomProduct().getImages());
                    orderAddProducts.setMaterials(s.getCustomProduct().getMaterials());
                    orderAddProducts.setProductFinishSteps(s.getCustomProduct().getProductFinishSteps());



                    selectedProducts.add(orderAddProducts);
                }

                if(s.getProductMultiple() != null){

                    String mainImage = "No_picture.png";
                    for(var images : s.getProductMultiple().getImages()){
                        if(images.getImageLogic().equals(ImageLogic.Main)){
                            mainImage = images.getImageUrl();
                        }
                    }

                    OrderAddProducts orderAddProducts = new OrderAddProducts();
                    orderAddProducts.setId(s.getProductMultiple().getId());
                    orderAddProducts.setMainImage(mainImage);
                    orderAddProducts.setUuid(s.getProductMultiple().getUuid());
                    orderAddProducts.setProductName(s.getProductMultiple().getProductName());
                    orderAddProducts.setSku(s.getProductMultiple().getSku());
                    orderAddProducts.setCategory(s.getProductMultiple().getCategory());
                    orderAddProducts.setStockQuantity(s.getProductMultiple().getStockQuantity());
                    orderAddProducts.setLowStockThreshold(s.getProductMultiple().getLowStockThreshold());
                    orderAddProducts.setStock(s.getProductMultiple().getStock());
                    orderAddProducts.setPrice(s.getProductMultiple().getPrice());
                    orderAddProducts.setAmountSelected(s.getAmountOfProduct());
                    orderAddProducts.setColor(s.getProductMultiple().getColor());
                    orderAddProducts.setVariant(true);
                    orderAddProducts.setCustomProduct(false);
                    orderAddProducts.setDiscount(s.getProductMultiple().getDiscount());

                    selectedProducts.add(orderAddProducts);
                }
                if(s.getProduct() != null  && s.getProductMultiple() == null) {

                    String mainImage = "No_picture.png";
                    System.out.println(s.getProduct().getImages().size());

                    for(var images : s.getProduct().getImages()){
                        if(images.getImageLogic().equals(ImageLogic.Main)){
                            mainImage = images.getImageUrl();
                        }
                    }

                    OrderAddProducts orderAddProducts = new OrderAddProducts();
                    orderAddProducts.setId(s.getProduct().getId());
                    orderAddProducts.setUuid(s.getProduct().getUuid());
                    orderAddProducts.setMainImage(mainImage);
                    orderAddProducts.setProductName(s.getProduct().getProductName());
                    orderAddProducts.setSku(s.getProduct().getSku());
                    orderAddProducts.setCategory(s.getProduct().getCategory());
                    orderAddProducts.setStockQuantity(s.getProduct().getStockQuantity());
                    orderAddProducts.setLowStockThreshold(s.getProduct().getLowStockThreshold());
                    orderAddProducts.setStock(s.getProduct().getStock());
                    orderAddProducts.setPrice(s.getProduct().getPrice());
                    orderAddProducts.setAmountSelected(s.getAmountOfProduct());
                    orderAddProducts.setColor(s.getProduct().getColor());
                    orderAddProducts.setVariant(false);
                    orderAddProducts.setCustomProduct(false);
                    orderAddProducts.setDiscount(s.getProduct().getDiscount());

                    selectedProducts.add(orderAddProducts);

                }





            }



            //selectedProducts = new ArrayList<>(productService.getExisitingData(orders.getId()));
        }

        updateGrid(orderItems, selectedProducts);
        calculateTotal(selectedProducts);


        assembleGridPlaceOrder(orderItems);


        HorizontalLayout h = new HorizontalLayout();
        h.setWidthFull();
        h.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        h.add(
                totalValueOfItems
        );

        v.add(
                commonComponents.spanCrafterWordNoHide("Order products","activityFeed-name"),
                orderItems,
                h
        );

        return  v;
    }




    public void showCustomProductOptionsAddNewOrSelectAlreadyExistingOne(Orders orders, boolean clientSide){

        Dialog dialog = new Dialog("Custom product action");
        commonComponents.dialogCloseButton(dialog);
        dialog.setWidth("400px");

        // all option holder
        HorizontalLayout h = new HorizontalLayout();
        h.getStyle().setPaddingTop("10px");
        h.setWidthFull();

        // Select existing one
        VerticalLayout v1 = new VerticalLayout(
                commonComponents.iconCrafter(VaadinIcon.PACKAGE,"35px","RoyalBlue"),
                commonComponents.spanCrafter("Select existing", "stat-example-bold")
        );
        v1.setAlignItems(FlexComponent.Alignment.CENTER);
        v1.addClassName("island-hover");
        v1.addClickListener(e->{
            showCustomProductDialogToAdd(orders,clientSide);
            dialog.close();

        });


        // Create one
        VerticalLayout v2 = new VerticalLayout(
                commonComponents.iconCrafter(VaadinIcon.EXPAND_SQUARE,"35px","RoyalBlue"),
                commonComponents.spanCrafter("Create product", "stat-example-bold")
        );
        v2.setAlignItems(FlexComponent.Alignment.CENTER);
        v2.addClassName("island-hover");
        v2.addClickListener(e->{
            showCustomProductDialog(orders,clientSide);
            dialog.close();

        });

        h.add(
                v1,
                v2
        );


        dialog.add(
                h
        );


        if(clientSide){
            showCustomProductDialog(orders,clientSide);
            dialog.close();
        }
        else {
            dialog.open();
        }
        }

    public void showCustomProductDialog(Orders orders, boolean clientSide){


        Dialog dialog = new Dialog("Custom product");
        dialog.setWidth("1200px");

        commonComponents.dialogCloseButton(dialog);

        VerticalLayout main = new VerticalLayout();
        main.setPadding(false);

        TextField productName = new TextField("Product name");
        productName.setWidthFull();

        TextArea productDescription = new TextArea("Product description");
        productDescription.setWidthFull();
        productDescription.setHeight("100px");


        NumberField widthOfTheProduct = new NumberField("Width");
        NumberField heightOfTheProduct = new NumberField("Height");
        NumberField depthOfTheProduct = new NumberField("depth");



        ComboBox<MaterialType> materialTypeComboBox = new ComboBox<>("Finish type");
        materialTypeComboBox.setItems(MaterialType.values());
        materialTypeComboBox.setItemLabelGenerator(MaterialType::getDisplayName);

        TextField color = new TextField("Color");

        IntegerField quantity = new IntegerField("Quantity");
        quantity.setMin(0);
        quantity.setStep(1);
        quantity.setMax(99);
        quantity.setStepButtonsVisible(true);

        NumberField price = new NumberField("Unit price");
        price.setSuffixComponent(new Span("Eur"));
        price.setMin(0);
        price.setStep(0.01);
        price.setStepButtonsVisible(true);




        FormLayout formLayout = new FormLayout();

        formLayout.setWidthFull();
        formLayout.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2),
                new FormLayout.ResponsiveStep("850px", 3)
        );

// Full width
        formLayout.add(productName);
        formLayout.setColspan(productName, 3);

        formLayout.add(productDescription);
        formLayout.setColspan(productDescription, 3);

// Three columns
        formLayout.add(
                widthOfTheProduct,
                heightOfTheProduct,
                depthOfTheProduct
        );

// Two columns
        FormLayout finishLayout = new FormLayout();
        finishLayout.setWidthFull();
        finishLayout.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 2)
        );

        Component colorField = colorSelector.colorSelector(color);

        finishLayout.add(materialTypeComboBox, colorField);

        formLayout.add(finishLayout);
        formLayout.setColspan(finishLayout, 3);

// Two columns
        FormLayout priceLayout = new FormLayout();
        priceLayout.setWidthFull();
        priceLayout.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 2)
        );

        priceLayout.add(quantity, price);

        formLayout.add(priceLayout);
        formLayout.setColspan(priceLayout, 3);


        Button createCustomProduct = new Button("Create Custom product", VaadinIcon.PLUS.create());
        createCustomProduct.addThemeVariants(ButtonVariant.PRIMARY);

        dialog.getFooter().add(createCustomProduct);

        // new image setter
        productEditImage.setListConsumer(e->{
            customProductExamples.clear();
            customProductExamples = e;
        });

        createCustomProduct.addClickListener(e->{



            OrderAddProducts orderAddProducts = new OrderAddProducts();
            orderAddProducts.setId(null);
            orderAddProducts.setProductName(productName.getValue());
            orderAddProducts.setSku("Custom product");
            orderAddProducts.setCategory(null);
            orderAddProducts.setStockQuantity(0L);
            orderAddProducts.setAmountSelected(Long.valueOf(quantity.getValue()));
            orderAddProducts.setStock(Stock.No_Stock);
            orderAddProducts.setPrice(price.getValue());
            orderAddProducts.setColor(color.getValue());
            orderAddProducts.setVariant(false);
            orderAddProducts.setUuid(UUID.randomUUID().toString());
            orderAddProducts.setCustomProduct(true);
            orderAddProducts.setWidth(widthOfTheProduct.getValue());
            orderAddProducts.setHeight(heightOfTheProduct.getValue());
            orderAddProducts.setDepth(depthOfTheProduct.getValue());
            orderAddProducts.setProductDescription(productDescription.getValue());
            orderAddProducts.setDiscount(0.0);


            List<ProductMaterials> productMaterialsList = new ArrayList<>();

            for(var s : materialInfoList){
                ProductMaterials productMaterials = new ProductMaterials();

                Materials materials = new Materials();
                materials.setId(s.getId());
                materials.setInStock(s.getInStock());
                productMaterials.setMaterials(materials);



                productMaterials.setAmountUsed(s.getAmountTaken());
                productMaterials.setNameForRefrence(s.getMaterialName());
                productMaterials.setUnitPrice(s.getUnitPrice());
                productMaterialsList.add(productMaterials);
            }
            orderAddProducts.setMaterials(productMaterialsList);


            List<ProductFinishSteps> productFinishStepsList = new ArrayList<>();

            for(var s : listStepsToPrepares){
                ProductFinishSteps productFinishSteps = new ProductFinishSteps();
                productFinishSteps.setId(s.getId());
                productFinishSteps.setStepId(s.getStep());
                productFinishSteps.setStepName(s.getStepName().getValue());
                productFinishSteps.setStepDescription(s.getStepDescription().getValue());
                productFinishStepsList.add(productFinishSteps);
            }
            orderAddProducts.setProductFinishSteps(productFinishStepsList);

            List<ProductImageData> imageDataList = new ArrayList<>();

            for(var s : customProductExamples){
                ProductImageData productImageData = new ProductImageData();
                productImageData.setUuId(s.getUuId());
                productImageData.setImageName(s.getImageName());
                productImageData.setImageType(s.getImageType());
                productImageData.setImageLogic(s.getImageLogic());
                productImageData.setImageData(s.getImageData());
                imageDataList.add(productImageData);
            }

            orderAddProducts.setImages(imageDataList);

            orderAddProducts.setMainImage(common.extractMainImage(imageDataList,null));



            selectedProducts.add(orderAddProducts);
            updateGrid(orderItems, selectedProducts);
            calculateTotal(selectedProducts);




            // Custom product



            if (orders.getProductsData() != null) {
                orders.getProductsData().clear();
            }
            List<OrderProducts> orderProducts = new ArrayList<>();
            List<Cart> cart = new ArrayList<>();
            for (var s : selectedProducts) {

                Cart cartItem = new Cart();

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

                List<ProductImageData> productImageData = new ArrayList<>();
                ProductImageData image = new ProductImageData();
                image.setImageLogic(ImageLogic.Main);
                image.setImageUrl(s.getMainImage());
                productImageData.add(image);

                if(s.getVariant()){



                    productMultiple.setImages(productImageData);
                    productMultiple.setUuid(s.getUuid());
                    productMultiple.setProductName(s.getProductName());
                    productMultiple.setSku(s.getSku());
                    productMultiple.setCategory(s.getCategory());
                    productMultiple.setStockQuantity(s.getStockQuantity());
                    productMultiple.setLowStockThreshold(s.getLowStockThreshold());
                    productMultiple.setStock(s.getStock());
                    productMultiple.setPrice(s.getPrice());
                    productMultiple.setColor(s.getColor());
                    productMultiple.setDiscount(s.getDiscount());

                    orderProducts1.setProduct(null);
                    orderProducts1.setProductMultiple(productMultiple);
                    orderProducts1.setCustomProduct(null);




                    cartItem.setProductName(s.getProductName());
                    cartItem.setImageUrl(s.getMainImage());
                    cartItem.setColor(s.getColor());
                    cartItem.setCategory(s.getCategory());
                    cartItem.setPrice(s.getPrice());
                    cartItem.setDiscount((long) s.getDiscount());
                    cartItem.setAmountSelected(s.getAmountSelected());
                    cartItem.setSku(s.getSku());
                    cartItem.setUuid(s.getUuid());
                    cartItem.setMultiVariantId(s.getId());

                }
                if(!s.getVariant()){


                    product.setImages(productImageData);
                    product.setUuid(s.getUuid());
                    product.setProductName(s.getProductName());
                    product.setSku(s.getSku());
                    product.setCategory(s.getCategory());
                    product.setStockQuantity(s.getStockQuantity());
                    product.setLowStockThreshold(s.getLowStockThreshold());
                    product.setStock(s.getStock());
                    product.setPrice(s.getPrice());
                    product.setColor(s.getColor());
                    product.setDiscount(s.getDiscount());

                    orderProducts1.setProduct(product);
                    orderProducts1.setProductMultiple(null);
                    orderProducts1.setCustomProduct(null);

                    cartItem.setProductName(s.getProductName());
                    cartItem.setImageUrl(s.getMainImage());
                    cartItem.setColor(s.getColor());
                    cartItem.setCategory(s.getCategory());
                    cartItem.setPrice(s.getPrice());
                    cartItem.setDiscount((long) s.getDiscount());
                    cartItem.setAmountSelected(s.getAmountSelected());
                    cartItem.setSku(s.getSku());
                    cartItem.setUuid(s.getUuid());
                    cartItem.setProductId(s.getId());
                }
                if(s.getCustomProduct()){
                    orderProducts1.setProduct(null);
                    orderProducts1.setProductMultiple(null);
                    orderProducts1.setCustomProduct(customProduct);
                }

                cart.add(cartItem);
                orderProducts.add(orderProducts1);
            }
            updateCart(cart,clientSide);
            orders.setProductsData(orderProducts);





        });


        Button addNewStep  = commonComponents.buttonThemeAndIcon("Add Step",null, ButtonVariant.PRIMARY, VaadinIcon.PLUS,"White");

        addNewStep.addClickListener(e->{

            listStepsToPrepares.add(new ListStepsToPrepare(
                    null,
                    Long.valueOf(listStepsToPrepares.size()+1),
                    materialAndDetails.specName(""),
                    materialAndDetails.specDescription("")));
            grids.updateStepGrid(listStepsToPrepares,listStepsToPrepareGrid);

        });





        VerticalLayout stepsNeeded = new VerticalLayout();
        stepsNeeded.setPadding(false);
        stepsNeeded.addClassName("island");
        stepsNeeded.add(
                commonComponents.spanCrafter("Steps to finish","activityFeed-name"),
                grids.preparationSteps(listStepsToPrepares,listStepsToPrepareGrid),
                addNewStep
        );


        VerticalLayout materials = new VerticalLayout();
        materials.setPadding(false);
        materials.addClassName("island");

        HorizontalLayout h = new HorizontalLayout();
        h.setAlignItems(FlexComponent.Alignment.CENTER);
        h.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        h.setWidthFull();
        h.add(
                addNewMaterial,
                totalMaterialCost
        );

        materials.add(
                commonComponents.spanCrafter("Required Materials","activityFeed-name"),
                grids.materialGridCrafter(productFeedModelGrid,materialInfoList),
                h
        );


        main.add(
                formLayout,
                productEditImage.images(customProductExamples),
                productEditImage.uploadStuff()
        );
        if(!clientSide){
            main.add(
                    stepsNeeded,
                    grids.materialGridCrafter(productFeedModelGrid,materialInfoList)
            );
        }


//        productName,
//                productDescription,
//                widthOfTheProduct,
//                heightOfTheProduct,
//                depthOfTheProduct,
//                materialTypeComboBox,
//                colorSelector.colorSelector(color),
//                quantity,
//                price,
//                productEditImage.images(customProductExamples),
//                productEditImage.uploadStuff(),
//                grids.preparationSteps(listStepsToPrepares,listStepsToPrepareGrid),
//                addNewStep,
//                grids.materialGridCrafter(productFeedModelGrid,materialInfoList,addNewMaterial),
//                totalMaterialCost,
//                addNewMaterial,
//                createCustomProduct

        dialog.add(
                main
        );



        dialog.open();
    }







    public void addNewCustomProduct(){


        Dialog dialog = new Dialog("Custom product");
        dialog.setWidth("1000px");
        dialog.setHeight("600px");

        VerticalLayout main = new VerticalLayout();
        main.setPadding(false);

        TextField productName = new TextField("Product name");
        productName.setWidthFull();

        TextArea productDescription = new TextArea("Product description");
        productDescription.setWidthFull();
        productDescription.setHeight("100px");


        NumberField widthOfTheProduct = new NumberField("Width");
        NumberField heightOfTheProduct = new NumberField("Height");
        NumberField depthOfTheProduct = new NumberField("depth");



        ComboBox<MaterialType> materialTypeComboBox = new ComboBox<>("Finish type");
        materialTypeComboBox.setItems(MaterialType.values());
        materialTypeComboBox.setItemLabelGenerator(MaterialType::getDisplayName);

        TextField color = new TextField("Color");

        IntegerField quantity = new IntegerField("Quantity");

        NumberField price = new NumberField("Unit price");




        Button createCustomProduct = new Button("Create Custom product");

        // new image setter
        productEditImage.setListConsumer(e->{
            customProductExamples.clear();
            customProductExamples = e;
        });



        Button addNewStep  = commonComponents.buttonThemeAndIcon("Add Step",null, ButtonVariant.PRIMARY, VaadinIcon.PLUS,"White");

        addNewStep.addClickListener(e->{

            listStepsToPrepares.add(new ListStepsToPrepare(
                    null,
                    Long.valueOf(listStepsToPrepares.size()+1),
                    materialAndDetails.specName(""),
                    materialAndDetails.specDescription("")));
            grids.updateStepGrid(listStepsToPrepares,listStepsToPrepareGrid);

        });





        createCustomProduct.addClickListener(e->{




            List<ProductMaterials> productMaterialsList = new ArrayList<>();

            for(var s : materialInfoList){
                ProductMaterials productMaterials = new ProductMaterials();

                Materials materials = new Materials();
                materials.setId(s.getId());
                materials.setInStock(s.getInStock());
                productMaterials.setMaterials(materials);



                productMaterials.setAmountUsed(s.getAmountTaken());
                productMaterials.setNameForRefrence(s.getMaterialName());
                productMaterials.setUnitPrice(s.getUnitPrice());
                productMaterialsList.add(productMaterials);
            }


            List<ProductFinishSteps> productFinishStepsList = new ArrayList<>();

            for(var s : listStepsToPrepares){
                ProductFinishSteps productFinishSteps = new ProductFinishSteps();
                productFinishSteps.setId(s.getId());
                productFinishSteps.setStepId(s.getStep());
                productFinishSteps.setStepName(s.getStepName().getValue());
                productFinishSteps.setStepDescription(s.getStepDescription().getValue());
                productFinishStepsList.add(productFinishSteps);
            }

            List<ProductImageData> imageDataList = new ArrayList<>();

            for(var s : customProductExamples){
                ProductImageData productImageData = new ProductImageData();
                productImageData.setUuId(s.getUuId());
                productImageData.setImageName(s.getImageName());
                productImageData.setImageType(s.getImageType());
                productImageData.setImageLogic(s.getImageLogic());
                productImageData.setImageData(s.getImageData());
                imageDataList.add(productImageData);
            }



//            selectedProducts.add(orderAddProducts);
//            updateGrid(orderItems, selectedProducts);
//            calculateTotal(selectedProducts);





                CustomProduct customProduct = new CustomProduct();
                customProduct.setId(null);
                customProduct.setColor(color.getValue());
                customProduct.setMaterialType(materialTypeComboBox.getValue());
                customProduct.setProductName(productName.getValue());
                customProduct.setProductDescription(productDescription.getValue());
                customProduct.setNotes("NOTE");
                customProduct.setWidth(widthOfTheProduct.getValue());
                customProduct.setHeight(heightOfTheProduct.getValue());
                customProduct.setDepth(depthOfTheProduct.getValue());
                customProduct.setPrice(price.getValue());
                customProduct.setImages(imageDataList);
                customProduct.setMaterials(productMaterialsList);
                customProduct.setProductFinishSteps(productFinishStepsList);


               productService.addNewCustomProduct(customProduct);








        });






        main.add(
                productName,
                productDescription,
                widthOfTheProduct,
                heightOfTheProduct,
                depthOfTheProduct,
                materialTypeComboBox,
                colorSelector.colorSelector(color),
                quantity,
                price,
                productEditImage.images(customProductExamples),
                productEditImage.uploadStuff(),
                grids.preparationSteps(listStepsToPrepares,listStepsToPrepareGrid),
                addNewStep,
                grids.materialGridCrafter(productFeedModelGrid,materialInfoList),
                totalMaterialCost,
                addNewMaterial,
                createCustomProduct
        );

        dialog.add(
                main
        );



        dialog.open();
    }












    public void loadNewData(){
        grids.setConsumer(e->{
            MaterialInfo materials = materialService.getMaterialInfoAccordingToId(e,null);

            materials.setAmountTaken(1L);

            materialInfoList.add(
                    materials
            );

            productFeedModelGrid.setItems(materialInfoList);

            grids.calculateTotal();

        });
    }

    public void updateCustomProductDialog(OrderAddProducts orderAddProducts, Orders order, boolean clientSide){


        customProductExamples = objectConverter.convert(
                orderAddProducts.getImages(),
                CommonImagesData.class
        );




        Dialog dialog = new Dialog("Custom product");
        dialog.setWidth("1200px");

        commonComponents.dialogCloseButton(dialog);

        VerticalLayout main = new VerticalLayout();
        main.setPadding(false);

        TextField productName = new TextField("Product name");
        productName.setWidthFull();

        TextArea productDescription = new TextArea("Product description");
        productDescription.setWidthFull();
        productDescription.setHeight("100px");


        NumberField widthOfTheProduct = new NumberField("Width");
        NumberField heightOfTheProduct = new NumberField("Height");
        NumberField depthOfTheProduct = new NumberField("depth");



        ComboBox<MaterialType> materialTypeComboBox = new ComboBox<>("Finish type");
        materialTypeComboBox.setItems(MaterialType.values());
        materialTypeComboBox.setItemLabelGenerator(MaterialType::getDisplayName);

        TextField color = new TextField("Color");

        IntegerField quantity = new IntegerField("Quantity");
        quantity.setMin(0);
        quantity.setStep(1);
        quantity.setMax(99);
        quantity.setStepButtonsVisible(true);

        NumberField price = new NumberField("Unit price");
        price.setSuffixComponent(new Span("Eur"));
        price.setMin(0);
        price.setStep(0.01);
        price.setStepButtonsVisible(true);




        FormLayout formLayout = new FormLayout();

        formLayout.setWidthFull();
        formLayout.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2),
                new FormLayout.ResponsiveStep("850px", 3)
        );

// Full width
        formLayout.add(productName);
        formLayout.setColspan(productName, 3);

        formLayout.add(productDescription);
        formLayout.setColspan(productDescription, 3);

// Three columns
        formLayout.add(
                widthOfTheProduct,
                heightOfTheProduct,
                depthOfTheProduct
        );

// Two columns
        FormLayout finishLayout = new FormLayout();
        finishLayout.setWidthFull();
        finishLayout.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 2)
        );

        Component colorField = colorSelector.colorSelector(color);

        finishLayout.add(materialTypeComboBox, colorField);

        formLayout.add(finishLayout);
        formLayout.setColspan(finishLayout, 3);

// Two columns
        FormLayout priceLayout = new FormLayout();
        priceLayout.setWidthFull();
        priceLayout.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 2)
        );

        priceLayout.add(quantity, price);

        formLayout.add(priceLayout);
        formLayout.setColspan(priceLayout, 3);


        Button createCustomProduct = new Button("Create Custom product", VaadinIcon.PLUS.create());
        createCustomProduct.addThemeVariants(ButtonVariant.PRIMARY);

        dialog.getFooter().add(createCustomProduct);

        // new image setter
        productEditImage.setListConsumer(e->{
            customProductExamples.clear();
            customProductExamples = e;
        });













        productName.setValue(orderAddProducts.getProductName());
        productDescription.setValue(orderAddProducts.getProductDescription());
        widthOfTheProduct.setValue(orderAddProducts.getWidth());
        heightOfTheProduct.setValue(orderAddProducts.getHeight());
        depthOfTheProduct.setValue(orderAddProducts.getDepth());
        materialTypeComboBox.setValue(orderAddProducts.getMaterialType());
        color.setValue(orderAddProducts.getColor());
        quantity.setValue(Math.toIntExact(orderAddProducts.getAmountSelected()));
        price.setValue(orderAddProducts.getPrice());



        listStepsToPrepares.clear();
        if(orderAddProducts.getProductFinishSteps() != null &&  !orderAddProducts.getProductFinishSteps().isEmpty()) {
            for(var s : orderAddProducts.getProductFinishSteps()) {

                listStepsToPrepares.add(new ListStepsToPrepare(
                        s.getId(),
                        s.getStepId(),
                        materialAndDetails.specName(s.getStepName()),
                        materialAndDetails.specDescription(s.getStepDescription())));

            }
            grids.updateStepGrid(listStepsToPrepares,listStepsToPrepareGrid);
        }


        materialInfoList.clear();
        for (var mat : orderAddProducts.getMaterials()) {
            materialInfoList.add(new MaterialInfo(

                    mat.getMaterials().getId(),
                    common.extractMainImage(null,mat.getMaterials().getImages()),
                    mat.getNameForRefrence(),
                    mat.getUnitPrice(),
                    mat.getMaterials().getInStock(),
                    mat.getAmountUsed()

            ));
        }

        grids.upgradeMaterialGrid(productFeedModelGrid,materialInfoList);
        grids.calculateTotal();

        productEditImage.setListConsumer(e -> {
            customProductExamples = new ArrayList<>(e);
        });


        createCustomProduct.addClickListener(e->{

            orderAddProducts.setId(orderAddProducts.getId());
            orderAddProducts.setProductName(productName.getValue());
            orderAddProducts.setSku("Custom product");
            orderAddProducts.setDiscount(0.0);
            orderAddProducts.setCategory(null);
            orderAddProducts.setPrice(price.getValue());
            orderAddProducts.setColor(color.getValue());
            orderAddProducts.setVariant(false);
            orderAddProducts.setAmountSelected(Long.valueOf(quantity.getValue()));
            orderAddProducts.setStock(orderAddProducts.getStock());
            orderAddProducts.setStockQuantity(orderAddProducts.getStockQuantity());
            orderAddProducts.setLowStockThreshold(orderAddProducts.getLowStockThreshold());


            orderAddProducts.setCustomProduct(true);
            orderAddProducts.setWidth(widthOfTheProduct.getValue());
            orderAddProducts.setHeight(heightOfTheProduct.getValue());
            orderAddProducts.setDepth(depthOfTheProduct.getValue());
            orderAddProducts.setProductDescription(productDescription.getValue());
            orderAddProducts.setMaterialType(materialTypeComboBox.getValue());

            List<ProductMaterials> productMaterialsList = new ArrayList<>();

            for(var s : materialInfoList){
                ProductMaterials productMaterials = new ProductMaterials();

                Materials materials = new Materials();
                materials.setId(s.getId());
                materials.setInStock(s.getInStock());
                productMaterials.setMaterials(materials);



                productMaterials.setAmountUsed(s.getAmountTaken());
                productMaterials.setNameForRefrence(s.getMaterialName());
                productMaterials.setUnitPrice(s.getUnitPrice());
                productMaterialsList.add(productMaterials);
            }
            orderAddProducts.setMaterials(productMaterialsList);


            List<ProductFinishSteps> productFinishStepsList = new ArrayList<>();

            for(var s : listStepsToPrepares){
                ProductFinishSteps productFinishSteps = new ProductFinishSteps();
                productFinishSteps.setId(s.getId());
                productFinishSteps.setStepId(s.getStep());
                productFinishSteps.setStepName(s.getStepName().getValue());
                productFinishSteps.setStepDescription(s.getStepDescription().getValue());
                productFinishStepsList.add(productFinishSteps);
            }
            orderAddProducts.setProductFinishSteps(productFinishStepsList);

            List<ProductImageData> imageDataList = new ArrayList<>();

            for(var s : customProductExamples){
                ProductImageData productImageData = new ProductImageData();
                productImageData.setUuId(s.getUuId());
                productImageData.setImageName(s.getImageName());
                productImageData.setImageType(s.getImageType());
                productImageData.setImageLogic(s.getImageLogic());
                productImageData.setImageData(s.getImageData());
                productImageData.setImageUrl(s.getImageUrl());
                imageDataList.add(productImageData);
            }

            orderAddProducts.setMainImage(common.extractMainImage(imageDataList,null));

            orderAddProducts.setImages(imageDataList);


            updateGrid(orderItems, selectedProducts);
            calculateTotal(selectedProducts);




            // UPDATE THE CUSTOM PRODUCT
            OrderProducts existingOrderProduct = order.getProductsData()
                    .stream()
                    .filter(p -> p.getCustomProduct() != null &&
                            Objects.equals(
                                    p.getCustomProduct().getUuid(),
                                    orderAddProducts.getUuid()
                            ))
                    .findFirst()
                    .orElse(null);

            if (existingOrderProduct == null) {
                existingOrderProduct = new OrderProducts();
                existingOrderProduct.setOrder(order);
                order.getProductsData().add(existingOrderProduct);
            }

            CustomProduct customProduct = existingOrderProduct.getCustomProduct();

            if (customProduct == null) {
                customProduct = new CustomProduct();
            }

            customProduct.setId(orderAddProducts.getId());
            customProduct.setUuid(orderAddProducts.getUuid());
            customProduct.setProductName(orderAddProducts.getProductName());
            customProduct.setPrice(orderAddProducts.getPrice());
            customProduct.setColor(orderAddProducts.getColor());
            customProduct.setWidth(orderAddProducts.getWidth());
            customProduct.setHeight(orderAddProducts.getHeight());
            customProduct.setDepth(orderAddProducts.getDepth());
            customProduct.setProductDescription(orderAddProducts.getProductDescription());
            customProduct.setMaterialType(orderAddProducts.getMaterialType());

            customProduct.setImages(orderAddProducts.getImages());
            customProduct.setMaterials(orderAddProducts.getMaterials());
            customProduct.setProductFinishSteps(orderAddProducts.getProductFinishSteps());

            existingOrderProduct.setCustomProduct(customProduct);
            existingOrderProduct.setAmountOfProduct(orderAddProducts.getAmountSelected());



        });
        Button addNewStep  = commonComponents.buttonThemeAndIcon("Add Step",null, ButtonVariant.PRIMARY, VaadinIcon.PLUS,"White");

        addNewStep.addClickListener(e->{

            listStepsToPrepares.add(new ListStepsToPrepare(
                    null,
                    Long.valueOf(listStepsToPrepares.size()+1),
                    materialAndDetails.specName(""),
                    materialAndDetails.specDescription("")));
            grids.updateStepGrid(listStepsToPrepares,listStepsToPrepareGrid);

        });





        VerticalLayout stepsNeeded = new VerticalLayout();
        stepsNeeded.setPadding(false);
        stepsNeeded.addClassName("island");
        stepsNeeded.add(
                commonComponents.spanCrafter("Steps to finish","activityFeed-name"),
                grids.preparationSteps(listStepsToPrepares,listStepsToPrepareGrid),
                addNewStep
        );


        VerticalLayout materials = new VerticalLayout();
        materials.setPadding(false);
        materials.addClassName("island");

        HorizontalLayout h = new HorizontalLayout();
        h.setAlignItems(FlexComponent.Alignment.CENTER);
        h.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        h.setWidthFull();
        h.add(
                addNewMaterial,
                totalMaterialCost
        );

        materials.add(
                commonComponents.spanCrafter("Required Materials","activityFeed-name"),
                grids.materialGridCrafter(productFeedModelGrid,materialInfoList),
                h
        );


        main.add(
                formLayout,
                productEditImage.images(customProductExamples),
                productEditImage.uploadStuff()
        );
        if(!clientSide){
            main.add(
                    stepsNeeded,
                    grids.materialGridCrafter(productFeedModelGrid,materialInfoList)
            );
        }



        dialog.add(
                main
        );



        dialog.open();
    }


    public void showCustomProductDialogToAdd(Orders orders, boolean clientSide){
        Dialog dialog = new Dialog("Products");
        dialog.setWidth("1000px");
        dialog.setHeight("600px");

        commonComponents.dialogCloseButton(dialog);

        Grid<CustomProduct> productList = new Grid<>(CustomProduct.class,false);
        productList.setItems(listOfCustomProducts);
        productList.setSizeFull();

        productList.addComponentColumn(e->{

            String mainImage = "No_picture.png";
            for(var s : e.getImages()){
                if(s.getImageLogic().equals(ImageLogic.Main)){
                    mainImage = s.getImageUrl();
                }
            }


            Image image = commonComponents.imageCrafter(mainImage ,"80px","80px","15px");

            Span productName = commonComponents.spanCrafterWordNoHide(e.getProductName() == null ? "None" : e.getProductName(),"stat-example");


            Span productSku = commonComponents.spanCrafterWordNoHide("Custom product","stat-title");

            VerticalLayout nameHolder = new VerticalLayout();
            nameHolder.add(
                    productName,
                    productSku
            );

            HorizontalLayout productHolder = new HorizontalLayout();
            productHolder.setAlignItems(FlexComponent.Alignment.CENTER);
            productHolder.add(
                    image,
                    nameHolder
            );



            return  productHolder;
        }).setAutoWidth(true).setHeader("Product");


        productList.addComponentColumn(e->{



            Span productCategory = commonComponents.spanCrafterWordNoHide("Custom product","stat-title");

            return  productCategory;
        }).setAutoWidth(true).setHeader("Category");

        productList.addComponentColumn(e->{

            Span stockQuantity = commonComponents.spanCrafterWordNoHide(e.getStockQuantity() == null ? "None" : String.format("%s %d","In stock:",e.getStockQuantity()),"stat-title");
            Span lowStockThreshold = commonComponents.spanCrafterWordNoHide(e.getLowStockThreshold() == null ? "None" : String.format("%s %d","Threshold:",e.getLowStockThreshold()),"stat-title");

            VerticalLayout stockLevel = new VerticalLayout();
            stockLevel.add(
                    stockQuantity,
                    lowStockThreshold
            );

            return  stockLevel;
        }).setAutoWidth(true).setHeader("Stock levels");

        productList.addComponentColumn(e->{

            Span productPrice = commonComponents.spanCrafterWordNoHide(String.format("%.2f %s",e.getPrice(),"Eur"),"stat-example");

            return  productPrice;
        }).setAutoWidth(true).setHeader("Price");


        productList.addComponentColumn(e->{


            String mainImage = "No_picture.png";
            for(var s : e.getImages()){
                if(s.getImageLogic().equals(ImageLogic.Main)){
                    mainImage = s.getImageUrl();
                }
            }

                Button button = new Button("Select");
                OrderAddProducts orderAddProducts = new OrderAddProducts();
                orderAddProducts.setId(e.getId());
                orderAddProducts.setUuid(e.getUuid());
                orderAddProducts.setMainImage(mainImage);
                orderAddProducts.setProductName(e.getProductName());
                orderAddProducts.setSku("Custom");
                orderAddProducts.setCategory(null);
                orderAddProducts.setStockQuantity(e.getStockQuantity());
                orderAddProducts.setStock(e.getStock());
                orderAddProducts.setPrice(e.getPrice());
                orderAddProducts.setCustomProduct(true);
                orderAddProducts.setVariant(false);

                orderAddProducts.setProductName(e.getProductName());
                orderAddProducts.setProductDescription(e.getProductDescription());
                orderAddProducts.setStock(Stock.No_Stock);
                orderAddProducts.setColor(e.getColor());
                orderAddProducts.setWidth(e.getWidth());
                orderAddProducts.setHeight(e.getHeight());
                orderAddProducts.setDepth(e.getDepth());
                orderAddProducts.setImages(e.getImages());
                orderAddProducts.setProductFinishSteps(e.getProductFinishSteps());
                orderAddProducts.setMaterials(e.getMaterials());
                orderAddProducts.setDiscount(0.0);






                button.setVisible(orderAddProducts != null);
                button.addClickListener(ee -> {


                    if (selectedProducts.stream().anyMatch(item -> item.getUuid().equals(orderAddProducts.getUuid()))) {
                        commonComponents.showNotification("Product already exists in the list +1 added", 3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.LUMO_WARNING);
                        for (var s : selectedProducts) {
                            if (s.getUuid().equals(orderAddProducts.getUuid())) {
                                Long value = s.getAmountSelected() == null ? 1 : s.getAmountSelected();
                                value++;
                                s.setAmountSelected(value);
                                break;
                            }
                        }
                        updateGrid(orderItems, selectedProducts);
                        calculateTotal(selectedProducts);
                    } else {
                        orderAddProducts.setAmountSelected(1L);
                        selectedProducts.add(orderAddProducts);
                    }
                    dialog.close();
                    updateGrid(orderItems, selectedProducts);
                    calculateTotal(selectedProducts);





                    if (orders.getProductsData() != null) {
                        orders.getProductsData().clear();
                    }

                    List<OrderProducts> orderProducts = new ArrayList<>();
                    List<Cart> cart = new ArrayList<>();
                    for (var s : selectedProducts) {

                        Cart cartItem = new Cart();

                        Product product = new Product();
                        ProductMultiple productMultiple = new ProductMultiple();
                        productMultiple.setId(s.getId());
                        product.setId(s.getId());
                        product.setUuid(s.getUuid());
                        CustomProduct customProduct = new CustomProduct();
                        customProduct.setUuid(s.getUuid());
                        customProduct.setId(s.getId());



                        OrderProducts orderProducts1 = new OrderProducts();
                        orderProducts1.setAmountOfProduct(s.getAmountSelected());


                        List<ProductImageData> productImageData = new ArrayList<>();
                        ProductImageData image = new ProductImageData();
                        image.setImageLogic(ImageLogic.Main);
                        image.setImageUrl(s.getMainImage());

                        if(s.getVariant()){


                            productMultiple.setImages(productImageData);
                            productMultiple.setUuid(s.getUuid());
                            productMultiple.setProductName(s.getProductName());
                            productMultiple.setSku(s.getSku());
                            productMultiple.setCategory(s.getCategory());
                            productMultiple.setStockQuantity(s.getStockQuantity());
                            productMultiple.setLowStockThreshold(s.getLowStockThreshold());
                            productMultiple.setStock(s.getStock());
                            productMultiple.setPrice(s.getPrice());
                            productMultiple.setColor(s.getColor());
                            productMultiple.setDiscount(s.getDiscount());

                            orderProducts1.setProduct(null);
                            orderProducts1.setProductMultiple(productMultiple);
                            orderProducts1.setCustomProduct(null);


                            cartItem.setProductName(s.getProductName());
                            cartItem.setImageUrl(s.getMainImage());
                            cartItem.setColor(s.getColor());
                            cartItem.setCategory(s.getCategory());
                            cartItem.setPrice(s.getPrice());
                            cartItem.setDiscount((long) s.getDiscount());
                            cartItem.setAmountSelected(s.getAmountSelected());
                            cartItem.setSku(s.getSku());
                            cartItem.setUuid(s.getUuid());
                            cartItem.setMultiVariantId(s.getId());

                        }
                        else{

                            product.setImages(productImageData);
                            product.setUuid(s.getUuid());
                            product.setProductName(s.getProductName());
                            product.setSku(s.getSku());
                            product.setCategory(s.getCategory());
                            product.setStockQuantity(s.getStockQuantity());
                            product.setLowStockThreshold(s.getLowStockThreshold());
                            product.setStock(s.getStock());
                            product.setPrice(s.getPrice());
                            product.setColor(s.getColor());
                            product.setDiscount(s.getDiscount());

                            orderProducts1.setProduct(product);
                            orderProducts1.setProductMultiple(null);
                            orderProducts1.setCustomProduct(null);

                            cartItem.setProductName(s.getProductName());
                            cartItem.setImageUrl(s.getMainImage());
                            cartItem.setColor(s.getColor());
                            cartItem.setCategory(s.getCategory());
                            cartItem.setPrice(s.getPrice());
                            cartItem.setDiscount((long) s.getDiscount());
                            cartItem.setAmountSelected(s.getAmountSelected());
                            cartItem.setSku(s.getSku());
                            cartItem.setUuid(s.getUuid());
                            cartItem.setProductId(s.getId());

                        }

                        if(s.getCustomProduct()){

                            // Custom product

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

                            orderProducts1.setProduct(null);
                            orderProducts1.setProductMultiple(null);
                            orderProducts1.setCustomProduct(customProduct);
                        }

                        cart.add(cartItem);
                        orderProducts.add(orderProducts1);
                    }
                    updateCart(cart,clientSide);

                    orders.setProductsData(orderProducts);


                });


                return button;

        }).setAutoWidth(true).setHeader("Actions");

        dialog.add(
                productList
        );

        dialog.open();
    }




    public void showAddOrderDialog(Orders orders, boolean clientSide){

        if(listOfProducts.isEmpty()){
            listOfProducts.addAll(productService.getAllProductsAccordingToTheUser());
        }

        Dialog dialog = new Dialog("Products");
        dialog.setWidth("1000px");

        commonComponents.dialogCloseButton(dialog);

        VerticalLayout main = new VerticalLayout();
        main.setHeight("500px");
        main.setPadding(false);

        Grid<Product> productList = new Grid<>(Product.class,false);
        productList.setItems(listOfProducts);
        productList.setSizeFull();

        productList.addComponentColumn(e->{

            String mainImage = "No_picture.png";
            for(var s : e.getImages()){
                if(s.getImageLogic().equals(ImageLogic.Main)){
                    mainImage = s.getImageUrl();
                }
            }


            Image image = commonComponents.imageCrafter(mainImage ,"80px","80px","15px");

            Span productName = commonComponents.spanCrafterWordNoHide(e.getProductName() == null ? "None" : e.getProductName(),"stat-example");


            Span productSku = commonComponents.spanCrafterWordNoHide(e.getSku() == null ? "Expand" : e.getSku(),"stat-title");

            VerticalLayout nameHolder = new VerticalLayout();
            nameHolder.add(
                    productName,
                    productSku
            );

            HorizontalLayout productHolder = new HorizontalLayout();
            productHolder.setAlignItems(FlexComponent.Alignment.CENTER);
            productHolder.add(
                    image,
                    nameHolder
            );



            return  productHolder;
        }).setAutoWidth(true).setHeader("Product");


        productList.addComponentColumn(e->{



            Span productCategory = commonComponents.spanCrafterWordNoHide(e.getCategory() == null ? "None" : e.getCategory().toString(),"stat-title");

            return  productCategory;
        }).setAutoWidth(true).setHeader("Category");

        productList.addComponentColumn(e->{

            if(e.getMultipleItems()){
                return commonComponents.spanCrafter("Expand","stat-example");
            }
            else {
                Span stockQuantity = commonComponents.spanCrafterWordNoHide(e.getStockQuantity() == null ? "None" : String.format("%s %d", "In stock:", e.getStockQuantity()), "stat-title");
                Span lowStockThreshold = commonComponents.spanCrafterWordNoHide(e.getLowStockThreshold() == null ? "None" : String.format("%s %d", "Threshold:", e.getLowStockThreshold()), "stat-title");

                VerticalLayout stockLevel = new VerticalLayout();
                stockLevel.add(
                        stockQuantity,
                        lowStockThreshold
                );

                return stockLevel;
            }
        }).setAutoWidth(true).setHeader("Stock levels");

        productList.addComponentColumn(e->{

            Span productPrice = commonComponents.spanCrafterWordNoHide("Expand","stat-example");

            if(e.getMultipleItems()){
             return productPrice;
            }
            else {
                return productUI.priceLayout((long) e.getDiscount(), e.getPrice(), "stat-example", true, true);
            }
        }).setAutoWidth(true).setHeader("Price");


        productList.addComponentColumn(e->{


            String mainImage = "No_picture.png";
            for(var s : e.getImages()){
                if(s.getImageLogic().equals(ImageLogic.Main)){
                    mainImage = s.getImageUrl();
                }
            }


            if(e.getMultipleItems()){

                Dialog dialog1 = new Dialog();
                dialog1.setWidth("300px");




                Button button = new Button("Expand");
                button.addClickListener(ee -> {
                    showAllVariant(e.getProductMultiples(),orders,clientSide);
                });



                return button;
            }

            else {


                Button button = new Button("Select");
                OrderAddProducts orderAddProducts = new OrderAddProducts();
                orderAddProducts.setId(e.getId());
                orderAddProducts.setUuid(e.getUuid());
                orderAddProducts.setMainImage(mainImage);
                orderAddProducts.setProductName(e.getProductName());
                orderAddProducts.setSku(e.getSku());
                orderAddProducts.setCategory(e.getCategory());
                orderAddProducts.setStockQuantity(e.getStockQuantity());
                orderAddProducts.setStock(e.getStock());
                orderAddProducts.setPrice(e.getPrice());
                orderAddProducts.setCustomProduct(false);
                orderAddProducts.setDiscount(e.getDiscount());



                button.setVisible(orderAddProducts != null);
                button.addClickListener(ee -> {


                    if (selectedProducts.stream().anyMatch(item -> item.getUuid().equals(orderAddProducts.getUuid()))) {
                        commonComponents.showNotification("Product already exists in the list +1 added", 3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.LUMO_WARNING);
                        for (var s : selectedProducts) {
                            if (s.getUuid().equals(orderAddProducts.getUuid())) {
                                Long value = s.getAmountSelected() == null ? 1 : s.getAmountSelected();
                                value++;
                                s.setAmountSelected(value);
                                break;
                            }
                        }
                        updateGrid(orderItems, selectedProducts);
                        calculateTotal(selectedProducts);
                    } else {
                        orderAddProducts.setAmountSelected(1L);
                        selectedProducts.add(orderAddProducts);
                    }
                    dialog.close();
                    updateGrid(orderItems, selectedProducts);
                    calculateTotal(selectedProducts);

                    if (orders.getProductsData() != null) {
                        orders.getProductsData().clear();
                    }


                    List<OrderProducts> orderProducts = new ArrayList<>();
                    List<Cart> cart = new ArrayList<>();
                    for (var s : selectedProducts) {

                        Cart cartItem = new Cart();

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

                        List<ProductImageData> productImageData = new ArrayList<>();
                        ProductImageData image = new ProductImageData();
                        image.setImageLogic(ImageLogic.Main);
                        image.setImageUrl(s.getMainImage());
                        productImageData.add(image);

                        if(s.getVariant()){



                            productMultiple.setImages(productImageData);
                            productMultiple.setUuid(s.getUuid());
                            productMultiple.setProductName(s.getProductName());
                            productMultiple.setSku(s.getSku());
                            productMultiple.setCategory(s.getCategory());
                            productMultiple.setStockQuantity(s.getStockQuantity());
                            productMultiple.setLowStockThreshold(s.getLowStockThreshold());
                            productMultiple.setStock(s.getStock());
                            productMultiple.setPrice(s.getPrice());
                            productMultiple.setColor(s.getColor());
                            productMultiple.setDiscount(s.getDiscount());

                            orderProducts1.setProduct(null);
                            orderProducts1.setProductMultiple(productMultiple);
                            orderProducts1.setCustomProduct(null);




                            cartItem.setProductName(s.getProductName());
                            cartItem.setImageUrl(s.getMainImage());
                            cartItem.setColor(s.getColor());
                            cartItem.setCategory(s.getCategory());
                            cartItem.setPrice(s.getPrice());
                            cartItem.setDiscount((long) s.getDiscount());
                            cartItem.setAmountSelected(s.getAmountSelected());
                            cartItem.setSku(s.getSku());
                            cartItem.setUuid(s.getUuid());
                            cartItem.setMultiVariantId(s.getId());

                        }
                        if(!s.getVariant()){


                            product.setImages(productImageData);
                            product.setUuid(s.getUuid());
                            product.setProductName(s.getProductName());
                            product.setSku(s.getSku());
                            product.setCategory(s.getCategory());
                            product.setStockQuantity(s.getStockQuantity());
                            product.setLowStockThreshold(s.getLowStockThreshold());
                            product.setStock(s.getStock());
                            product.setPrice(s.getPrice());
                            product.setColor(s.getColor());
                            product.setDiscount(s.getDiscount());

                            orderProducts1.setProduct(product);
                            orderProducts1.setProductMultiple(null);
                            orderProducts1.setCustomProduct(null);

                            cartItem.setProductName(s.getProductName());
                            cartItem.setImageUrl(s.getMainImage());
                            cartItem.setColor(s.getColor());
                            cartItem.setCategory(s.getCategory());
                            cartItem.setPrice(s.getPrice());
                            cartItem.setDiscount((long) s.getDiscount());
                            cartItem.setAmountSelected(s.getAmountSelected());
                            cartItem.setSku(s.getSku());
                            cartItem.setUuid(s.getUuid());
                            cartItem.setProductId(s.getId());
                        }
                        if(s.getCustomProduct()){
                            orderProducts1.setProduct(null);
                            orderProducts1.setProductMultiple(null);
                            orderProducts1.setCustomProduct(customProduct);
                        }

                        cart.add(cartItem);
                        orderProducts.add(orderProducts1);
                    }
                    updateCart(cart,clientSide);
                    orders.setProductsData(orderProducts);


                });


                return button;
            }
        }).setAutoWidth(true).setHeader("Actions");


        TextField field = new TextField("Search");
        field.setWidth("400px");
        field.setClearButtonVisible(true);
        field.setPrefixComponent(VaadinIcon.SEARCH.create());
        field.setValueChangeMode(ValueChangeMode.EAGER);


        field.addValueChangeListener(e->{

            UI ui = UI.getCurrent();
            String jwt = sessionCrafter.extractSession("JWT", String.class);

            main.removeAll();
            main.add(common.loadingOverlay("Searching products",ui));


            CompletableFuture
                    .supplyAsync(()->{

                        List<Product> items = productService.getAllProductsAccordingToTheUserJWT(e.getValue().isBlank() ? "All" : e.getValue(),jwt);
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
                                productList.setItems(ee);
                                main.add(
                                        productList
                                );
                            }


                        });
                    });

        });


        main.add(
                productList
        );

        dialog.add(
                field,
                main
        );


        dialog.open();
    }


    public void showAllVariant(List<ProductMultiple> productMultiples, Orders orders, boolean clientSide){
        Dialog dialog = new Dialog("Multi variant products");
        dialog.setWidth("1000px");
        dialog.setHeight("600px");

        Grid<ProductMultiple> productList = new Grid<>(ProductMultiple.class,false);
        productList.setItems(productMultiples);
        productList.setSizeFull();

        productList.addComponentColumn(e->{

            String mainImage = "No_picture.png";
            for(var s : e.getImages()){
                if(s.getImageLogic().equals(ImageLogic.Main)){
                    mainImage = s.getImageUrl();
                }
            }


            Image image = commonComponents.imageCrafter(mainImage ,"80px","80px","15px");

            Span productName = commonComponents.spanCrafterWordNoHide(e.getProductName() == null ? "None" : e.getProductName(),"stat-example");


            Span productSku = commonComponents.spanCrafterWordNoHide(e.getSku() == null ? "None" : e.getSku(),"stat-title");

            VerticalLayout circle = new VerticalLayout();
            circle.setWidth("25px");
            circle.setHeight("25px");
            circle.getStyle().setBorderRadius("50%");
            circle.getStyle().setBackgroundColor(e.getColor());

            VerticalLayout nameHolder = new VerticalLayout();
            nameHolder.add(
                    productName,
                    productSku,
                    circle
            );

            HorizontalLayout productHolder = new HorizontalLayout();
            productHolder.setAlignItems(FlexComponent.Alignment.CENTER);
            productHolder.add(
                    image,
                    nameHolder
            );



            return  productHolder;
        }).setAutoWidth(true).setHeader("Product");


        productList.addComponentColumn(e->{



            Span productCategory = commonComponents.spanCrafterWordNoHide(e.getCategory() == null ? "None" : e.getCategory().toString(),"stat-title");

            return  productCategory;
        }).setAutoWidth(true).setHeader("Category");

        productList.addComponentColumn(e->{


            Span stockQuantity = commonComponents.spanCrafterWordNoHide(e.getStockQuantity() == null ? "None" : String.format("%s %d","In stock:",e.getStockQuantity()),"stat-title");
            Span lowStockThreshold = commonComponents.spanCrafterWordNoHide(e.getLowStockThreshold() == null ? "None" : String.format("%s %d","Threshold:",e.getLowStockThreshold()),"stat-title");

            VerticalLayout stockLevel = new VerticalLayout();
            stockLevel.add(
                    stockQuantity,
                    lowStockThreshold
            );

            return  stockLevel;
        }).setAutoWidth(true).setHeader("Stock levels");

        productList.addComponentColumn(e->{

            Span productPrice = commonComponents.spanCrafterWordNoHide(String.format("%.2f %s",e.getPrice(),"Eur"),"stat-example");

            return  productUI.priceLayout((long) e.getDiscount(),e.getPrice(),"stat-example",true,true);
        }).setAutoWidth(true).setHeader("Price");


        productList.addComponentColumn(e->{


            String mainImage = "No_picture.png";
            for(var s : e.getImages()){
                if(s.getImageLogic().equals(ImageLogic.Main)){
                    mainImage = s.getImageUrl();
                }
            }


            Button button = new Button("Select variant");


            OrderAddProducts orderAddProducts = new OrderAddProducts();
            orderAddProducts.setId(e.getId());
            orderAddProducts.setUuid(e.getUuid());
            orderAddProducts.setMainImage(mainImage);
            orderAddProducts.setProductName(e.getProductName());
            orderAddProducts.setSku(e.getSku());
            orderAddProducts.setCategory(e.getCategory());
            orderAddProducts.setStockQuantity(e.getStockQuantity());
            orderAddProducts.setStock(e.getStock());
            orderAddProducts.setPrice(e.getPrice());
            orderAddProducts.setColor(e.getColor());
            orderAddProducts.setVariant(true);
            orderAddProducts.setCustomProduct(false);
            orderAddProducts.setDiscount(e.getDiscount());


            button.addClickListener(ee -> {



                if (selectedProducts.stream().anyMatch(item -> item.getUuid().equals(orderAddProducts.getUuid()))) {
                    commonComponents.showNotification("Product already exists in the list +1 added", 3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.LUMO_WARNING);
                    for (var s : selectedProducts) {
                        if (s.getUuid().equals(orderAddProducts.getUuid())) {
                            Long value = s.getAmountSelected() == null ? 1 : s.getAmountSelected();
                            value++;
                            s.setAmountSelected(value);
                            break;
                        }
                    }
                    updateGrid(orderItems, selectedProducts);
                    calculateTotal(selectedProducts);
                } else {
                    orderAddProducts.setAmountSelected(1L);
                    selectedProducts.add(orderAddProducts);
                }
                dialog.close();
                updateGrid(orderItems, selectedProducts);
                calculateTotal(selectedProducts);


                if (orders.getProductsData() != null) {
                    orders.getProductsData().clear();
                }


                List<OrderProducts> orderProducts = new ArrayList<>();
                List<Cart> cart = new ArrayList<>();
                for (var s : selectedProducts) {

                    Cart cartItem = new Cart();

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

                    List<ProductImageData> productImageData = new ArrayList<>();
                    ProductImageData image = new ProductImageData();
                    image.setImageLogic(ImageLogic.Main);
                    image.setImageUrl(s.getMainImage());
                    productImageData.add(image);

                    if(s.getVariant()){



                        productMultiple.setImages(productImageData);
                        productMultiple.setUuid(s.getUuid());
                        productMultiple.setProductName(s.getProductName());
                        productMultiple.setSku(s.getSku());
                        productMultiple.setCategory(s.getCategory());
                        productMultiple.setStockQuantity(s.getStockQuantity());
                        productMultiple.setLowStockThreshold(s.getLowStockThreshold());
                        productMultiple.setStock(s.getStock());
                        productMultiple.setPrice(s.getPrice());
                        productMultiple.setColor(s.getColor());
                        productMultiple.setDiscount(s.getDiscount());

                        orderProducts1.setProduct(null);
                        orderProducts1.setProductMultiple(productMultiple);
                        orderProducts1.setCustomProduct(null);




                        cartItem.setProductName(s.getProductName());
                        cartItem.setImageUrl(s.getMainImage());
                        cartItem.setColor(s.getColor());
                        cartItem.setCategory(s.getCategory());
                        cartItem.setPrice(s.getPrice());
                        cartItem.setDiscount((long) s.getDiscount());
                        cartItem.setAmountSelected(s.getAmountSelected());
                        cartItem.setSku(s.getSku());
                        cartItem.setUuid(s.getUuid());
                        cartItem.setMultiVariantId(s.getId());

                    }
                    if(!s.getVariant()){


                        product.setImages(productImageData);
                        product.setUuid(s.getUuid());
                        product.setProductName(s.getProductName());
                        product.setSku(s.getSku());
                        product.setCategory(s.getCategory());
                        product.setStockQuantity(s.getStockQuantity());
                        product.setLowStockThreshold(s.getLowStockThreshold());
                        product.setStock(s.getStock());
                        product.setPrice(s.getPrice());
                        product.setColor(s.getColor());
                        product.setDiscount(s.getDiscount());

                        orderProducts1.setProduct(product);
                        orderProducts1.setProductMultiple(null);
                        orderProducts1.setCustomProduct(null);

                        cartItem.setProductName(s.getProductName());
                        cartItem.setImageUrl(s.getMainImage());
                        cartItem.setColor(s.getColor());
                        cartItem.setCategory(s.getCategory());
                        cartItem.setPrice(s.getPrice());
                        cartItem.setDiscount((long) s.getDiscount());
                        cartItem.setAmountSelected(s.getAmountSelected());
                        cartItem.setSku(s.getSku());
                        cartItem.setUuid(s.getUuid());
                        cartItem.setProductId(s.getId());
                    }
                    if(s.getCustomProduct()){
                        orderProducts1.setProduct(null);
                        orderProducts1.setProductMultiple(null);
                        orderProducts1.setCustomProduct(customProduct);
                    }

                    cart.add(cartItem);
                    orderProducts.add(orderProducts1);
                }
                updateCart(cart,clientSide);
                orders.setProductsData(orderProducts);


            });


            return button;

        }).setAutoWidth(true).setHeader("Actions");

        dialog.add(
                productList
        );

        dialog.open();
    }


    public void updataTotalValue(Double totalValue){
            totalValueOfItems.setText(String.format("%s: %.2f %s","Total", totalValue,"Eur"));
    }


    public void loadExistingData(){
        updateGrid(orderItems, selectedProducts);
        calculateTotal(selectedProducts);
    }

    // create grid


    public void assembleGrid(Grid<OrderAddProducts> orderItems, List<OrderAddProducts> selectedProducts, Orders orders, boolean clientSide){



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




        if(!clientSide) {

            orderItems.addComponentColumn(e -> {

                Span stockQuantity = commonComponents.spanCrafterWordNoHide(e.getStockQuantity() == null ? "None" : String.format("%s %d", "In stock:", e.getStockQuantity()), "stat-title");
                Span lowStockThreshold = commonComponents.spanCrafterWordNoHide(e.getLowStockThreshold() == null ? "None" : String.format("%s %d", "Threshold:", e.getLowStockThreshold()), "stat-title");

                VerticalLayout stockLevel = new VerticalLayout();
                stockLevel.add(
                        stockQuantity,
                        lowStockThreshold
                );

                return stockLevel;
            }).setAutoWidth(true).setHeader("Stock levels");

        }

        orderItems.addComponentColumn(e->{
           Span productPrice = commonComponents.spanCrafterWordNoHide(e.getPrice() == null ? "None" : String.format("%.2f %s",e.getPrice(),"Eur"),"stat-example");

           if(clientSide){
               return  productUI.priceLayout((long) e.getDiscount(),e.getPrice(),"stat-example",false,true);

           }
           else{
               return  productUI.priceLayout((long) e.getDiscount(),e.getPrice(),"stat-example",true,true);

           }
        }).setAutoWidth(true).setHeader("Price");

        orderItems.addComponentColumn(e->{

            IntegerField quantity = new IntegerField();
            quantity.setStep(1);
            quantity.setMin(1);
            quantity.setMax(100);
            quantity.setValue(e.getAmountSelected() == null ? 1: e.getAmountSelected().intValue());
            quantity.setStepButtonsVisible(true);



            OrderStatus status = orders.getOrderStatus();

            if (status == OrderStatus.Finished
                    || status == OrderStatus.LACK_OF_SUPPLY) {
                quantity.setEnabled(false);
                quantity.addClassName("no-gray-disabled");
            }

            quantity.addValueChangeListener(ee->{

                if(ee.isFromClient()) {
                    e.setAmountSelected(Long.valueOf(String.valueOf(ee.getValue())));
                    updateGrid(orderItems, selectedProducts);
                    calculateTotal(selectedProducts);

                    if (orders.getProductsData() != null) {
                        orders.getProductsData().clear();
                    }
                    List<OrderProducts> orderProducts = new ArrayList<>();
                    List<Cart> cart = new ArrayList<>();
                    for (var s : selectedProducts) {

                        Cart cartItem = new Cart();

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





                        List<ProductImageData> productImageData = new ArrayList<>();
                        ProductImageData image = new ProductImageData();
                        image.setImageLogic(ImageLogic.Main);
                        image.setImageUrl(s.getMainImage());
                        productImageData.add(image);

                        if(s.getVariant()){
                            productMultiple.setImages(productImageData);
                            productMultiple.setUuid(s.getUuid());
                            productMultiple.setProductName(s.getProductName());
                            productMultiple.setSku(s.getSku());
                            productMultiple.setCategory(s.getCategory());
                            productMultiple.setStockQuantity(s.getStockQuantity());
                            productMultiple.setLowStockThreshold(s.getLowStockThreshold());
                            productMultiple.setStock(s.getStock());
                            productMultiple.setPrice(s.getPrice());
                            productMultiple.setColor(s.getColor());
                            productMultiple.setDiscount(s.getDiscount());

                            orderProducts1.setProduct(null);
                            orderProducts1.setProductMultiple(productMultiple);
                            orderProducts1.setCustomProduct(null);


                            cartItem.setProductName(s.getProductName());
                            cartItem.setImageUrl(s.getMainImage());
                            cartItem.setColor(s.getColor());
                            cartItem.setCategory(s.getCategory());
                            cartItem.setPrice(s.getPrice());
                            cartItem.setDiscount((long) s.getDiscount());
                            cartItem.setAmountSelected(s.getAmountSelected());
                            cartItem.setSku(s.getSku());
                            cartItem.setUuid(s.getUuid());
                            cartItem.setMultiVariantId(s.getId());


                        }
                        if(!s.getVariant()){
                            product.setImages(productImageData);
                            product.setUuid(s.getUuid());
                            product.setProductName(s.getProductName());
                            product.setSku(s.getSku());
                            product.setCategory(s.getCategory());
                            product.setStockQuantity(s.getStockQuantity());
                            product.setLowStockThreshold(s.getLowStockThreshold());
                            product.setStock(s.getStock());
                            product.setPrice(s.getPrice());
                            product.setColor(s.getColor());
                            product.setDiscount(s.getDiscount());



                            orderProducts1.setProduct(product);
                            orderProducts1.setProductMultiple(null);
                            orderProducts1.setCustomProduct(null);

                            cartItem.setProductName(s.getProductName());
                            cartItem.setImageUrl(s.getMainImage());
                            cartItem.setColor(s.getColor());
                            cartItem.setCategory(s.getCategory());
                            cartItem.setPrice(s.getPrice());
                            cartItem.setDiscount((long) s.getDiscount());
                            cartItem.setAmountSelected(s.getAmountSelected());
                            cartItem.setSku(s.getSku());
                            cartItem.setUuid(s.getUuid());
                            cartItem.setProductId(s.getId());

                        }

                        if(s.getCustomProduct()){
                            orderProducts1.setProduct(null);
                            orderProducts1.setProductMultiple(null);
                            orderProducts1.setCustomProduct(customProduct);
                        }

                        cart.add(
                                cartItem
                        );

                        orderProducts.add(orderProducts1);
                    }

                    updateCart(cart,clientSide);
                    System.out.println("2222222222222222222222222222222222");
                    System.out.println(orderProducts);
                    orders.setProductsData(orderProducts);
                }
            });

            return  quantity;
        }).setAutoWidth(true).setHeader("Quantity");




        orderItems.addComponentColumn(e->{
            calculateTotal(selectedProducts);
            Button deleteProduct = new Button("", commonComponents.iconCrafter(VaadinIcon.TRASH,"25px","red"));
            Button editCustom = new Button("", VaadinIcon.PENCIL.create());
            editCustom.setVisible(false);

            if(e.getCustomProduct()){
                editCustom.setVisible(true);
            }

            editCustom.addClickListener(ee->{

                updateCustomProductDialog(e,orders,clientSide);
            });


            deleteProduct.addClickListener(ee->{
                selectedProducts.removeIf(item-> item.getUuid().equals(e.getUuid()));
                updateGrid(orderItems, selectedProducts);
                calculateTotal(selectedProducts);

                if(orders.getProductsData() != null) {
                    orders.getProductsData().clear();
                }

                List<OrderProducts> orderProducts = new ArrayList<>();
                List<Cart> cart = new ArrayList<>();
                for (var s : selectedProducts) {

                    Cart cartItem = new Cart();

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

                    List<ProductImageData> productImageData = new ArrayList<>();
                    ProductImageData image = new ProductImageData();
                    image.setImageLogic(ImageLogic.Main);
                    image.setImageUrl(s.getMainImage());
                    productImageData.add(image);

                    if(s.getVariant()){



                        productMultiple.setImages(productImageData);
                        productMultiple.setUuid(s.getUuid());
                        productMultiple.setProductName(s.getProductName());
                        productMultiple.setSku(s.getSku());
                        productMultiple.setCategory(s.getCategory());
                        productMultiple.setStockQuantity(s.getStockQuantity());
                        productMultiple.setLowStockThreshold(s.getLowStockThreshold());
                        productMultiple.setStock(s.getStock());
                        productMultiple.setPrice(s.getPrice());
                        productMultiple.setColor(s.getColor());
                        productMultiple.setDiscount(s.getDiscount());

                        orderProducts1.setProduct(null);
                        orderProducts1.setProductMultiple(productMultiple);
                        orderProducts1.setCustomProduct(null);




                        cartItem.setProductName(s.getProductName());
                        cartItem.setImageUrl(s.getMainImage());
                        cartItem.setColor(s.getColor());
                        cartItem.setCategory(s.getCategory());
                        cartItem.setPrice(s.getPrice());
                        cartItem.setDiscount((long) s.getDiscount());
                        cartItem.setAmountSelected(s.getAmountSelected());
                        cartItem.setSku(s.getSku());
                        cartItem.setUuid(s.getUuid());
                        cartItem.setMultiVariantId(s.getId());

                    }
                    if(!s.getVariant()){


                        product.setImages(productImageData);
                        product.setUuid(s.getUuid());
                        product.setProductName(s.getProductName());
                        product.setSku(s.getSku());
                        product.setCategory(s.getCategory());
                        product.setStockQuantity(s.getStockQuantity());
                        product.setLowStockThreshold(s.getLowStockThreshold());
                        product.setStock(s.getStock());
                        product.setPrice(s.getPrice());
                        product.setColor(s.getColor());
                        product.setDiscount(s.getDiscount());

                        orderProducts1.setProduct(product);
                        orderProducts1.setProductMultiple(null);
                        orderProducts1.setCustomProduct(null);

                        cartItem.setProductName(s.getProductName());
                        cartItem.setImageUrl(s.getMainImage());
                        cartItem.setColor(s.getColor());
                        cartItem.setCategory(s.getCategory());
                        cartItem.setPrice(s.getPrice());
                        cartItem.setDiscount((long) s.getDiscount());
                        cartItem.setAmountSelected(s.getAmountSelected());
                        cartItem.setSku(s.getSku());
                        cartItem.setUuid(s.getUuid());
                        cartItem.setProductId(s.getId());
                    }
                    if(s.getCustomProduct()){
                        orderProducts1.setProduct(null);
                        orderProducts1.setProductMultiple(null);
                        orderProducts1.setCustomProduct(customProduct);
                    }

                    cart.add(cartItem);
                    orderProducts.add(orderProducts1);
                }
                updateCart(cart,clientSide);
                orders.setProductsData(orderProducts);

            });

            OrderStatus status = orders.getOrderStatus();
            if (status == OrderStatus.Finished
                    || status == OrderStatus.LACK_OF_SUPPLY) {
                deleteProduct.setEnabled(false);
            }


            return  new HorizontalLayout(deleteProduct,editCustom);
        }).setAutoWidth(true).setHeader("Actions");






    }


    public void assembleGridPlaceOrder(Grid<OrderAddProducts> orderItems){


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

                return  productUI.priceLayout((long) e.getDiscount(),e.getPrice(),"stat-example",true,true);


        }).setAutoWidth(true).setHeader("Price");

        orderItems.addComponentColumn(e->{

            return  commonComponents.spanCrafter(e.getAmountSelected()  + " " + (e.getAmountSelected() > 1 ? "Units" : "Unit") , "stat-example-bold");

        }).setAutoWidth(true).setHeader("Quantity");


        orderItems.addComponentColumn(e->{

            return  commonComponents.spanCrafter(e.getAmountSelected() + " x " + common.calculatePrice(e.getPrice(),e.getDiscount()) + " = " + (e.getAmountSelected() * common.calculatePrice(e.getPrice(),e.getDiscount())) ,"stat-example");

        }).setAutoWidth(true).setHeader("Total price");








    }



    public void updateCart(List<Cart> cart, boolean client){

        if(client) {
            sessionCrafter.createSession("Cart", cart);
        }

    }



    public void updateGrid(Grid<OrderAddProducts> orderItems, List<OrderAddProducts> selectedProducts){
        orderItems.setItems(selectedProducts);
    }

    public void calculateTotal(List<OrderAddProducts> selectedProducts){
        Double total = 0.0;
        for(var s : selectedProducts){
            Long taken = s.getAmountSelected() == null ? 0 : s.getAmountSelected();



            total+= common.calculatePrice(s.getPrice(),s.getDiscount()) * taken;
        }
        updataTotalValue(total);


    }


}
