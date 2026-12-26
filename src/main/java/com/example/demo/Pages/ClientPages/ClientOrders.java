package com.example.demo.Pages.ClientPages;

import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.DTOS.BreadCrums.BreadCrumsDto;
import com.example.demo.MainLayouts.Client.ClientMainLayout;
import com.example.demo.Pages.Settings.Components.ApperanceTab;
import com.example.demo.Pages.Settings.Components.ProfileAccount;
import com.example.demo.Services.LoginService.LoginService;
import com.example.demo.Services.UserService.UserService;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

@Route(value = "ClientOrderHistory", layout = ClientMainLayout.class)

public class ClientOrders extends VerticalLayout implements BeforeEnterObserver {

    CommonComponents commonComponents;
    Common common;





    LoginService loginService;


    public ClientOrders(CommonComponents commonComponents, Common common ) {


        this.commonComponents = commonComponents;
        this.common = common;





        setPadding(false);
        setSpacing(false);
        setSizeFull();
        setAlignItems(Alignment.CENTER);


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


        verticalLayout.add(
                commonComponents.breadCrums(new BreadCrumsDto("Home", "ClientFrontPage"),new BreadCrumsDto("Order history", null)),
                commonComponents.biefPageExplanation("Order history")
        );



        return verticalLayout;
    }



}
