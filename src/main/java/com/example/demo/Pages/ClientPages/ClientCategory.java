package com.example.demo.Pages.ClientPages;

import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.DTOS.Client.CategoryDisplay;
import com.example.demo.FilterDTO.Client.ClientProductsFilter;
import com.example.demo.MainLayouts.Client.ClientMainLayout;
import com.example.demo.Pages.ClientPages.Components.MainImageDisplay;
import com.example.demo.Pages.ClientPages.Components.ProductUI;
import com.example.demo.Services.Products.ProductService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import lombok.Setter;

import java.util.List;

@Route(value = "ProductCategory" , layout = ClientMainLayout.class)
public class ClientCategory  extends VerticalLayout implements BeforeEnterObserver {

    CommonComponents commonComponents;
    Common common;
    ProductService productService;
    MainImageDisplay mainImageDisplay;
    ProductUI productUI;

    public ClientCategory(CommonComponents commonComponents, Common common, ProductService productService,MainImageDisplay mainImageDisplay,ProductUI productUI) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.productService = productService;
        this.mainImageDisplay = mainImageDisplay;
        this.productUI = productUI;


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
        filter.setPageCount(200);


        verticalLayout.add(
                mainImageDisplay.mainImage("category_Main_Image.png","Explore category list of the products","Explore and find what your home truly needs"),
                commonComponents.spanCrafterWordNoHide("Categories","activityFeed-name"),
                productUI.categoryList("300px","450px","300px")


        );


        return verticalLayout;
    }







}
