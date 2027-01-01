package com.example.demo.MainLayouts.Client;

import com.example.demo.ClientUIUpdater;
import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.SessionCrafter;
import com.example.demo.DTOS.Client.Cart;
import com.example.demo.DTOS.Client.ProductsClients;
import com.example.demo.Entity.ProductJoin.UserFavoriteProducts;
import com.example.demo.Entity.User;
import com.example.demo.FilterDTO.Client.ClientProductsFilter;
import com.example.demo.Pages.ClientPages.ClientCategory;
import com.example.demo.Pages.ClientPages.ClientHome;
import com.example.demo.Pages.ClientPages.Components.ProductUI;
import com.example.demo.Pages.ClientPages.FavoriteProductsPage;
import com.example.demo.Pages.Login.LoginPage;
import com.example.demo.Pages.Material.Page.MaterialPage;
import com.example.demo.Services.Products.ProductService;
import com.vaadin.copilot.shaded.checkerframework.checker.units.qual.A;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.dialog.Dialog;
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
import com.vaadin.flow.component.popover.PopoverPosition;
import com.vaadin.flow.component.popover.PopoverVariant;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.server.VaadinSession;
import lombok.Setter;
import org.jetbrains.kotlin.it.unimi.dsi.fastutil.ints.H;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;


@CssImport("./MainCSS.css")
@Setter
public class ClientMainLayout extends AppLayout {



    CommonComponents commonComponents;
    Common common;


    ClientUIUpdater clientUIUpdater;
    SessionCrafter sessionCrafter;
    ProductUI productUI;


    List<Cart> selectedItems = new ArrayList<>();
    Span totalPrice = new Span();

    ProductService productService;


    public ClientMainLayout(CommonComponents commonComponents, Common common,ClientUIUpdater clientUIUpdater,ProductUI productUI,ProductService productService) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.clientUIUpdater = clientUIUpdater;
        this.sessionCrafter = new SessionCrafter();
        this.productUI = productUI;
        this.productService = productService;


        totalPrice = commonComponents.spanCrafterWordNoHide("","activityFeed-name");

        clientUIUpdater.setUpdateCart(e->{

            openCart();

        });


        createHeader();

        preLoadUserLikedProducts();


    }





    public VerticalLayout getFoundItems(String prompt, Popover popover){

        // data storage
        VerticalLayout searchResults = new VerticalLayout();
        searchResults.setMaxHeight("500px");
        searchResults.setSpacing(false);
        searchResults.setSizeFull();


        if(!prompt.isEmpty()){

            ClientProductsFilter clientProductsFilter = new ClientProductsFilter();
            clientProductsFilter.setPrompt(prompt);
            clientProductsFilter.setPageCount(5);


            UI ui = UI.getCurrent();
            String jwt = sessionCrafter.extractSession("JWT", String.class);


            VerticalLayout expander = new VerticalLayout();
            expander.setHeight("200px");

            searchResults.removeAll();
            searchResults.add(
                    expander,
                    common.loadingOverlay(String.format("Searching '%s'",prompt),ui)
            );

            CompletableFuture
                    .supplyAsync(()->{

                        List<ProductsClients> items = productService.getProductsAccordingToFilter(clientProductsFilter,jwt);
                        common.timer(250);
                        return items;
                    })
                    .thenAccept(e->{
                        ui.access(() -> {
                            searchResults.removeAll();

                            searchResults.add(
                                    commonComponents.spanCrafter("Search results","stat-example")
                            );

                            if(e.isEmpty()){
                                searchResults.add(
                                        new VerticalLayout(
                                                commonComponents.spanCrafter("No items found matching your query","stat-example")
                                        )
                                );
                            }
                            else{
                                searchResults.add(
                                        productUI.searchFinder(e, popover)
                                );
                            }


                        });
                    });

        }




        return searchResults;
    }


    public Popover promptDeeper(TextField search){


        Popover searchPopoverMemory = new Popover();

        UI.getCurrent().addBeforeEnterListener(event -> {
            searchPopoverMemory.close();
        });

        searchPopoverMemory.setOpenOnClick(false);
        searchPopoverMemory.setTarget(search);
        searchPopoverMemory.setWidth("500px");
        searchPopoverMemory.addThemeVariants(PopoverVariant.ARROW,
                PopoverVariant.NO_PADDING);
        searchPopoverMemory.setPosition(PopoverPosition.BOTTOM);


        search.addValueChangeListener(e->{

            searchPopoverMemory.removeAll();
            searchPopoverMemory.add(getFoundItems(e.getValue(),searchPopoverMemory));

            String value = e.getValue();

            if (value.isBlank()) {
                searchPopoverMemory.setOpened(false);
                searchPopoverMemory.setOpenOnClick(false);
            }
            else{
                searchPopoverMemory.setOpened(true);
                searchPopoverMemory.setOpenOnClick(true);


            }

        });

        return searchPopoverMemory;

    }


    public TextField searchField(VaadinIcon prefix){


        Button searchButton = new Button(VaadinIcon.SEARCH.create());
        searchButton.addThemeVariants(ButtonVariant.PRIMARY);
        searchButton.addClassName("desktop");

        TextField search = new TextField();
        if(prefix != null) {
            search.setPrefixComponent(prefix.create());
        }
        search.addClassName("search-bar");
        search.setClearButtonVisible(true);
        search.setPlaceholder("Search for furniture, material or categories");
        search.setValueChangeMode(ValueChangeMode.EAGER);

        search.addKeyPressListener(Key.ENTER, event -> {
            UI.getCurrent().navigate(String.format("ClientProducts/%s/%s",search.getValue().isEmpty() ? "All" : search.getValue(),"All"));
        });



        return search;

    }

    public HorizontalLayout searchFieldButton(TextField search){

        HorizontalLayout searchHolder = new HorizontalLayout();
        searchHolder.setSpacing(false);
        searchHolder.addClassName("search-bar");


        Button searchButton = new Button(VaadinIcon.SEARCH.create());
        searchButton.addThemeVariants(ButtonVariant.PRIMARY);
        searchButton.addClickListener(event -> {
            UI.getCurrent().navigate(String.format("ClientProducts/%s/%s",search.getValue().isEmpty() ? "All" : search.getValue(),"All"));
        });

        searchHolder.add(
                search,
                searchButton
        );




        return searchHolder;

    }

    public void preLoadUserLikedProducts(){


        if(common.isUserLoggedIn()){
            List<UserFavoriteProducts> userFavoriteProducts = productService.getUserFavoriteProducts();
            sessionCrafter.createSession("likedProducts",userFavoriteProducts);
        }



    }

    public SideNav quickActions(){


        SideNav sideNav = new SideNav();
        sideNav.addClassName("horizontal-nav");

        sideNav.addItem(
                new SideNavItem("Home", ClientHome.class, VaadinIcon.HOME.create())
        );

        sideNav.addItem(
                new SideNavItem(
                        "Products",
                        "ClientProducts/All/All",
                        VaadinIcon.CART.create()
                )
        );

        sideNav.addItem(
                new SideNavItem("Categories", ClientCategory.class, VaadinIcon.TAGS.create())
        );

        sideNav.addItem(
                new SideNavItem("About", MaterialPage.class, VaadinIcon.INFO_CIRCLE.create())
        );




        return sideNav;
    }

    public Image logo(){

        Image image = commonComponents.imageCrafter("CompanyLogosss.png","170px","75px","5px");
        image.getStyle().set("cursor", "pointer");

        image.addClickListener(e->{
           UI.getCurrent().navigate("ClientFrontPage");
        });

        return image;

    }


    public HorizontalLayout desktopHeader(){


        HorizontalLayout header = new HorizontalLayout();
        header.getStyle().setGap("40px");
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        header.addClassName("desktop");
        header.addClassName("header-island-simple");
        header.setSizeFull();
        header.setPadding(false);














        Icon cartIcon = commonComponents.iconCrafter(VaadinIcon.CART_O,"30px","ROYALBLUE");
        Icon heartIcon = commonComponents.iconCrafter(VaadinIcon.HEART,"30px","RED");
        Icon account = commonComponents.iconCrafter(VaadinIcon.USER,"30px","RoyalBlue");



        VerticalLayout whiteListed = new VerticalLayout(heartIcon);
        whiteListed.addClassName("island-hover");
        whiteListed.setPadding(false);
        whiteListed.getStyle().setAlignItems(Style.AlignItems.CENTER);
        whiteListed.getStyle().setJustifyContent(Style.JustifyContent.CENTER);
        whiteListed.setWidth("50px");
        whiteListed.setHeight("50px");
        whiteListed.getStyle().setBorderRadius("50%");

        whiteListed.addClickListener(e->{

            if (!common.isUserLoggedIn()) {
                commonComponents.noAccountFound();
                return;
            }
           UI.getCurrent().navigate(FavoriteProductsPage.class);
        });



        VerticalLayout cart = new VerticalLayout(cartIcon);
        cart.addClassName("island-hover");
        cart.setPadding(false);
        cart.getStyle().setAlignItems(Style.AlignItems.CENTER);
        cart.getStyle().setJustifyContent(Style.JustifyContent.CENTER);
        cart.setWidth("50px");
        cart.setHeight("50px");
        cart.getStyle().setBorderRadius("50%");

        cart.addClickListener(e->{

            openCart();

        });

        VerticalLayout user = new VerticalLayout(account);
        user.addClassName("island-hover");
        user.setPadding(false);
        user.getStyle().setAlignItems(Style.AlignItems.CENTER);
        user.getStyle().setJustifyContent(Style.JustifyContent.CENTER);
        user.setWidth("50px");
        user.setHeight("50px");
        user.getStyle().setBorderRadius("50%");

        Popover popover = new Popover();
        popover.setTarget(user);



        VerticalLayout main = new VerticalLayout();
        main.setSpacing(false);
        main.setWidth("200px");

        if(common.isUserLoggedIn()){

            User currentUser = sessionCrafter.extractSession("user_data",User.class);

            Avatar avatar = new Avatar("User profile image",currentUser.getImageUrl());

            HorizontalLayout first = new HorizontalLayout();
            first.setWidthFull();
            first.setAlignItems(FlexComponent.Alignment.CENTER);
            first.add(
                    avatar,
                    commonComponents.spanCrafter(currentUser.getFullName(),"stat-example")
            );

            Button button1 = new Button("User profile", VaadinIcon.USER.create());
            button1.setWidthFull();
            button1.addClickListener(e->{
                popover.close();
                UI.getCurrent().navigate("ClientSettings");

            });

            Button button2 = new Button("Orders", VaadinIcon.CART.create());
            button2.setWidthFull();

            button2.addClickListener(e->{
                popover.close();
               UI.getCurrent().navigate("ClientOrderHistory");
            });

            Button button3 = new Button("Sign out", VaadinIcon.SIGN_OUT.create());

            button3.setWidthFull();
            button3.addThemeVariants(ButtonVariant.PRIMARY);

            button3.addClickListener(e->{
                popover.close();
                UI.getCurrent().navigate(LoginPage.class);
                VaadinSession.getCurrent().close();
            });



            main.add(
                    first,
                    commonComponents.lineCrafter("100%"),
                    button1,
                    button2,
                    button3
            );

        }

        user.addClickListener(e->{

                if(common.isUserLoggedIn()) {
                    popover.setModal(true);
                    popover.add(
                            main
                    );
                }
                else{
                    commonComponents.noAccountFound();
                }
        });




        HorizontalLayout actionHolder = new HorizontalLayout();
        actionHolder.add(
                whiteListed,
                cart,
                user
        );

        TextField search = searchField(null);


        header.add(
                logo(),
                quickActions(),
                searchFieldButton(search),
                promptDeeper(search),
                actionHolder

        );



        return header;
    }


    public VerticalLayout mobileHeader(){


        VerticalLayout holder = new VerticalLayout();
        holder.addClassName("header-island-simple");
        holder.addClassName("mobile");

        holder.setPadding(false);

        HorizontalLayout header = new HorizontalLayout();
        header.setSizeFull();
        header.setSpacing(false);
        header.setPadding(false);














        Icon cartIcon = commonComponents.iconCrafter(VaadinIcon.CART_O,"30px","ROYALBLUE");
        Icon heartIcon = commonComponents.iconCrafter(VaadinIcon.HEART,"30px","RED");
        Icon account = commonComponents.iconCrafter(VaadinIcon.USER,"30px","RoyalBlue");



        VerticalLayout whiteListed = new VerticalLayout(heartIcon);
        whiteListed.addClassName("island-hover");
        whiteListed.setPadding(false);
        whiteListed.getStyle().setAlignItems(Style.AlignItems.CENTER);
        whiteListed.getStyle().setJustifyContent(Style.JustifyContent.CENTER);
        whiteListed.setWidth("50px");
        whiteListed.setHeight("50px");
        whiteListed.getStyle().setBorderRadius("50%");


        VerticalLayout cart = new VerticalLayout(cartIcon);
        cart.addClassName("island-hover");
        cart.setPadding(false);
        cart.getStyle().setAlignItems(Style.AlignItems.CENTER);
        cart.getStyle().setJustifyContent(Style.JustifyContent.CENTER);
        cart.setWidth("50px");
        cart.setHeight("50px");
        cart.getStyle().setBorderRadius("50%");
        cart.addClickListener(e->{
            openCart();
        });


        VerticalLayout user = new VerticalLayout(account);
        user.addClassName("island-hover");
        user.setPadding(false);
        user.getStyle().setAlignItems(Style.AlignItems.CENTER);
        user.getStyle().setJustifyContent(Style.JustifyContent.CENTER);
        user.setWidth("50px");
        user.setHeight("50px");
        user.getStyle().setBorderRadius("50%");

        Popover popover = new Popover();
        popover.setTarget(user);





        HorizontalLayout allHolder = new HorizontalLayout();
        allHolder.setWidthFull();
        allHolder.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        VerticalLayout drawer = new VerticalLayout();
        drawer.setPadding(true);
        drawer.setSpacing(false);
        drawer.setWidth("260px");

        SideNav sideNav = new SideNav();

        sideNav.addItem(
                new SideNavItem("Home", ClientHome.class, VaadinIcon.HOME.create())
        );

        sideNav.addItem(
                new SideNavItem(
                        "Products",
                        "ClientProducts/All/All",
                        VaadinIcon.CART.create()
                )
        );

        sideNav.addItem(
                new SideNavItem("Categories", MaterialPage.class, VaadinIcon.TAGS.create())
        );

        sideNav.addItem(
                new SideNavItem("About", MaterialPage.class, VaadinIcon.INFO_CIRCLE.create())
        );

        drawer.add(sideNav);

        drawer.setVisible(false);



        Button expandOptions = new Button(commonComponents.iconCrafter(VaadinIcon.MENU,"40px","RoyalBlue"));
        expandOptions.addThemeVariants(ButtonVariant.TERTIARY);

        expandOptions.addClickListener(e -> {
            if(drawer.isVisible()){
                drawer.setVisible(false);
                expandOptions.setIcon(VaadinIcon.MENU.create());
            }
            else{
                drawer.setVisible(true);
                expandOptions.setIcon(VaadinIcon.CLOSE.create());
            }
        });

        VerticalLayout main = new VerticalLayout();
        main.setSpacing(false);
        main.setWidth("200px");

        if(common.isUserLoggedIn()) {

            User currentUser = sessionCrafter.extractSession("user_data", User.class);

            Avatar avatar = new Avatar("User profile image", currentUser.getImageUrl());

            HorizontalLayout first = new HorizontalLayout();
            first.setWidthFull();
            first.setAlignItems(FlexComponent.Alignment.CENTER);
            first.add(
                    avatar,
                    commonComponents.spanCrafter(currentUser.getFullName(), "stat-example")
            );

            Button button1 = new Button("User profile", VaadinIcon.USER.create());
            button1.setWidthFull();
            button1.addClickListener(e -> {
                popover.close();
                UI.getCurrent().navigate("ClientSettings");

            });

            Button button2 = new Button("Orders", VaadinIcon.CART.create());
            button2.setWidthFull();

            button2.addClickListener(e -> {
                popover.close();
                UI.getCurrent().navigate("ClientOrderHistory");
            });

            Button button3 = new Button("Sign out", VaadinIcon.SIGN_OUT.create());
            button3.setWidthFull();
            button3.addThemeVariants(ButtonVariant.PRIMARY);

            button3.addClickListener(e -> {
                popover.close();
                UI.getCurrent().navigate(LoginPage.class);
                VaadinSession.getCurrent().close();
            });


            main.add(
                    first,
                    commonComponents.lineCrafter("100%"),
                    button1,
                    button2,
                    button3
            );
        }


        user.addClickListener(e->{

            if(common.isUserLoggedIn()) {
                popover.setModal(true);
                popover.add(
                        main
                );
            }
            else{
                commonComponents.noAccountFound();
            }
        });




        HorizontalLayout navIcon = new HorizontalLayout();
        navIcon.add(
                expandOptions,
                logo()
        );


        HorizontalLayout actionHolder = new HorizontalLayout();
        actionHolder.add(
                whiteListed,
                cart,
                user
        );


        allHolder.add(
                navIcon,
                actionHolder
        );

        TextField search = searchField(VaadinIcon.SEARCH);

        header.add(
                allHolder,
                promptDeeper(search)


        );



        holder.add(
                header,
                drawer,
                searchFieldButton(search)

        );


        return holder;
    }

    private void createHeader() {




//        DrawerToggle toggle = new DrawerToggle();
//        toggle.getStyle().set("background", "transparent")
//                .set("border", "none")
//                .set("box-shadow", "none")
//                .set("padding", "0")
//                .set("margin", "0")
//                .set("cursor", "pointer");



        // header stuff



        addToNavbar(
                desktopHeader(),
                mobileHeader());
    }


    public void openCart(){


        VerticalLayout cartMemory = new VerticalLayout();
        cartMemory.setPadding(false);

        Dialog cart = new Dialog("Cart");
        cart.setWidth("1000px");


        Button close = new Button("Close");

        cart.getFooter().add(close);

        close.addClickListener(e->{
           cart.close();
        });




        selectedItems = sessionCrafter.extractSession("Cart", List.class);

        if(selectedItems == null || selectedItems.isEmpty()) {

            cartMemory.removeAll();
            cartMemory.add(commonComponents.noDataFoundImproved("Cart is currently empty",null,null));
        }
        else{

            cartMemory.removeAll();
            for (var s : selectedItems) {
                cartMemory.add(CraftCartItem(s,cart));
            }
        }


        totalPrice.setText(calculateTotalPrice());
        HorizontalLayout priceHolder = new HorizontalLayout();
        priceHolder.setWidthFull();
        priceHolder.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        priceHolder.add(
                totalPrice
        );


        HorizontalLayout createOrderHolder = new HorizontalLayout();
        createOrderHolder.setWidthFull();
        createOrderHolder.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        Button createOrder = new Button("Create order", VaadinIcon.PLUS.create());
        createOrder.addThemeVariants(ButtonVariant.PRIMARY);

        createOrderHolder.add(
                createOrder
        );



        createOrder.addClickListener(e->{
            cart.close();
            UI.getCurrent().navigate("ClientOrder");
        });

        if(selectedItems == null || selectedItems.isEmpty()){
            createOrder.setVisible(false);
        }


        cart.add(
                cartMemory,
                priceHolder,
                createOrderHolder
        );

        cart.open();


    }

    public HorizontalLayout CraftCartItem(Cart cart, Dialog dialog){


        HorizontalLayout h = new HorizontalLayout();
        h.setMinHeight("200px");
        h.getStyle().setPosition(Style.Position.RELATIVE);
        h.setAlignItems(FlexComponent.Alignment.CENTER);
        h.addClassNames("island","layout-flex");
        h.setWidthFull();


        HorizontalLayout imageHolder = new HorizontalLayout();
        imageHolder.setAlignItems(FlexComponent.Alignment.CENTER);
        imageHolder.add(
                commonComponents.imageCrafter(cart.getImageUrl() == null ? "No_picture.png" : cart.getImageUrl(), "100px","100px","10px"),
                productUI.nameCategoryLayout(cart.getProductName(),cart.getCategory().getDisplayName(),"200px")
        );




        VerticalLayout price = new VerticalLayout();
        price.setAlignItems(FlexComponent.Alignment.CENTER);
        price.setWidthFull();

        Span productPrice = commonComponents.spanCrafterWordNoHide("","activityFeed-name");
        Span discountPrice = commonComponents.spanCrafterWordNoHide("","activityFeed-name");
        Span discount = commonComponents.spanCrafterWordNoHide("","stat-example");
        discount.addClassNames("stock-badge","stock-out ");

        productPrice.setText(cart.getPrice() + "Eur");

        if(cart.getDiscount() > 0){

            productPrice.getStyle()
                    .set("text-decoration", "line-through").setColor("Grey");

            discount.setText("Discount " + (long)cart.getDiscount() + "%" );
            discountPrice.setText(String.format("%.2f Eur",cart.getPrice() - (cart.getPrice() * cart.getDiscount()/100)));


            price.add(
                    discount,
                    discountPrice,
                    productPrice

            );
        }
        else{
            price.add(
                    productPrice
            );
        }


        IntegerField amountOfItems = new IntegerField();
        amountOfItems.setValue(Math.toIntExact(cart.getAmountSelected()));
        amountOfItems.setStepButtonsVisible(true);
        amountOfItems.setMin(1);
        amountOfItems.setMax(99);



        Span totalPriceOfTheProduct = commonComponents.spanCrafterWordNoHide(calculatePrice(amountOfItems.getValue().longValue(),cart.getPrice(),cart.getDiscount()),"stat-example");
        totalPriceOfTheProduct.getStyle().setPosition(Style.Position.ABSOLUTE).setBottom("10px").setRight("10px");


        amountOfItems.addValueChangeListener(e->{

            if(e.getValue() > 99){
                amountOfItems.setValue(99);
                commonComponents.showNotification(String.format("Product %s is already at 99 which is the limit",cart.getProductName()), 3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.ERROR);

                for(var s : selectedItems){
                    if(s.getProductId().equals(cart.getProductId())){
                        s.setAmountSelected(amountOfItems.getValue().longValue());
                    }
                }

                sessionCrafter.createSession("Cart", selectedItems);

                selectedItems = sessionCrafter.extractSession("Cart",List.class);

                totalPriceOfTheProduct.setText(calculatePrice(amountOfItems.getValue().longValue(),cart.getPrice(),cart.getDiscount()));

                totalPrice.setText(calculateTotalPrice());

            }
            else if(e.isFromClient()){

            for(var s : selectedItems){
                if(s.getProductId().equals(cart.getProductId())){
                    s.setAmountSelected(e.getValue().longValue());
                }
            }

            sessionCrafter.createSession("Cart", selectedItems);

            selectedItems = sessionCrafter.extractSession("Cart",List.class);

            totalPriceOfTheProduct.setText(calculatePrice(e.getValue().longValue(),cart.getPrice(),cart.getDiscount()));

            totalPrice.setText(calculateTotalPrice());
}

        });


        Button removeItem = new Button(commonComponents.iconCrafter(VaadinIcon.TRASH,"25px","red"));
        removeItem.addThemeVariants(ButtonVariant.TERTIARY);
        removeItem.getStyle().setPosition(Style.Position.ABSOLUTE).setRight("-5px").setTop("-5px");
        removeItem.addClickListener(e->{
           selectedItems.remove(cart);
           h.setVisible(false);
           h.removeAll();

            totalPrice.setText(calculateTotalPrice());

            commonComponents.showNotification(String.format("%s is removed from your cart", cart.getProductName()),3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.LUMO_SUCCESS);
            if(selectedItems.isEmpty()){
                dialog.close();
            }
        });


        h.add(
                removeItem,
                totalPriceOfTheProduct,
                imageHolder,
                productUI.colorTemplates(cart.getColor(),"25px"),
                productUI.priceLayout(cart.getDiscount(),cart.getPrice(),"activityFeed-name",true,true),
                amountOfItems
        );

        return h;
    }


    public VerticalLayout dotNumber(Long number){

        return new VerticalLayout();

    }

    public String calculatePrice(Long amountSelected, Double unitCost, Long discount){

        String price = "";


        Double totalCost = amountSelected * unitCost;


        if(discount > 0) {
            Double totalCostOfThisProduct = totalCost - (totalCost * discount / 100);
            price = String.format("Cost - %.2f Eur",totalCostOfThisProduct);
        }
        else{
            price = String.format("Cost - %.2f Eur",totalCost);
        }

        return price;

    }


    public String calculateTotalPrice(){

        String price = "";

        Double totalCost = 0.0;

        if(selectedItems != null ) {


            for (var s : selectedItems) {
                Double priceAccordingToSelectedItems = s.getPrice() * s.getAmountSelected();
                if (s.getDiscount() > 1) {
                    totalCost += priceAccordingToSelectedItems - (priceAccordingToSelectedItems * s.getDiscount() / 100);
                } else {
                    totalCost += s.getPrice() * s.getAmountSelected();
                }
            }


        }
        price = String.format("Total cost - %.2f Eur", totalCost);
        return price;

    }




}



