package com.example.demo.Pages.ClientPages.Components;

import com.example.demo.ClientUIUpdater;
import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.SessionCrafter;
import com.example.demo.Common.ReviewCrafter;
import com.example.demo.DTOS.Client.Cart;
import com.example.demo.DTOS.Client.CategoryDisplay;
import com.example.demo.DTOS.Client.ProductsClients;
import com.example.demo.Entity.Product;
import com.example.demo.Entity.ProductJoin.UserFavoriteProducts;
import com.example.demo.Enums.Category;
import com.example.demo.Services.Products.ProductService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.badge.BadgeVariant;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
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
import com.vaadin.flow.component.popover.Popover;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.dom.Style;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductUI {


    ProductService productService;
    CommonComponents commonComponents;
    Common common;
    SessionCrafter sessionCrafter;
    ClientUIUpdater clientUIUpdater;
    ReviewCrafter reviewCrafter;
    DataLogic dataLogic;


    double price = 0.0;
    double discount = 0.0;
    String color = "";

    public ProductUI(ProductService productService, CommonComponents commonComponents, Common common,ClientUIUpdater clientUIUpdater, DataLogic dataLogic) {
        this.productService = productService;
        this.commonComponents = commonComponents;
        this.common = common;
        this.sessionCrafter = new SessionCrafter();
        this.clientUIUpdater =  clientUIUpdater;
        this.reviewCrafter = new ReviewCrafter(commonComponents,common,productService);
        this.dataLogic = dataLogic;
    }


    public VerticalLayout similarProduct(Category category, Long ignore){

        VerticalLayout h = new VerticalLayout();
        h.addClassName("island");
        h.setPadding(false);
        h.setWidthFull();

        h.add(
                commonComponents.spanCrafterWordNoHide("You may also like","activityFeed-name"),
                productDisplay(productService.getSimilarItems(category, ignore), "500px","500px","250px",false)
        );

        return h;
    }


    // Logic for search text field search shower
    public VerticalLayout searchFinder(List<ProductsClients> productsClients, Popover popover) {

        List<String> multiVariantImages2 = new ArrayList<>();
        List<Double> multiVariantPrices2 = new ArrayList<>();
        List<Long> multiVariantDiscounts2 = new ArrayList<>();



        VerticalLayout v = new VerticalLayout();
        v.setPadding(false);


        for (var s : productsClients) {


            // UNPACK ALL CONCAT VALUES
            dataLogic.unPackMultiProductVariantSearchFinder(
                    s,
                    multiVariantImages2,
                    multiVariantPrices2,
                    multiVariantDiscounts2
            );



            HorizontalLayout main = new HorizontalLayout();
            main.getStyle().setPosition(Style.Position.RELATIVE);
            main.setWidthFull();
            main.addClassName("island-product");


            if (s.isMultiVariants()) {

                main.addClickListener(e->{

                    popover.close();
                        UI.getCurrent().navigate("ProductPreview/" + s.getId());

                });


                String url = "No_picture.png";
                if(!multiVariantImages2.isEmpty()) {
                    url = multiVariantImages2.get(0);
                }
                Image image = commonComponents.imageCrafter(url,"100%","120px","5px");
                image.setHeightFull();


                Span multiPrice = new Span();

                if(multiVariantPrices2.size() > 1){
                    multiPrice = commonComponents.spanCrafterWordNoHide( String.format("from %.2f€ to %.2f€",multiVariantPrices2.get(multiVariantPrices2.size()-1),multiVariantPrices2.get(0)) ,"stat-example");
                }
                else{
                    multiPrice = commonComponents.spanCrafterWordNoHide(String.format("%.2f€",multiVariantPrices2.get(0)) ,"stat-example");
                }


                Span span = commonComponents.spanCrafter(s.getProductName(),"activityFeed-name");

                VerticalLayout collection = new VerticalLayout(span,
                        commonComponents.spanCrafterWordNoHide(s.getCategory().getDisplayName(),"stat-description"),
                        multiPrice);
                collection.setSpacing(false);
                collection.setMinWidth("0px");

                main.add(
                        discountBubble(multiVariantDiscounts2.get(0),true, multiVariantDiscounts2.size(),false),
                        image,
                        collection
                );

                v.add(main);
            }

            else{


                Image image = commonComponents.imageCrafter(s.getNonMultiVariantImage() == null ? "No_picture.png" : s.getNonMultiVariantImage(),"100%","120px","5px");
                image.getStyle().setPaddingBottom("10px");

                Span span = commonComponents.spanCrafter(s.getProductName(),"activityFeed-name");

                VerticalLayout collection = new VerticalLayout(span,
                        commonComponents.spanCrafterWordNoHide(s.getCategory().getDisplayName(),"stat-description"),
                        priceLayout(s.getNormalProductDiscount(),s.getNormalProductPrice(),"stat-example",false,false));
                collection.setSpacing(false);
                collection.setMinWidth("0px");

                main.add(
                        discountBubble(s.getNormalProductDiscount(),false, multiVariantDiscounts2.size(),false),
                        image,
                        collection
                );

                main.addClickListener(e->{

                    popover.close();
                    UI.getCurrent().navigate("ProductPreview/" + s.getId());

                });

                v.add(main);

            }

        }

        return v;

    }


    public HorizontalLayout productDisplay(List<ProductsClients> productsClients, String first, String second, String third, boolean reloadHeartWhenItsUnListed){

            List<UserFavoriteProducts> userFavoriteProducts = productService.getUserFavoriteProducts();
            sessionCrafter.createSession("likedProducts",userFavoriteProducts);

        List<Long> multiVariantIds = new ArrayList<>();
        List<String> multiVariantImages = new ArrayList<>();
        List<Double> multiVariantPrices = new ArrayList<>();
        List<Long> multiVariantDiscounts = new ArrayList<>();
        List<String> multiVariantColor = new ArrayList<>();




        HorizontalLayout productHolder = new HorizontalLayout();
        productHolder.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        productHolder.addClassName("layout-flex");
        productHolder.setWidthFull();

        for(var s : productsClients) {
// clear to get fresh data always


            // unpack data and append to the lists
            dataLogic.unPackMultiProductVariantConcat(
                    s,
                    multiVariantIds,
                    multiVariantImages,
                    multiVariantPrices,
                    multiVariantDiscounts,
                    multiVariantColor);


            Div wrapper = new Div();
            wrapper.getStyle().setPosition(Style.Position.RELATIVE);
            wrapper.getStyle().set("flex", "1 1 " + first );
            wrapper.getStyle().set("max-width", second);
            wrapper.getStyle().set("min-width", third);

            if(s.isMultiVariants()){

                VerticalLayout multiVariant = new VerticalLayout();
                multiVariant.getStyle().setPosition(Style.Position.RELATIVE);
                multiVariant.setSpacing(false);
                multiVariant.setPadding(false);
                multiVariant.addClassName("island-product");

                multiVariant.addClickListener(e->{
                    UI.getCurrent().navigate("ProductPreview/" + s.getId());
                });


                // get image
                String url = "No_picture.png";
                if(!multiVariantImages.isEmpty()) {
                     url = multiVariantImages.get(0);
                }
                Image image = commonComponents.imageCrafter(url,"100%","200px","18px");


                if(multiVariantImages.isEmpty()){
                    image.setSrc("No_picture.png");
                }

                HorizontalLayout colorHolder = new HorizontalLayout();
                for(var colors : multiVariantColor){
                    colorHolder.add(
                            colorTemplates(colors,"25px")
                    );
                }



                HorizontalLayout multiPrice = new HorizontalLayout();


                if(multiVariantPrices.size() > 1){
                    multiPrice.add(commonComponents.spanCrafterWordNoHide( String.format("%.2f€ - %.2f€",multiVariantPrices.get(multiVariantPrices.size()-1),multiVariantPrices.get(0)) ,"product-price"));
                }
                else{
                    multiPrice.add(
                            priceLayout(multiVariantDiscounts.get(0),multiVariantPrices.get(0),"product-price",false,false)
                    );
                }

                VerticalLayout allData = new VerticalLayout();


                HorizontalLayout priceAndButton = new HorizontalLayout();
                priceAndButton.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
                priceAndButton.setWidthFull();



                Button addToCart;

                // change the add to the cart button according to the item

                    addToCart = expandMultiVariantOption(s);



                    //this logic works but it makes the multi product id 1 feature not really needed but maybe later fix ?????
                // if multi variant is alone so add it to cart insta
//                else{
//
//                    for(var ss : multiVariantPrices){
//                        price = ss;
//                    }
//
//                    for(var ss : multiVariantDiscounts){
//                        discount = ss;
//                    }
//                    for(var ss : multiVariantColor){
//                        color = ss;
//                    }
//
//                    // add to the cart normal product
//                    HorizontalLayout h = new HorizontalLayout();
//                    h.setWidthFull();
//                    h.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
//
//
//
//                     addToCart = addToCart();
//                    addToCart.addClickListener(e->{
//
//
//                        System.out.println("ITEMS");
//                        System.out.println(price);
//                        System.out.println(discount);
//                        System.out.println(multiVariantIds.getFirst());
//
//
//                        Cart cart = new Cart();
//                        cart.setProductId(s.getId());
//                        cart.setMultiVariantId(multiVariantIds.isEmpty() ? null : multiVariantIds.getFirst());
//                        cart.setProductName(s.getProductName());
//                        cart.setImageUrl(multiVariantImages.isEmpty() ? null : multiVariantImages.getFirst());
//                        cart.setColor(color);
//                        cart.setCategory(s.getCategory());
//                        cart.setPrice(price);
//                        cart.setDiscount((long) discount);
//                        cart.setSku(s.getSku());
//                        cart.setUuid(s.getUuid());
//                        cart.setAmountSelected(1L);
//
//
//
//
//
//
//                        addItemToTheCart(cart);
//                    });
//                }


                priceAndButton.add(
                        multiPrice
                );

                allData.add(
                        nameCategoryLayout(s.getProductName(),s.getCategory().getDisplayName(),"100%"),
                        reviewCrafter.fullStarShowCase(reviewCrafter.starCrafter(s.getStars(),"20px"),s.getStars(),s.getAmountOfReviews()),
                        priceAndButton
                );


                multiVariant.add(
                        discountBubble(multiVariantDiscounts.get(0),true, multiVariantDiscounts.size(),s.getIsNew()),
                        image,
                        allData
                );


                wrapper.add(
                        addToWhiteList(false,false,s.getId(),reloadHeartWhenItsUnListed),
                        multiVariant,
                        addToCart
                );



                productHolder.add(
                        wrapper
                );

            }

            else{

                VerticalLayout multiVariant = new VerticalLayout();
                multiVariant.getStyle().setPosition(Style.Position.RELATIVE);
                multiVariant.setSpacing(false);
                multiVariant.setPadding(false);
                multiVariant.addClassName("island-product");
                multiVariant.addClickListener(e->{

                    UI.getCurrent().navigate("ProductPreview/" + s.getId());

                });

                Image image = commonComponents.imageCrafter(s.getNonMultiVariantImage() == null ? "No_picture.png" : s.getNonMultiVariantImage(),"100%","200px","18px");


                HorizontalLayout colorHolder = new HorizontalLayout();

                    colorHolder.add(
                            colorTemplates(s.getProductColor(), "25px")
                    );


                VerticalLayout allData = new VerticalLayout();


                HorizontalLayout priceAndButton = new HorizontalLayout();
                priceAndButton.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
                priceAndButton.setWidthFull();

                priceAndButton.add(
                        priceLayout(s.getNormalProductDiscount(),s.getNormalProductPrice(),"product-price",false,false)
                );



                allData.add(
                        nameCategoryLayout(s.getProductName(),s.getCategory().getDisplayName(),"100%"),
                        reviewCrafter.fullStarShowCase(reviewCrafter.starCrafter(s.getStars(),"20px"),s.getStars(),s.getAmountOfReviews()),
                        priceAndButton
                );



                multiVariant.add(

                        discountBubble(s.getNormalProductDiscount(),false, multiVariantDiscounts.size(),s.getIsNew()),
                        image,
                        allData
                        );


                // add to the cart normal product
                HorizontalLayout h = new HorizontalLayout();
                h.setWidthFull();
                h.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

                Button addToCart = addToCart();
                addToCart.addClickListener(e->{










                    Cart cart = new Cart();
                    cart.setProductId(s.getId());
                    cart.setMultiVariantId(null);
                    cart.setProductName(s.getProductName());
                    cart.setImageUrl(s.getNonMultiVariantImage());
                    cart.setColor(s.getProductColor());
                    cart.setCategory(s.getCategory());
                    cart.setPrice(s.getNormalProductPrice());
                    cart.setDiscount(s.getNormalProductDiscount());
                    cart.setSku(s.getSku());
                    cart.setUuid(s.getUuid());
                    IntegerField i = new IntegerField();
                    i.setValue(1);
                    cart.setAmountSelected(1L);


                    addItemToTheCart(cart);
                });


                    h.add(
                            addToCart
                    );


                wrapper.add(

                        addToWhiteList(false,false,s.getId(),reloadHeartWhenItsUnListed),
                        multiVariant,
                        h
                );

                productHolder.add(
                        wrapper
                );


            }

        }

        return productHolder;
    }

    public void expandMultiVariantProducts(ProductsClients productsClients){

        Product product = productService.getProduct(productsClients.getId());


        Dialog dialog = new Dialog(product.getProductName());
        dialog.setWidth("800px");

        VerticalLayout main = new VerticalLayout();
        main.setPadding(false);

        Button close =  new Button("Close", e-> dialog.close());
        dialog.getFooter().add(close);

        for(var s : product.getProductMultiples()){
            HorizontalLayout layout = new HorizontalLayout();
            layout.addClassName("layout-flex");
            layout.setAlignItems(FlexComponent.Alignment.CENTER);
            layout.addClassName("island");
            layout.setWidthFull();

            String mainImage = common.extractMainImage(s.getImages(),null);

            Image image = commonComponents.imageCrafter(mainImage,"100px","100px","5px");


            VerticalLayout nameCategory = new VerticalLayout();
            nameCategory.setWidth("200px");
            nameCategory.addClassName("layout-aslong");

            Span name = commonComponents.spanCrafter(s.getProductName(),"stat-example");
            Span category = commonComponents.spanCrafterWordNoHide(product.getCategory().getDisplayName(),"stat-description");


            nameCategory.add(
                    name,
                    category
            );

            Button addToCart = addToCartNormal("100%");
            addToCart.addClickListener(e->{

                Cart cart = new Cart();
                cart.setProductId(product.getId());
                cart.setMultiVariantId(s.getId());
                cart.setProductName(s.getProductName());
                cart.setImageUrl(mainImage);
                cart.setColor(s.getColor());
                cart.setCategory(product.getCategory());
                cart.setPrice(s.getPrice());
                cart.setSku(s.getSku());
                cart.setUuid(s.getUuid());
                cart.setDiscount((long) s.getDiscount());
                cart.setAmountSelected(1L);

                addItemToTheCart(cart);

            });


            layout.add(
                    image,
                    colorTemplates(s.getColor(),"25px"),
                    nameCategory,
                    priceLayout((long) s.getDiscount(),s.getPrice(),"stat-example",true,true),
                    addToCart
            );



            main.add(layout);

        }

        dialog.add(
                main
        );



        dialog.open();
    }


    public Button addToCart(){

        HorizontalLayout h = new HorizontalLayout();
        h.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        Button button = new Button("Add to cart", VaadinIcon.CART.create());
        button.getStyle().setBottom("10px");
        button.getStyle().setRight("10px");
        button.getStyle().setPosition(Style.Position.ABSOLUTE);
        button.addThemeVariants(ButtonVariant.PRIMARY);

        h.add(
                button
        );

        return button;

    }

    public Button addToCartNormal(String width){

        HorizontalLayout h = new HorizontalLayout();
        h.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        Button button = new Button("Add to cart", VaadinIcon.CART.create());
        button.getStyle().setBottom("10px");
        button.setWidth(width);

        button.addThemeVariants(ButtonVariant.PRIMARY);

        h.add(
                button
        );

        return button;

    }


    public Button expandMultiVariantOption(ProductsClients productsClients){

        Button button = new Button("Options", VaadinIcon.LIST.create());
        button.getStyle().setBottom("10px");
        button.getStyle().setRight("10px");
        button.getStyle().setPosition(Style.Position.ABSOLUTE);

        button.addThemeVariants(ButtonVariant.PRIMARY);

        button.addClickListener(e->{
            expandMultiVariantProducts(productsClients);
        });


        return button;

    }

    public VerticalLayout addToWhiteList(boolean selected, boolean resetProducts, Long productId, boolean reloadAfterPressingHeartOut) {

        List<UserFavoriteProducts> userFavoriteProducts =
                sessionCrafter.extractSession(
                        "likedProducts",
                        List.class
                );

        if(userFavoriteProducts != null) {
            for (var s : userFavoriteProducts) {
                if (s.getProduct().equals(productId)) {
                    selected = true;
                }
            }
        }






        Icon icon = selected
                ? commonComponents.iconCrafter(VaadinIcon.HEART,"35px","white")
                : commonComponents.iconCrafter(VaadinIcon.HEART_O,"35px","white");

        icon.setColor(selected ? "red" : "royalblue");
        icon.setSize("24px");

        VerticalLayout button = new VerticalLayout(icon);
        button.addClassName("island-hover");
        button.getStyle().set("cursor", "pointer");
        button.getStyle().setPosition(Style.Position.ABSOLUTE);
        button.getStyle().setTop("10px");
        button.getStyle().setRight("10px");
        button.getStyle().set("width", "44px");
        button.getStyle().set("height", "44px");
        button.getStyle().set("padding", "0");
        button.getStyle().set("background", "white");
        button.getStyle().set("border-radius", "50%");
        button.getStyle().set("align-items", "center");
        button.getStyle().set("justify-content", "center");


        boolean[] isSelected = {selected};
        button.addClickListener(e->{

            if(common.isUserLoggedIn()) {
                isSelected[0] = !isSelected[0];

                if(isSelected[0]){
                    icon.setIcon(VaadinIcon.HEART);
                    icon.setColor("Red");
                    productService.addProductToFavorites(productId);

                }
                else{
                    icon.setIcon(VaadinIcon.HEART_O);
                    icon.setColor("royalblue");
                    if(reloadAfterPressingHeartOut){
                        common.reloadPage();
                    }
                    productService.removeProductToFavorites(productId);

                }

                if (resetProducts) {
                    clientUIUpdater.updateProducts(true);
                }


            }
            else{
                commonComponents.noAccountFound();
            }
        });




        return button;
    }

    public HorizontalLayout discountBubble(Long discount,boolean selected, int size, boolean isNew){

        HorizontalLayout h = new HorizontalLayout();
        h.getStyle().setPosition(Style.Position.ABSOLUTE);

        h.getStyle().setTop("10px");
        h.getStyle().setLeft("10px");

        Span span = commonComponents.spanCrafter("","stat-value");


        if(discount > 0) {
            if (selected && size > 1) {
                span = commonComponents.spanCrafterWordNoHide(String.format("Up to %d", discount) + "%", "stat-example");

            } else {
                span = commonComponents.spanCrafterWordNoHide(String.format("%d", discount) + "%", "stat-example");
            }
        }
        else{
            span.setVisible(false);

        }

        span.addClassName("discount-badge");



       if(discount < 0){
           span.setVisible(false);
       }


       h.add(span);


       if(isNew) {
           Span isNewItem = commonComponents.spanCrafter("New", "stat-value");
           isNewItem.addClassName("discount-badge");
           h.add(
                   isNewItem
           );
       }
        return h;
    }



    public VerticalLayout colorTemplates(String color, String size){

        VerticalLayout v = new VerticalLayout();
        v.getStyle().setBorder("1px solid black");
        v.getStyle().setWidth(size);
        v.getStyle().setHeight(size);
        v.getStyle().setBorderRadius("50%");

        Tooltip.forComponent(v)
                .withText("Color hex: " + color);


        if(color != null) {
            v.getStyle().setBackgroundColor(color);
        }

        return v;

    }

    public void addItemToTheCart(Cart cart) {


        System.out.println("Product ID " +  cart.getProductId());
        System.out.println("Multi ID " +  cart.getMultiVariantId());

        List<Cart> selectedItems = sessionCrafter.extractSession("Cart", List.class);

        if (selectedItems == null) {
            selectedItems = new ArrayList<>();
            sessionCrafter.createSession("Cart", selectedItems);
        }

        boolean exists = false;
        boolean alreadyAtMaxTaken = false;


        if(cart.getMultiVariantId() == null){
        for(var s : selectedItems){
            if(s.getUuid().equals(cart.getUuid())){
                Long amount = s.getAmountSelected() + cart.getAmountSelected();
                if(amount <= 99) {
                    s.setAmountSelected(amount);
                    exists = true;
                }
                else{
                    alreadyAtMaxTaken = true;
                }
            }

        }
        }
        else{
            for(var s : selectedItems){
                if(s.getMultiVariantId() == null){
                    continue;
                }
                if(s.getUuid().equals(cart.getUuid())){
                    Long amount = s.getAmountSelected() + cart.getAmountSelected();
                    if(amount <= 99) {
                        s.setAmountSelected(amount);
                        exists = true;
                    }
                    else{
                        alreadyAtMaxTaken = true;
                    }
                }

            }
        }

        if(alreadyAtMaxTaken){
            commonComponents.showNotification(String.format("Product %s is already at 99 which is the limit",cart.getProductName()), 3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.ERROR);
            return;
        }
        else {



            if (!exists) {
                selectedItems.add(cart);
            }


            sessionCrafter.createSession("Cart", selectedItems);

            Notification notification = new Notification();
            notification.setPosition(Notification.Position.BOTTOM_END);
            notification.setDuration(7000);


            Image image = commonComponents.imageCrafter(cart.getImageUrl(), "100px", "100px", "5px");


            Badge badge = new Badge("");


            Button actionButton;

            if (!exists) {

                Button removeFromCart = new Button("Remove from cart", VaadinIcon.TRASH.create());
                removeFromCart.addThemeVariants(ButtonVariant.TERTIARY);
                removeFromCart.addClickListener(event -> {
                    notification.close();
                    List<Cart> items = sessionCrafter.extractSession("Cart", List.class);

                    items.remove(cart);

                    sessionCrafter.createSession("Cart", items);

                    commonComponents.showNotification(String.format("%s is removed from your cart", cart.getProductName()), 3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.LUMO_SUCCESS);

                });

                actionButton = removeFromCart;

                badge.setText("Added to the cart");
                badge.setIcon(commonComponents.iconCrafter(VaadinIcon.CHECK, "15px", "Green"));
                badge.addThemeVariants(BadgeVariant.SUCCESS);
            } else {

                Button viewCart = new Button("View cart", VaadinIcon.CART.create());
                viewCart.addThemeVariants(ButtonVariant.PRIMARY);
                viewCart.addClickListener(event -> {
                    notification.close();
                    clientUIUpdater.updateCart(true);
                });

                actionButton = viewCart;

                badge.setText(String.format("Added +%d", cart.getAmountSelected()));
                badge.setIcon(commonComponents.iconCrafter(VaadinIcon.PLUS, "15px", "green"));
                badge.addThemeVariants(BadgeVariant.SUCCESS);
            }

            VerticalLayout actionLayout = new VerticalLayout();
            actionLayout.setWidth("200px");
            actionLayout.add(
                    badge,
                    nameCategoryLayout(cart.getProductName(), cart.getCategory().getDisplayName(), "150px")
            );


            Button closeButton = new Button(new Icon("lumo", "cross"));
            closeButton.getStyle().setPosition(Style.Position.ABSOLUTE).setRight("-25px").setTop("-10px");
            closeButton.addThemeVariants(ButtonVariant.TERTIARY);
            closeButton.setAriaLabel("Close");
            closeButton.addClickListener(event -> {
                notification.close();
            });


            HorizontalLayout layout = new HorizontalLayout();
            layout.getStyle().setPosition(Style.Position.RELATIVE);
            layout.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
            layout.setAlignItems(FlexComponent.Alignment.CENTER);
            layout.addClassName("layout-flex");

            layout.add(
                    image,
                    actionLayout,
                    actionButton,
                    closeButton

            );

            notification.add(layout);
            notification.open();
        }


    }

    public Component priceLayout(Long discounts, Double prices, String classNameCss, boolean vertical, boolean includeDiscountedSpan){

        HasComponents price;

        if(vertical){
            VerticalLayout verticalPrice = new VerticalLayout();
            verticalPrice.setWidth("120px");
            verticalPrice.setPadding(false);
            verticalPrice.setSpacing(false);
            price = verticalPrice;

        }
        else{
            HorizontalLayout horizontalPrice = new HorizontalLayout();
            horizontalPrice.setAlignItems(FlexComponent.Alignment.CENTER);
            horizontalPrice.setWidthFull();
            price = horizontalPrice;
        }



        Span productPrice = commonComponents.spanCrafterWordNoHide("",classNameCss);
        Span discountPrice = commonComponents.spanCrafterWordNoHide("",classNameCss);
        Span discount = commonComponents.spanCrafterWordNoHide("",classNameCss);
        discount.addClassNames("stock-badge","stock-out ");

        productPrice.setText(prices + "€");

        if(discounts > 0){

            productPrice.getStyle()
                    .set("text-decoration", "line-through").setColor("Grey");

            discount.setText("Save " + (long)discounts + "%" );
            discountPrice.setText(String.format("%.2f€",prices - (prices * discounts/100)));


            price.add(
                    discountPrice,
                    productPrice

            );

            if (includeDiscountedSpan) {
                price.add(discount);
            }
        }
        else{
            price.add(
                    productPrice
            );
        }

        return (Component) price;

    }


    public VerticalLayout nameCategoryLayout(String productName, String category, String layoutSize){

        VerticalLayout nameCategory = new VerticalLayout();
        nameCategory.setWidth(layoutSize);
        nameCategory.setSpacing(false);
        nameCategory.setPadding(false);
        nameCategory.add(
                commonComponents.spanCrafter(productName,"stat-product"),
                commonComponents.spanCrafter(category,"stat-description")
        );


        return nameCategory;

    }


    public VerticalLayout categoryList(String first, String second, String third){

        List<CategoryDisplay> categoryDisplays = productService.getClientProductCategorys(5);

        VerticalLayout main = new VerticalLayout();
        main.setPadding(false);

        HorizontalLayout h = new HorizontalLayout();
        h.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        h.addClassName("layout-flex");
        h.setWidthFull();

        for(var s : categoryDisplays){

            VerticalLayout v = new VerticalLayout();
            v.addClassName("island-hover");


            v.getStyle().set("flex", "1 1 " + first);
            v.getStyle().set("max-width", second);
            v.getStyle().set("min-width", third);

            v.addClickListener(e->{
                UI.getCurrent().navigate(String.format("ClientProducts/%s/%s","All",s.getCategory().getDisplayName().isEmpty() ? "All" : s.getCategory().getDisplayName()));
            });


            Image image = commonComponents.imageCrafter(s.getImageUrl() == null ? "No_picture.png" : s.getImageUrl(), "100%","100px","10px");


            Icon icon = commonComponents.iconCrafter(VaadinIcon.ANGLE_RIGHT,"25px","RoyalBlue");
            icon.getStyle().setPosition(Style.Position.ABSOLUTE).setRight("5px").setBottom("-2px");

            HorizontalLayout nameCount = new HorizontalLayout();
            nameCount.getStyle().setPosition(Style.Position.RELATIVE);
            nameCount.setAlignItems(FlexComponent.Alignment.CENTER);
            nameCount.setWidthFull();
            nameCount.add(
                    commonComponents.spanCrafterWordNoHide(s.getCategory().getDisplayName(),"stat-example"),
//                    commonComponents.spanCrafterWordNoHide(String.format("(%d)",s.getAmount()),"stat-description"),
                    icon
            );

            v.add(
                    image,
                    nameCount
            );

            h.add(
                    v
            );


        }


        HorizontalLayout holder = new HorizontalLayout();
        holder.setWidthFull();
        holder.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        // Button viewAllCategory = new Button("View all");
        holder.add(
                //   viewAllCategory
        );
        main.add(
                holder,
                h
        );






        return main;
    }



}
