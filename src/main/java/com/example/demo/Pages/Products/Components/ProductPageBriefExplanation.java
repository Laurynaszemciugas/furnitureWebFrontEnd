package com.example.demo.Pages.Products.Components;

import com.example.demo.Common.ColorSelector;
import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.ObjectConverter;
import com.example.demo.Pages.ClientPages.Components.ProductUI;
import com.example.demo.Pages.Orders.OrderAdd.Components.OrderAddProductListAddRemove;
import com.example.demo.Services.Material.MaterialService;
import com.example.demo.Services.Products.ProductService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.spring.annotation.UIScope;
import org.springframework.stereotype.Service;

import java.util.function.Consumer;

public class ProductPageBriefExplanation {


    CommonComponents commonComponents;
    Common common;
    ObjectConverter objectConverter;
    ProductService productService;
    MaterialService materialService;
    ProductUI productUI;

    OrderAddProductListAddRemove orderAddProductListAddRemove;

    boolean firstLoad = true;

    public ProductPageBriefExplanation(CommonComponents commonComponents, Common common, ProductService productService, MaterialService materialService, ObjectConverter objectConverter, ProductUI productUI) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.productService = productService;
        this.materialService = materialService;
        this.objectConverter = objectConverter;

        this.productUI = productUI;
        this.orderAddProductListAddRemove = new OrderAddProductListAddRemove(commonComponents,common,productService,materialService,objectConverter, productUI);
    }





    public HorizontalLayout briefPageExplanation(){
        HorizontalLayout left = commonComponents.biefPageExplanation("Inventory management");


        if(firstLoad){
            left.addClassName("smooth-panel");
            firstLoad = false;
        }
        else{
            left.removeClassName("smooth-panel");
        }

        Button customButton = new Button("Custom");
        customButton.addClickListener(e->{

           orderAddProductListAddRemove.addNewCustomProduct();

        });

        HorizontalLayout right =new HorizontalLayout(
                commonComponents.buttonThemeAndIcon("Add new product","ProductsAdd", ButtonVariant.PRIMARY, VaadinIcon.PLUS,"White"),
                commonComponents.buttonThemeAndIcon("Add multi variant product","ProductsAddMulti", ButtonVariant.PRIMARY, VaadinIcon.PLUS,"White"),
                customButton
        );
        right.addClassName("layout-flex");

        HorizontalLayout main = new HorizontalLayout(left,commonComponents.spaceFiller(),right);
        main.setWidthFull();
        main.setAlignItems(FlexComponent.Alignment.CENTER);
        main.addClassName("layout-flex");


        return main;
    }

}
