package com.example.demo.Pages.ClientPages;

import com.example.demo.Common.ColorSelector;
import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.ObjectConverter;
import com.example.demo.Common.Logic.SessionCrafter;
import com.example.demo.DTOS.BreadCrums.BreadCrumsDto;
import com.example.demo.DTOS.User.OrdersOfUsers;
import com.example.demo.Entity.OrderJoin.OrderProducts;
import com.example.demo.Entity.Orders;
import com.example.demo.MainLayouts.Client.ClientMainLayout;
import com.example.demo.Pages.ClientPages.Components.ProductUI;
import com.example.demo.Pages.Orders.OrderAdd.Components.OrderAddProductListAddRemove;
import com.example.demo.Pages.Orders.OrderAdd.Components.OrderGridProductRemoveAdd;
import com.example.demo.Services.LoginService.LoginService;
import com.example.demo.Services.Material.MaterialService;
import com.example.demo.Services.Orders.OrdersService;
import com.example.demo.Services.Products.ProductService;
import com.example.demo.Services.UserService.UserService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import org.jetbrains.kotlin.it.unimi.dsi.fastutil.ints.H;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Route(value = "ClientOrderHistory", layout = ClientMainLayout.class)

public class ClientOrders extends VerticalLayout implements BeforeEnterObserver {

    CommonComponents commonComponents;
    Common common;
    OrderAddProductListAddRemove addProductListAddRemove;
    ProductService productService;
    MaterialService materialService;
    ObjectConverter objectConverter;
    ProductUI productUI;

    OrderAddProductListAddRemove orderAddProductListAddRemove;

    UserService userService;
    OrdersService ordersService;




    LoginService loginService;


    public ClientOrders(CommonComponents commonComponents, Common common,UserService userService, OrdersService ordersService,ProductService productService,MaterialService materialService,ObjectConverter objectConverter,ProductUI productUI) {


        this.commonComponents = commonComponents;
        this.common = common;
        this.userService = userService;
        this.ordersService = ordersService;
        this.productService = productService;
        this.materialService = materialService;
        this.objectConverter = objectConverter;
        this.productUI = productUI;
        this.orderAddProductListAddRemove = new OrderAddProductListAddRemove(commonComponents, common, productService, materialService, objectConverter, productUI);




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

        AtomicBoolean beenLoaded = new AtomicBoolean(false);

        HorizontalLayout h = new HorizontalLayout();
        h.addClassName("layout-flex");
        h.setJustifyContentMode(JustifyContentMode.BETWEEN);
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

        VerticalLayout orderName = new VerticalLayout();
        orderName.setWidth("200px");
        orderName.setPadding(false);
        orderName.setSpacing(false);

        orderName.add(
                commonComponents.spanCrafter(String.format("Orders #%d", info.getId()),"stat-example"),
                commonComponents.spanCrafter(common.dateFormatterWithFormat(info.getCreated(),"MMMM d, yyyy ● h:mma"),"stat-example")

        );


        Span status = commonComponents.spanCrafter(info.getOrderStatus().getDisplayName(),"stat-example");
        status.setWidth("fit-content");
        status.setWidth("150px");
        status.addClassName("stock-badge");
        switch (info.getOrderStatus()){
            case Pending -> status.addClassName("status-pending");
            case CANCELLED -> status.addClassName("stock-out");
            case In_Progress -> status.addClassName("stock-low");
            case Finished -> status.addClassName("stock-in");
            case null, default -> status.addClassName("status-none");
        }

                HorizontalLayout orderIdHolder = new  HorizontalLayout(
                commonComponents.iconCrafter(VaadinIcon.PACKAGE,"35px",packageColor),
                        orderName,
                        status
                );
                orderIdHolder.setWidth("380px");
                orderIdHolder.setAlignItems(Alignment.CENTER);





        HorizontalLayout expandable = new HorizontalLayout();
        expandable.addClassName("layout-flex");
        expandable.setWidthFull();
        expandable.setVisible(false);
        expandable.setPadding(false);

        VerticalLayout left = new VerticalLayout();
        left.setPadding(false);
        left.setWidth("1000px");

        VerticalLayout right = new VerticalLayout();
        right.setPadding(false);
        right.addClassName("island");
        right.setWidth("400px");

        expandable.add(
                left,
                right
        );

        expandable.expand(right);

        Button spread = new Button("Details", VaadinIcon.ARROW_DOWN.create());
        spread.addThemeVariants(ButtonVariant.PRIMARY);
        spread.addClickListener(e->{
            if(expandable.isVisible()){
                expandable.setVisible(false);
                spread.setIcon(VaadinIcon.ARROW_DOWN.create());
            }
            else{
                expandable.setVisible(true);
                spread.setIcon(VaadinIcon.ARROW_UP.create());
                if(!beenLoaded.get()){

                    Orders order = ordersService.getSelectedOrder(info.getId());

                    left.add(
                            orderAddProductListAddRemove.consumerOrderItemsPlaceOrder(order)
                    );
                    right.add(
                            rightGrid(order)
                    );
                    beenLoaded.set(true);
                }
            }

        });


        h.add(
                orderIdHolder,
                ssss("Total", info.getPrice() + " Eur", null),
                ssss("Items", info.getUniqueProduct().toString(), null),
                ssss("Estimated due", common.dateFormatterWithFormat(info.getDueDate(),"MMMM d, yyyy ● h:mma"), VaadinIcon.CALENDAR),
                spread,
                expandable

        );



        return  h;
    }

    public VerticalLayout rightGrid(Orders order){

        VerticalLayout v = new VerticalLayout();
        v.setPadding(false);

        v.add(
            commonComponents.spanCrafter("Order details", "activityFeed-name"),
                orderDetailsCrafter("Payment:", order.getPayMethod().name()),
                commonComponents.lineCrafter("100%"),
                orderDetailsCrafter("Address:", order.getBillingAddress()),
                commonComponents.lineCrafter("100%"),
                orderDetailsCrafter("Phone:", order.getPhoneNumber()),
                commonComponents.lineCrafter("100%"),
                orderDetailsCrafter("Notes:", order.getOrderNote())
        );


        return v;
    }

    public HorizontalLayout orderDetailsCrafter(String name, String value){

        HorizontalLayout h = new HorizontalLayout();
        h.setWidthFull();

        h.add(
                commonComponents.spanCrafter(name, "stat-example-bold"),
                commonComponents.spanCrafter(value, "stat-example")
        );



        return h;
    }


    public VerticalLayout ssss(String name, String info, VaadinIcon icon){

        VerticalLayout v = new VerticalLayout();
        v.setWidth("200px");
        v.setSpacing(false);
        v.setPadding(false);


        HorizontalLayout h = new HorizontalLayout();

        if(icon != null){
            h.add(
                    commonComponents.iconCrafter(icon, "20px","Grey")

            );
        }

        h.add(
                commonComponents.spanCrafter((info == null || info.equals("null")) ? "-" : info,"stat-example-bold")
        );



        v.add(
                commonComponents.spanCrafter(name,"stat-example"),
                h
        );


        return v;
    }



}
