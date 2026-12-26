package com.example.demo.Pages.ClientPages;

import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.CommonGraphs;
import com.example.demo.Common.ReviewCrafter;
import com.example.demo.DTOS.BreadCrums.BreadCrumsDto;
import com.example.demo.DTOS.Client.AddNewReviewProduct;
import com.example.demo.DTOS.Client.Cart;
import com.example.demo.Entity.*;
import com.example.demo.Entity.ProductJoin.ProductMaterials;
import com.example.demo.Enums.ImageLogic;
import com.example.demo.Enums.SpecTypes;
import com.example.demo.MainLayouts.Client.ClientMainLayout;
import com.example.demo.Pages.ClientPages.Components.ProductUI;
import com.example.demo.Services.Products.ProductService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

import java.util.List;

@Route(value = "ProductPreview/:item" , layout = ClientMainLayout.class)
public class ProductPreview extends VerticalLayout implements BeforeEnterObserver {

    CommonComponents commonComponents;
    Common common;
    ProductService productService;

    Product product;

    ReviewCrafter reviewCrafter;

    ProductUI productUI;

    // left side images
    VerticalLayout productImages = new VerticalLayout();
    HorizontalLayout extraImages = new HorizontalLayout();


    // right side text
    VerticalLayout productInfo = new VerticalLayout();


    // description

    VerticalLayout descriptionHolder = new VerticalLayout();

    Image mainImage = new Image();


    Long productId = 0L;
    Long multiVariantId = 0L;

    HorizontalLayout selected;

    CommonGraphs commonGraphs;

    public ProductPreview(CommonComponents commonComponents, Common common, ProductService productService,ProductUI productUI,CommonGraphs commonGraphs) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.productService = productService;
        this.productUI = productUI;
        this.commonGraphs = commonGraphs;


        this.reviewCrafter = new ReviewCrafter(commonComponents,common,productService);


        setPadding(false);
        setSpacing(false);
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);


        addClassName("animation-page");





        descriptionHolder.setWidthFull();
        descriptionHolder.setPadding(false);


    }

    int itemChoice = 0;

    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {

        removeAll();

        int page = Math.toIntExact( Integer.parseInt(beforeEnterEvent.getRouteParameters().get("item").orElse(null)));

        this.itemChoice  = page;


        product = productService.getProduct((long) itemChoice);

        add(mainLayout());


    }









    public VerticalLayout mainLayout() {


        VerticalLayout verticalLayout = new VerticalLayout();
        verticalLayout.setMaxWidth("1650px");
        verticalLayout.getStyle().set("margin-top", "5px");


        verticalLayout.add(
                commonComponents.breadCrums(new BreadCrumsDto("Home",
                        "ClientFrontPage"),
                        new BreadCrumsDto("Products",
                                "ClientProducts/All/All"),
                        new BreadCrumsDto(product.getCategory().getDisplayName(),
                                String.format("ClientProducts/%s/%s","All",
                                        product.getCategory().getDisplayName().isEmpty() ? "All" : product.getCategory().getDisplayName())),
                        new BreadCrumsDto(product.getProductName(), null)),
                firstLayer(),
                descriptionHolder,
                productUI.similarProduct(product.getCategory(), productId)
        );

        specs();



        return verticalLayout;
    }





    public void specs(){

        // remember the review
        HorizontalLayout reviewMemory = new HorizontalLayout();
        reviewMemory.setWidthFull();

        reviewMemory.add(
                reviewCrafter.allInOneComment(product.getComments())
        );





        // update the review
        reviewCrafter.setUpdateReview(e->{


            AddNewReviewProduct addNewReviewProduct = new AddNewReviewProduct();
            addNewReviewProduct.setProductId(productId);
            addNewReviewProduct.setReview(e.getReview());
            addNewReviewProduct.setComment(e.getComment());

            productService.addNewReview(addNewReviewProduct);










        });


        // update only if success
        productService.setSuccess(ee-> {


            if(ee){

                product = productService.getProduct(productId);


                reviewMemory.removeAll();
                reviewMemory.add(
                        reviewCrafter.allInOneComment(product.getComments())
                );
            }


        });

        descriptionHolder.removeAll();

        HorizontalLayout h = new HorizontalLayout();
        h.addClassName("island");
        h.setWidthFull();

        TabSheet tabSheet = new TabSheet();
        tabSheet.add("Description", description());

        tabSheet.add("Specification", specifications());

        tabSheet.add("Price analytics", commonGraphs.productPriceTracker(productId,multiVariantId == null ? -99L : multiVariantId));

        tabSheet.add("Reviews", reviewMemory);



        tabSheet.setWidthFull();


        h.add(
                tabSheet
        );


        descriptionHolder.add(
                h
        );

    }


    public VerticalLayout specifications(){

        VerticalLayout v = new VerticalLayout();

        HorizontalLayout holder = new HorizontalLayout();
        holder.setAlignItems(Alignment.START);
        holder.addClassName("layout-flex");
        holder.setWidthFull();


        HorizontalLayout hh = new HorizontalLayout();
        hh.setWidthFull();
        hh.setJustifyContentMode(JustifyContentMode.BETWEEN);
        hh.add(
                commonComponents.spanCrafterWordNoHide("Type","activityFeed-name"),
                commonComponents.spanCrafterWordNoHide(product.getProductName(),"activityFeed-name")
        );

        VerticalLayout first = new VerticalLayout();
        first.addClassName("island");
        first.setWidth("700px");
        first.setJustifyContentMode(JustifyContentMode.BETWEEN);
        first.add(
                hh
        );


        VerticalLayout second = new VerticalLayout();
        second.setWidth("500px");
        second.addClassName("island");
        second.setJustifyContentMode(JustifyContentMode.BETWEEN);

        Image dimensions = commonComponents.imageCrafter("furnitureDimensions.png","100%","100%","0px");

        second.add(
                dimensions
        );


        holder.add(
                first,
                second
        );
        holder.expand(second);


        for(var specs : product.getExtraDetails()){

            HorizontalLayout h = new HorizontalLayout();
            h.getStyle().setPadding("20x 20px 0px 0px");
            h.setWidthFull();




            if(specs.getSpecTypes().equals(SpecTypes.DEFAULT)) {

                h.setJustifyContentMode(JustifyContentMode.BETWEEN);

                Span name = commonComponents.spanCrafterWordNoHide(specs.getSpecName(), "stat-example");
                Span desc = commonComponents.spanCrafterWordNoHide(specs.getSpecDescription(), "stat-example");

                h.add(
                        name,
                        desc
                );

                first.add(
                        h,
                        commonComponents.lineCrafter("100%")
                );
            }

            else{

                String credentials = "";
                if(specs.getSpecTypes().equals(SpecTypes.HEIGHT)){
                    credentials = "H";
                }
                if(specs.getSpecTypes().equals(SpecTypes.WIDTH)){
                    credentials = "W";
                }
                if(specs.getSpecTypes().equals(SpecTypes.DEPTH)){
                    credentials = "D";
                }


                Span name = commonComponents.spanCrafterWordNoHide(String.format("(%s) %s -",credentials, specs.getSpecName()) , "stat-example");
                Span desc = commonComponents.spanCrafterWordNoHide(specs.getSpecDescription(), "stat-example-bold");

                h.add(
                        name,
                        desc
                );

                second.add(
                        h,
                        commonComponents.lineCrafter("100%")
                );

            }


        }



        v.add(
                commonComponents.spanCrafterWordNoHide("Product specification","stat-value"),
                holder
        );

        return v;
    }

    public HorizontalLayout description(){

        Span description = commonComponents.spanCrafterWordNoHide("No data was found","stat-description");

        String mainImage = "No_picture.png";

        HorizontalLayout materialHolder = new HorizontalLayout();

        if(product.getMultipleItems()){


            for(var s : product.getProductMultiples()){
                if(s.getId().equals(multiVariantId)){
                description.setText(s.getDescription());

                if(!s.getImages().isEmpty()) {
                    for (var img : s.getImages()) {
                        if (img.getImageLogic().equals(ImageLogic.Main)) {
                            mainImage = img.getImageUrl();
                        }
                    }
                }

                // show materials



                    materialHolder.add(
                            displayMaterials(s.getMaterials())
                    );





                }
            }
        }

        else{

            description.setText(product.getDescription());

            for(var img : product.getImages()){
                if(img.getImageLogic().equals(ImageLogic.Main)){
                    mainImage = img.getImageUrl();
                }
            }

            // show materials

                materialHolder.add(
                        displayMaterials(product.getMaterials())
                );



        }



        HorizontalLayout h = new HorizontalLayout();
        h.addClassName("layout-flex");
        h.setJustifyContentMode(JustifyContentMode.EVENLY);
        h.setWidthFull();





        VerticalLayout left = new VerticalLayout();
        left.setWidth("800px");
        left.add(
                commonComponents.spanCrafterWordNoHide("Product description","activityFeed-name"),
                description,
                commonComponents.lineCrafter("100%"),
                commonComponents.spanCrafterWordNoHide("Materials used in " + product.getProductName(),"activityFeed-name"),
                materialHolder

        );


        VerticalLayout right = new VerticalLayout();
        right.setWidth("500px");
        right.setAlignItems(Alignment.CENTER);


        Image image = commonComponents.imageCrafter(mainImage,"100%","50%","10px");
        image.addClassName("island");

        right.add(
                image
        );



        h.add(
                left,
                right
        );
        h.expand(left);


        return h;

    }


    public HorizontalLayout displayMaterials(List<ProductMaterials> materials){


        HorizontalLayout materialHolder = new HorizontalLayout();
        materialHolder.setWidthFull();

        // show materials
        for(var material : materials){

            Dialog materialStats = new Dialog();
            materialStats.setWidth("500px");
            materialStats.getHeader().add(commonComponents.spanCrafter(material.getMaterials().getMaterialName(),"stat-value"));
            commonComponents.dialogCloseButton(materialStats);

            HorizontalLayout dialogFirst = new HorizontalLayout();
            dialogFirst.setWidthFull();

            VerticalLayout careDescriptionHolder = new VerticalLayout();
            careDescriptionHolder.setPadding(false);

            careDescriptionHolder.add(
                    commonComponents.spanCrafter("Material description","activityFeed-name"),
                    commonComponents.spanCrafter(material.getMaterials().getDescription(),"stat-example"),
                    commonComponents.spanCrafter("Material care instructions","activityFeed-name"),
                    commonComponents.spanCrafterWordNoHide(material.getMaterials().getCareInstructions(), "stat-example")

            );


            dialogFirst.add(
                    commonComponents.imageCrafter(common.extractMainImage(null,material.getMaterials().getImages()), "150px", "150px", "5%"),
                    careDescriptionHolder

            );




            HorizontalLayout chate = new HorizontalLayout();
            chate.setWidthFull();

            VerticalLayout v1 = new VerticalLayout(commonComponents.spanCrafter("Color","stat-example-bold"), productUI.colorTemplates(material.getMaterials().getMaterialColor(),"35px"));
            v1.addClassName("island");
            VerticalLayout v2 = new VerticalLayout(commonComponents.spanCrafter("Texture","stat-example-bold"),  commonComponents.spanCrafter(material.getMaterials().getMaterialTextures().getDisplayName(), "stat-example"));
            v2.addClassName("island");
            VerticalLayout v3 = new VerticalLayout(commonComponents.spanCrafter("Grain patern","stat-example-bold"), commonComponents.spanCrafter(material.getMaterials().getMaterialGrainPatterns().getDisplayName(), "stat-example"));
            v3.addClassName("island");


            chate.add(
                    v1,
                    v2,
                    v3
            );




            VerticalLayout v = new VerticalLayout();
            v.setPadding(false);
            v.add(
                    dialogFirst,
                    chate
            );

            materialStats.add(
                    v
            );


            VerticalLayout st = new VerticalLayout();
            st.setWidth("150px");
            st.setAlignItems(Alignment.CENTER);
            st.addClassName("island-hover");
            st.add(
                    commonComponents.imageCrafter(common.extractMainImage(null,material.getMaterials().getImages()), "50px", "50px", "50%"),
                    commonComponents.spanCrafterWordNoHide(material.getMaterials().getMaterialName(), "stat-example")
            );

            materialHolder.add(
                    st
            );


            st.addClickListener(e->{
                materialStats.open();
            });


        }

        return materialHolder;

    }


    public HorizontalLayout firstLayer(){

        HorizontalLayout main = new HorizontalLayout();
        main.addClassName("layout-flex");

        main.setWidthFull();


        VerticalLayout left = productImages;
        left.addClassName("island");

        left.setWidth("100%");
        left.setMaxWidth("680px");


        left.getStyle().set("min-width", "0");


        VerticalLayout right = productInfo;
        right.getStyle().setPosition(Style.Position.RELATIVE);
        right.addClassName("island");
        right.setWidth("800px");

        // load images from the product or the multi first product
        loadImages(null);
        loadInfo(null);

        main.add(
                left,
                right
        );
        main.expand(right);





        return main;


    }





    public void loadInfo(Long id){

        productInfo.removeAll();
        productInfo.add(
                productUI.addToWhiteList(false,false,product.getId(),true)
        );

        //get all starts of this product
        Double totalStars = 0.0;
        int items = product.getComments().size();
        for(var starts : product.getComments()){

            totalStars += starts.getReview();

        }

        Double avgStarts = totalStars / items;


        Span sku = commonComponents.spanCrafterWordNoHide("","stat-description");

        Span stock = commonComponents.spanCrafter("","stock-badge");


        Span productName = commonComponents.spanCrafterWordNoHide("","stat-value");




        Span productDescription = commonComponents.spanCrafterWordNoHide("","stat-description");





        // load first if id is null
        if(product.getMultipleItems()){

            HorizontalLayout price = new HorizontalLayout();
            price.setAlignItems(Alignment.CENTER);
            price.setWidthFull();



            if(id == null) {

                boolean mainAttempted = false;


                for (var s : product.getProductMultiples()) {

                    productId = product.getId();
                    multiVariantId = s.getId();

                    mainAttempted = true;



                    stock =  commonComponents.spanCrafter(s.getStock() == null ? "Unknown" : String.valueOf(s.getStock().getDisplayName()),"activityFeed-name");
                    switch (s.getStock()) {
                        case In_Stock -> stock.addClassName("stock-in");
                        case No_Stock -> stock.addClassName("stock-out");
                        case Low_Stock -> stock.addClassName("stock-low");
                    }

                    sku.setText(String.format("SKU: %s", s.getSku()));
                    productName.setText(s.getProductName());
                    productDescription.setText(s.getDescription());


                    price.add(productUI.priceLayout((long) s.getDiscount(),s.getPrice(),"stat-value",false,true));




                    // break out of this list its no longer needed
                    if (mainAttempted) {
                        break;
                    }


                }
            }

            // if id exists means user pressed other variant

            else{

                for (var s : product.getProductMultiples()) {

                    if(id.equals(s.getId())) {


                       stock =  commonComponents.spanCrafter(s.getStock() == null ? "Unknown" : String.valueOf(s.getStock().getDisplayName()),"activityFeed-name");
                        switch (s.getStock()) {
                            case In_Stock -> stock.addClassName("stock-in");
                            case No_Stock -> stock.addClassName("stock-out");
                            case Low_Stock -> stock.addClassName("stock-low");
                        }

                        sku.setText(String.format("SKU: %s", s.getSku()));
                        productName.setText(s.getProductName());
                        productDescription.setText(s.getDescription());


                        price.add(productUI.priceLayout((long) s.getDiscount(),s.getPrice(),"stat-value",false,true));



                        productId = product.getId();
                        multiVariantId = s.getId();

                    }



                }

            }

            stock.addClassName("stock-badge");
            stock.getStyle().set("width", "fit-content");


            productInfo.add(
                    stock,
                    productName,
                    sku,
                    reviewCrafter.starCrafter(avgStarts,"20px"),
                    price,
                    loadVariant(),
                    changeTheAmount()

            );


        }

        else{


            productId = product.getId();
            multiVariantId = null;


            stock =  commonComponents.spanCrafter(product.getStock() == null ? "Unknown" : String.valueOf(product.getStock().getDisplayName()),"activityFeed-name");
            switch (product.getStock()) {
                case In_Stock -> stock.addClassName("stock-in");
                case No_Stock -> stock.addClassName("stock-out");
                case Low_Stock -> stock.addClassName("stock-low");
            }

            sku.setText(String.format("SKU: %s",product .getSku()));
            productName.setText(product.getProductName());
            productDescription.setText(product.getDescription());




            stock.addClassName("stock-badge");
            stock.getStyle().set("width", "fit-content");

            VerticalLayout skuName = new VerticalLayout(productName, sku);
            skuName.setPadding(false);
            skuName.setSpacing(false);


            productInfo.add(
                    stock,
                    skuName,
                    reviewCrafter.starCrafter(avgStarts,"20px"),
                    productUI.priceLayout((long)product.getDiscount(),product.getPrice(),"stat-value",false,true),
                    loadVariant(),
                    changeTheAmount()
            );


        }








    }

    public VerticalLayout changeTheAmount(){

        VerticalLayout buttonsHolder = new VerticalLayout();
        buttonsHolder.setJustifyContentMode(JustifyContentMode.CENTER);



        IntegerField amount = new IntegerField("Amount");
        amount.setWidth("100%");
        amount.setValue(1);
        amount.setStepButtonsVisible(true);
        amount.setMin(1);
        amount.setMax(99);

        Button addToCart = productUI.addToCartNormal("100%");
        addToCart.addClickListener(e->{

                if(amount.getValue() > 99){
                    commonComponents.showNotification("The maximum of one item can be taken is 99", 3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.ERROR);
                }
                else {

                    Cart cart = new Cart();
                    cart.setProductId(product.getId());
                    cart.setMultiVariantId(multiVariantId);
                    cart.setProductName(product.getProductName());
                    cart.setImageUrl(mainImage.getSrc());
                    cart.setColor(product.getColor());
                    cart.setCategory(product.getCategory());
                    cart.setPrice(product.getPrice());
                    cart.setDiscount((long) product.getDiscount());
                    cart.setAmountSelected(Long.valueOf(amount.getValue()));
                    cart.setSku(product.getSku());
                    cart.setUuid(product.getUuid());

                    productUI.addItemToTheCart(cart);
                }

        });


        buttonsHolder.add(
                amount,
                addToCart
        );
        return buttonsHolder;

    }

    public VerticalLayout loadVariant(){


        VerticalLayout v = new VerticalLayout();
        v.setPadding(false);

        HorizontalLayout h = new HorizontalLayout();
        h.setWidthFull();



        if(product.getProductMultiples().isEmpty()) {


            HorizontalLayout button = new HorizontalLayout();
            button.addClassName("island-hover");
            button.addClassName("island-hover-active");
            button.add(
                    productUI.colorTemplates(product.getColor(), "50px")
            );


            h.add(
                    button

            );


        }
        else {


            for (var s : product.getProductMultiples()) {




                HorizontalLayout button = new HorizontalLayout();
                button.addClassName("island-hover");
                button.add(
                        productUI.colorTemplates(s.getColor(), "50px")
                );


                if (s.getId().equals(multiVariantId)) {
                    selected = button;
                    button.addClassName("island-hover-active");
                }


                button.addClickListener(e -> {

                    if (selected != null) {
                        selected.removeClassName("island-hover-active");
                    }

                    selected = button;
                    button.addClassName("island-hover-active");


                    Long id = s.getId();

                    loadImages(id);
                    loadInfo(id);

                    specs();


                });

                h.add(
                        button

                );
            }
        }


        v.add(
                commonComponents.spanCrafterWordNoHide("Colors","activityFeed-name"),
                h
        );


        return v;

    }






    public void loadImages(Long id){


        // clear images layouts
        extraImages.removeAll();
        productImages.removeAll();

        String defaultImage = "No_picture.png";

        mainImage.setWidthFull();
        mainImage.setHeight("420px");
        mainImage.getStyle().setBorderRadius("10px");
        mainImage.setSrc(defaultImage);

        Scroller scroller = new Scroller(extraImages);
        scroller.setWidthFull();

        productImages.add(
                mainImage,
                scroller
        );

        if(product.getMultipleItems()) {



            if(id == null) {
                // get main image of the first in the list of multi variant products
                if (product.getProductMultiples() != null) {

                    // is main image already tried was
                    boolean mainAttempted = false;

                    for (var s : product.getProductMultiples()) {

                        mainAttempted = true;


                        for (var img : s.getImages()) {

                            if (img.getImageLogic().equals(ImageLogic.Main)) {
                                mainImage.setSrc(img.getImageUrl());


                                addNonMain(img.getImageUrl());

                            } else {
                                addNonMain(img.getImageUrl());
                            }

                        }


                        // break out of this list its no longer needed
                        if (mainAttempted) {

                            break;
                        }
                    }


                }

            }
            else{



                for (var s : product.getProductMultiples()) {


                    if(s.getId().equals(id)) {

                        for (var img : s.getImages()) {

                            if (img.getImageLogic().equals(ImageLogic.Main)) {
                                mainImage.setSrc(img.getImageUrl());


                                addNonMain(img.getImageUrl());

                            } else {
                                addNonMain(img.getImageUrl());
                            }

                        }

                    }
                    else{
                        continue;
                    }



                }



            }








        }

        else{
            // get single product images non multi


            if(product.getImages() != null){

                for(var img : product.getImages()){
                    if(img.getImageLogic().equals(ImageLogic.Main)){
                        mainImage.setSrc(img.getImageUrl());


                        addNonMain(img.getImageUrl());
                    }

                    else{
                        addNonMain(img.getImageUrl());
                    }

                }
            }

        }


    }

    public void addNonMain(String url){


        if(url == null){
            url = "No_picture.png";
        }

        Image nonMainImage = commonComponents.imageCrafter(url, "200px", "150px", "5px");

        String finalUrl = url;
        nonMainImage.addClickListener(e->{

            mainImage.setSrc(finalUrl);


        });

        extraImages.add(
                nonMainImage
        );

    }


}
