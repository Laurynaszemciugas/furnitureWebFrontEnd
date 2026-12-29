package com.example.demo.Pages.ClientPages;

import com.example.demo.ClientUIUpdater;
import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.SessionCrafter;
import com.example.demo.Common.Paganation;
import com.example.demo.DTOS.Client.ProductsClients;
import com.example.demo.Entity.ProductJoin.UserFavoriteProducts;
import com.example.demo.FilterDTO.Client.ClientProductsFilter;
import com.example.demo.MainLayouts.Client.ClientMainLayout;
import com.example.demo.Pages.ClientPages.Components.ProductUI;
import com.example.demo.Pages.Login.LoginPage;
import com.example.demo.Services.Products.ProductService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

import java.util.ArrayList;
import java.util.List;

@Route(value = "ClientFavoritedProducts" , layout = ClientMainLayout.class)
public class FavoriteProductsPage  extends VerticalLayout implements BeforeEnterObserver {

    CommonComponents commonComponents;
    Common common;
    ProductUI productUI;
    SessionCrafter sessionCrafter;
    ClientUIUpdater clientUIUpdater;
    Paganation paganation;
    ProductService productService;

    public FavoriteProductsPage(CommonComponents commonComponents, Common common, ProductUI productUI, ClientUIUpdater clientUIUpdater,ProductService productService) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.productUI = productUI;
        this.sessionCrafter = new SessionCrafter();
        this.clientUIUpdater = clientUIUpdater;
        this.paganation = new Paganation();
        this.productService = productService;




        setPadding(false);
        setSpacing(false);
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);


        addClassName("animation-page");





    }




    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {



        if (!common.isUserLoggedIn()) {
            beforeEnterEvent.rerouteTo("ClientProducts/All/All");
            commonComponents.noAccountFound();
            return;
        }




        removeAll();




        add(mainLayout());


    }



    public VerticalLayout mainLayout() {




        VerticalLayout verticalLayout = new VerticalLayout();
        verticalLayout.setMaxWidth("1650px");
        verticalLayout.getStyle().set("margin-top", "5px");


        ClientProductsFilter filter = new ClientProductsFilter();

        HorizontalLayout main = new HorizontalLayout();
        main.setWidthFull();

        List<ProductsClients> favoriteProducts = productService.getWhiteListedProducts(filter);

        if(favoriteProducts.isEmpty()){
            main.add(
                    commonComponents.noDataFoundImproved("Hmmm... it seems you have no products you liked","Whitelist some !","ClientProducts/All/All")
            );
        }
        else{
            main.add(
                    productUI.productDisplay(favoriteProducts,"350px","350px","350px",true)
            );
        }


        verticalLayout.add(
                firstLayer(),
                main

        );




        return verticalLayout;
    }

    public HorizontalLayout firstLayer(){

        HorizontalLayout h = new HorizontalLayout();
        h.setWidthFull();
        h.setJustifyContentMode(JustifyContentMode.BETWEEN);

        Button clearAllWhiteListedProducts = new Button("Clear whitelist");
        clearAllWhiteListedProducts.addThemeVariants(ButtonVariant.PRIMARY);

        clearAllWhiteListedProducts.addClickListener(e->{

            common.deleteConfirmation("Entire whitelist deletion");

            common.setBooleanConsumer(canDelete->{
                productService.removeAllHeart();
                List<UserFavoriteProducts> userFavoriteProducts = productService.getUserFavoriteProducts();
                sessionCrafter.createSession("likedProducts",userFavoriteProducts);
                common.reloadPage();
            });



        });

        h.add(
            commonComponents.doubleValueRow(
                    commonComponents.iconCrafter(VaadinIcon.HEART,"35px","Red"),
                    commonComponents.spanCrafter("My whitelisted products","activityFeed-name")
            ),
                clearAllWhiteListedProducts

        );


        return h;
    }






}
