package com.example.demo.Pages.ClientPages;

import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.DTOS.BreadCrums.BreadCrumsDto;
import com.example.demo.DTOS.User.OrdersOfUsers;
import com.example.demo.MainLayouts.Client.ClientMainLayout;
import com.example.demo.Pages.Settings.Components.ApperanceTab;
import com.example.demo.Pages.Settings.Components.ProfileAccount;
import com.example.demo.Services.LoginService.LoginService;
import com.example.demo.Services.UserService.UserService;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

import java.util.List;

@Route(value = "ClientOrderHistory", layout = ClientMainLayout.class)

public class ClientOrders extends VerticalLayout implements BeforeEnterObserver {

    CommonComponents commonComponents;
    Common common;

    UserService userService;




    LoginService loginService;


    public ClientOrders(CommonComponents commonComponents, Common common,UserService userService) {


        this.commonComponents = commonComponents;
        this.common = common;
        this.userService = userService;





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
                commonComponents.biefPageExplanation("Order history"),
                historyHolder()
        );




        return verticalLayout;
    }

    public VerticalLayout historyHolder(){

        VerticalLayout v = new VerticalLayout();

        List<OrdersOfUsers> orders = userService.userOrdersList();

        for(var s : orders){
            v.add(itemCrafter(s));
        }

        return v;
    }

    public HorizontalLayout itemCrafter(OrdersOfUsers info){

        HorizontalLayout h = new HorizontalLayout();
        h.setAlignItems(Alignment.CENTER);
        h.setWidthFull();
        h.addClassName("island");



        String packageColor;

        switch (info.getOrderStatus()){
            case Finished -> packageColor = "Green";
            case CANCELLED -> packageColor = "Red";
            case Pending -> packageColor = "Blue";
            case In_Progress -> packageColor = "Yellow";
            case LACK_OF_SUPPLY -> packageColor = "Purple";
            case null, default -> packageColor = "Grey";
        }

        HorizontalLayout orderIdHolder = new  HorizontalLayout(commonComponents.iconCrafter(VaadinIcon.PACKAGE,"35px",packageColor), commonComponents.spanCrafter(String.format("Orders #%d", info.getId()),"stat-example"));
                orderIdHolder.setAlignItems(Alignment.CENTER);

        Span status = commonComponents.spanCrafter(info.getOrderStatus().getDisplayName(),"stat-example");
        status.addClassName("stock-badge");
        switch (info.getOrderStatus()){
            case Pending -> status.addClassName("status-pending");
            case CANCELLED -> status.addClassName("stock-out");
            case In_Progress -> status.addClassName("stock-low");
            case Finished -> status.addClassName("stock-in");
            case null, default -> status.addClassName("status-none");
        }


        h.add(
                orderIdHolder,
                status

        );



        return  h;
    }



}
