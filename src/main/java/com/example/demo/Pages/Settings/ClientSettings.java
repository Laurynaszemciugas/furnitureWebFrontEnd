package com.example.demo.Pages.Settings;

import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.DTOS.BreadCrums.BreadCrumsDto;
import com.example.demo.MainLayouts.Admin.MainLayout;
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

@Route(value = "ClientSettings", layout = ClientMainLayout.class)

public class ClientSettings extends VerticalLayout implements BeforeEnterObserver {

    CommonComponents commonComponents;
    Common common;



    Tab profileAccount;
    Tab appearance;
    VerticalLayout content = new VerticalLayout();

    ProfileAccount profileAndAccount;
    ApperanceTab apearnce;

    UserService userService;

    LoginService loginService;


    public ClientSettings(CommonComponents commonComponents,  Common common,UserService userService,LoginService loginService ) {


        this.commonComponents = commonComponents;
        this.common = common;

        this.loginService = loginService;

        this.profileAndAccount = new ProfileAccount(commonComponents,common,userService,loginService);
        this.apearnce = new ApperanceTab(commonComponents,common,userService);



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

        profileAccount = new Tab("Profile & Account");

        profileAccount.addClassName("accentTabs");

        Tabs tabs = new Tabs(profileAccount);
        tabs.addClassName("accentTabs");
        tabs.addSelectedChangeListener(
                event -> setContent(event.getSelectedTab()));

        setContent(profileAccount);

        VerticalLayout verticalLayout = new VerticalLayout();
        verticalLayout.setMaxWidth("1650px");
        verticalLayout.getStyle().set("margin-top", "5px");



        verticalLayout.add(
                commonComponents.breadCrums(new BreadCrumsDto("Home", "ClientFrontPage"),new BreadCrumsDto("Settings", null)),
                commonComponents.biefPageExplanation("Settings"),
                tabs,
                content
        );




        return verticalLayout;
    }

    private void setContent(Tab tab) {
        content.removeAll();

        if (tab.equals(profileAccount)) {
            content.add(profileAndAccount.AllInOneClient());

        } else {
            content.add(new Paragraph("This is the Shipping tab"));
        }
    }

}
