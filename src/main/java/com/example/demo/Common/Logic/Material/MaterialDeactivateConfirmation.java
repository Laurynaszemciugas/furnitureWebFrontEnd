package com.example.demo.Common.Logic.Material;

import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.HttpCallLogic;
import com.example.demo.DTOS.Error.ErrorResponse;
import com.example.demo.DTOS.Material.MaterialConfirmationToRemove;
import com.example.demo.Services.Material.MaterialService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.dom.Style;
import org.jetbrains.kotlin.it.unimi.dsi.fastutil.objects.ba;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

@Service
public class MaterialDeactivateConfirmation {


    CommonComponents commonComponents;
    Common common;
    HttpCallLogic httpCallLogic;

    public MaterialDeactivateConfirmation(HttpCallLogic httpCallLogic,CommonComponents commonComponents, Common common) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.httpCallLogic = httpCallLogic;
    }

    public void confirmMaterialDeactivation(MaterialConfirmationToRemove info){

        Dialog confirmation = new Dialog("Confirm deactivation of material (This action is reversible)");




        VerticalLayout main = new VerticalLayout();
        main.setPadding(false);

        main.add(
                commonComponents.spanCrafterWordNoHide(info.getTitle(),"stat-value"),
                commonComponents.spanCrafterWordNoHide(info.getMessage(),"stat-example")
        );

        HorizontalLayout itemHolder = new HorizontalLayout();
        itemHolder.setWidthFull();
        itemHolder.addClassName("layout-flex");

        for(var normalProducts : info.getEffectedProducts()){

            Div wrapper = new Div();

            wrapper.getStyle().set("flex", "1 1 200px");
            wrapper.getStyle().set("max-width", "500px");
            wrapper.getStyle().set("min-width", "200px");
            itemHolder.add(wrapper);

            VerticalLayout product = new VerticalLayout();
            product.addClassName("island");


            String mainImage = "No_picture.png";

            if(!normalProducts.getImages().isEmpty()){
                mainImage = common.extractMainImage(normalProducts.getImages(),null);
            }

            Image image = commonComponents.imageCrafter(mainImage,"100%","100px","5px");


            product.add(
                    image,
                    commonComponents.spanCrafterWordNoHide(normalProducts.getProductName(),"stat-example")
            );

            wrapper.add(
                    product
            );

        }

        for(var normalProducts : info.getEffectMultiProducts()){

            System.out.println(normalProducts.getProduct());


            Div wrapper = new Div();

            wrapper.getStyle().set("flex", "1 1 200px");
            wrapper.getStyle().set("max-width", "500px");
            wrapper.getStyle().set("min-width", "200px");
            itemHolder.add(wrapper);


            VerticalLayout product = new VerticalLayout();
            product.addClassName("island");



            String mainImage = "No_picture.png";

            if(!normalProducts.getImages().isEmpty()){
                mainImage = common.extractMainImage(normalProducts.getImages(),null);
            }

            Image image = commonComponents.imageCrafter(mainImage,"100%","100px","5px");


            product.add(
                    image,
                    commonComponents.spanCrafterWordNoHide(normalProducts.getProductName(),"stat-example")
            );

            wrapper.add(
                    product
            );
        }

        main.add(
                itemHolder
        );

        HorizontalLayout actions = new HorizontalLayout();
        actions.setWidthFull();
        actions.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        Button back = new Button("Back");
        back.addClickListener(e->{
           confirmation.close();
        });


        Button accept = new Button("Accept");
        accept.addThemeVariants(ButtonVariant.PRIMARY);
        accept.addClickListener(e->{

            confirmation.close();


            httpCallLogic.checkResponse(
                    httpCallLogic.HttpCall("material/confirmDeactivateMaterial", HttpMethod.GET, info.getId(), ErrorResponse.class,true),"Materials",null,true);


        });

        actions.add(
                back,
                accept
        );

        confirmation.getFooter().add(
                actions
        );

        confirmation.add(
                main
        );

        confirmation.open();


    }

}
