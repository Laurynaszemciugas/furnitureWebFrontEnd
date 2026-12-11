package com.example.demo.Pages.ClientPages;

import com.example.demo.ClientUIUpdater;
import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.ImageViewer;
import com.example.demo.FilterDTO.Client.ClientProductsFilter;
import com.example.demo.MainLayouts.Client.ClientMainLayout;
import com.example.demo.Pages.ClientPages.Components.MainImageDisplay;
import com.example.demo.Pages.ClientPages.Components.ProductUI;
import com.example.demo.Services.Products.ProductService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import lombok.Setter;


@Route(value = "ClientFrontPage" , layout = ClientMainLayout.class)
@Setter
//@Route(value = "EmployeesDashBoard", layout = EmployeeMainLayout.class)
public class ClientHome extends VerticalLayout implements BeforeEnterObserver {


    CommonComponents commonComponents;
    Common common;
    ProductService productService;

    ImageViewer imageViewer;

    ClientUIUpdater uiUpdater;

    ProductUI productUI;

    MainImageDisplay mainImageDisplay;


    public ClientHome(CommonComponents commonComponents, Common common, ProductService productService, ClientUIUpdater uiUpdater, ImageViewer imageViewer, ProductUI productUI,MainImageDisplay mainImageDisplay) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.productService = productService;
        this.uiUpdater = uiUpdater;
        this.imageViewer = imageViewer;
        this.productUI = productUI;
        this.mainImageDisplay = mainImageDisplay;


        setPadding(false);
        setSpacing(false);
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);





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

        // setup filter
        ClientProductsFilter filter = new ClientProductsFilter();
        filter.setPageCount(6);

        // names of the items
        HorizontalLayout categoryHolder = new HorizontalLayout();
        categoryHolder.setWidthFull();
        categoryHolder.setPadding(false);
        categoryHolder.setJustifyContentMode(JustifyContentMode.BETWEEN);

        Button seeAllCategory = new Button("See all");

        categoryHolder.add(
                commonComponents.spanCrafterWordNoHide("Top 5 categories","activityFeed-name"),
                seeAllCategory
        );

        verticalLayout.add(
                mainImageDisplay.mainImage("ClientPageMainImage.png","Make your home comfortable place","Explore and find what your home truly needs"),
                commonComponents.lineCrafter("100%"),
                categoryHolder,
                productUI.categoryList("150px","450px","150px"),
                commonComponents.lineCrafter("100%"),
                commonComponents.spanCrafterWordNoHide("Current products recommendations","activityFeed-name"),
                productUI.productDisplay(productService.getProductsAccordingToFilterNonJWTRandom(filter), "500px","550px","250px",false),
                commonComponents.lineCrafter("100%")

        );


        return verticalLayout;
    }










}
