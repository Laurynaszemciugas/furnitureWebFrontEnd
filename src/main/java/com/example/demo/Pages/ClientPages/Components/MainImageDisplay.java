package com.example.demo.Pages.ClientPages.Components;

import com.example.demo.Common.CommonComponents;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.dom.Style;
import org.springframework.stereotype.Service;

@Service
public class MainImageDisplay {


    CommonComponents commonComponents;


    public MainImageDisplay(CommonComponents commonComponents) {
        this.commonComponents = commonComponents;
    }

    public HorizontalLayout mainImage(String imageToDisplay, String bigText, String littleText){

        HorizontalLayout holder = new HorizontalLayout();
        holder.getStyle().setPosition(Style.Position.RELATIVE);
        holder.setWidthFull();

        Image image = commonComponents.imageCrafter(imageToDisplay,"100%","200px","20px");


        Span mainText = commonComponents.spanCrafterWordNoHide(bigText,"stat-value");
        mainText.setWidth("500px");

        Span desc = commonComponents.spanCrafterWordNoHide(littleText,"stat-description");
        desc.setWidth("500px");

        VerticalLayout v = new VerticalLayout(mainText,desc);
        v.getStyle().setPosition(Style.Position.ABSOLUTE).setTop("10px").setLeft("10px");

        holder.add(
                image,
                v
        );




        return holder;

    }


}
