package com.example.demo.Pages.ClientPages;

import com.example.demo.ClientUIUpdater;
import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.ImageViewer;
import com.example.demo.DTOS.Client.CategoryDisplay;
import com.example.demo.FilterDTO.Client.ClientProductsFilter;
import com.example.demo.MainLayouts.Client.ClientMainLayout;
import com.example.demo.Pages.ClientPages.Components.ProductUI;
import com.example.demo.Services.Products.ProductService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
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

import javax.swing.*;
import java.util.List;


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


    public ClientHome(CommonComponents commonComponents, Common common, ProductService productService, ClientUIUpdater uiUpdater, ImageViewer imageViewer, ProductUI productUI) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.productService = productService;
        this.uiUpdater = uiUpdater;
        this.imageViewer = imageViewer;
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




        Button testButton = new Button("Test if mainLayout gets request");

        testButton.addClickListener(e->{

            uiUpdater.updateCart(true);

        });

        add(mainLayout(),testButton);

    }



    public VerticalLayout mainLayout() {


        VerticalLayout verticalLayout = new VerticalLayout();

        verticalLayout.setMaxWidth("1650px");
        verticalLayout.getStyle().set("margin-top", "5px");

        // setup filter
        ClientProductsFilter filter = new ClientProductsFilter();
        filter.setPageCount(6);


        verticalLayout.add(
                mainImage(),
                commonComponents.spanCrafterWordNoHide("Top categories","activityFeed-name"),
                categoryList(),
                commonComponents.lineCrafter("100%"),
                commonComponents.spanCrafterWordNoHide("Current products recommendations","activityFeed-name"),
                productUI.productDisplay(productService.getProductsAccordingToFilterNonJWTRandom(filter), "500px","550px","250px",false),
                commonComponents.lineCrafter("100%")

        );


        return verticalLayout;
    }


    public HorizontalLayout mainImage(){

        HorizontalLayout holder = new HorizontalLayout();
        holder.getStyle().setPosition(Style.Position.RELATIVE);
        holder.setWidthFull();

        Image image = commonComponents.imageCrafter("ClientPageMainImage.png","100%","200px","20px");


        Span mainText = commonComponents.spanCrafterWordNoHide("Make your home comfortable place","stat-value");
        mainText.setWidth("500px");

        Span desc = commonComponents.spanCrafterWordNoHide("Explore and find what your home truly needs","stat-description");
        desc.setWidth("500px");

        VerticalLayout v = new VerticalLayout(mainText,desc);
        v.getStyle().setPosition(Style.Position.ABSOLUTE).setTop("10px").setLeft("10px");

        holder.add(
                image,
                v
        );




        return holder;

    }


    public VerticalLayout categoryList(){

        List<CategoryDisplay> categoryDisplays = productService.getClientProductCategorys(5);

        VerticalLayout main = new VerticalLayout();
        main.setPadding(false);

        HorizontalLayout h = new HorizontalLayout();
        h.addClassName("layout-flex");
        h.setWidthFull();

        for(var s : categoryDisplays){

            VerticalLayout v = new VerticalLayout();
            v.addClassName("island-hover");


            v.getStyle().set("flex", "1 1 152px");
            v.getStyle().set("max-width", "450px");
            v.getStyle().set("min-width", "152px");

            v.addClickListener(e->{
                    UI.getCurrent().navigate(String.format("ClientProducts/%s/%s","All",s.getCategory().getDisplayName().isEmpty() ? "All" : s.getCategory().getDisplayName()));
            });


            Image image = commonComponents.imageCrafter(s.getImageUrl() == null ? "No_picture.png" : s.getImageUrl(), "100%","100px","10px");


            Icon icon = commonComponents.iconCrafter(VaadinIcon.ANGLE_RIGHT,"25px","RoyalBlue");
            icon.getStyle().setPosition(Style.Position.ABSOLUTE).setRight("5px").setBottom("-2px");

            HorizontalLayout nameCount = new HorizontalLayout();
            nameCount.getStyle().setPosition(Style.Position.RELATIVE);
            nameCount.setAlignItems(Alignment.CENTER);
            nameCount.setWidthFull();
            nameCount.add(
                    commonComponents.spanCrafterWordNoHide(s.getCategory().getDisplayName(),"stat-example"),
                    commonComponents.spanCrafterWordNoHide(String.format("(%d)",s.getAmount()),"stat-description"),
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
        holder.setJustifyContentMode(JustifyContentMode.BETWEEN);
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
