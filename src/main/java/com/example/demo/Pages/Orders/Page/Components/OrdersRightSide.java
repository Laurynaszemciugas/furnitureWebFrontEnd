package com.example.demo.Pages.Orders.Page.Components;

import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.ObjectConverter;
import com.example.demo.Entity.OrderJoin.OrderProducts;
import com.example.demo.Entity.Orders;
import com.example.demo.DTOS.ComboBoxEmployees;
import com.example.demo.Enums.OrderStatus;
import com.example.demo.Enums.PayMethod;
import com.example.demo.Enums.PayStatus;
import com.example.demo.Pages.ClientPages.Components.ProductUI;
import com.example.demo.Pages.Orders.OrderAdd.Components.OrderAddProductListAddRemove;
import com.example.demo.Services.EmployeeService.EmployeeService;
import com.example.demo.Services.Material.MaterialService;
import com.example.demo.Services.Orders.OrdersService;
import com.example.demo.Services.Products.ProductService;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.data.binder.Binder;
import lombok.SneakyThrows;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public class OrdersRightSide {

    CommonComponents commonComponents;
    Common common;
    EmployeeService employeeService;
    AssignEmployees assignEmployees;
    ProductService productService;
    OrdersService ordersService;
    MaterialService materialService;
    ObjectConverter objectConverter;
    ProductUI productUI;

    // refrence to the leftside component
    OrdersLeftSide ordersLeftSide;


    Orders selectedOrder = new Orders();
    VerticalLayout orderItemsHolder = new VerticalLayout();
    VerticalLayout timeLineHoder = new VerticalLayout();
    VerticalLayout employeeHolder = new VerticalLayout();
    VerticalLayout noteHolder = new VerticalLayout();
    VerticalLayout employeeAssigmentHolder = new VerticalLayout();

    VerticalLayout rightSide;

    Span status;

    // total values to be changed
    Span totalCost;
    Span total;

    Span dueDateForChange;
    Span addressAuto;

    ComboBox<PayStatus> payStatusComboBox = new ComboBox<>("Paid/Unpaid");

    Button finished = new Button();
    Button cancelled = new Button();
    Button inProgress = new Button();
    Button pending = new Button();




    ComboBox<PayMethod> payMethodComboBox = new ComboBox<>("Pay method");
    TextArea address = new TextArea("Address");

    List<ComboBoxEmployees> listEmployees = new ArrayList<>();

    OrderAddProductListAddRemove orderAddProductListAddRemove;

    Binder<Void> binder = new Binder<>();

    Consumer<Orders> ordersConsumer;

    @SneakyThrows
    public OrdersRightSide(
            CommonComponents commonComponents,
            Common common,
            EmployeeService employeeService,
            ProductService productService,
            OrdersService ordersService,
            MaterialService materialService,
            ObjectConverter objectConverter,
            ProductUI productUI

    ) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.employeeService = employeeService;
        this.assignEmployees = new AssignEmployees(commonComponents,common,employeeService);
        this.materialService = materialService;
        this.objectConverter = objectConverter;
        this.productUI = productUI;
        this.orderAddProductListAddRemove = new OrderAddProductListAddRemove(commonComponents,common,productService,materialService,objectConverter,productUI);
        this.productService = productService;
        this.ordersService = ordersService;


        listEmployees.addAll(employeeService.getMiniEmployeeData());
        binder();
    }


    public void setOrdersLeftSide(OrdersLeftSide ordersLeftSide){
        this.ordersLeftSide = ordersLeftSide;
    }

    public void setOrderConsumer(Consumer<Orders> ordersConsumer){
        this.ordersConsumer = ordersConsumer;
    }

    // =============== Right side =========================
    public VerticalLayout rightSideOrderInfo(){
        rightSide = new VerticalLayout();
        rightSide.setVisible(false);



        status = commonComponents.spanCrafter("","stock-badge");
        status.getStyle().set("position","absolute").set("top","15px").set("left","10px");

        HorizontalLayout secondLayer = new HorizontalLayout();
        secondLayer.setPadding(false);
        secondLayer.setWidthFull();
        secondLayer.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        Span orderId = commonComponents.spanCrafter("","activityFeed-name");

        VerticalLayout userData = new VerticalLayout();
        //userData.addClassName("island");
        userData.setPadding(false);
        userData.setWidthFull();


        addressAuto = commonComponents.spanCrafter("none","stat-title");

        address.setHeight("120px");
        address.setWidthFull();
        address.addValueChangeListener(e->{
            selectedOrder.setBillingAddress(e.getValue());
            addressAuto.setText(
                    selectedOrder.getBillingAddress() == null
                            ? "Buyer address: None"
                            : String.format("Buyer address: %s", selectedOrder.getBillingAddress())
            );
        });

        VerticalLayout userSmallInfo = new VerticalLayout();
        userSmallInfo.setPadding(false);
        userSmallInfo.setWidthFull();
        userSmallInfo.addClassName("layout-flex");




        HorizontalLayout thirdLayer = new HorizontalLayout();
        thirdLayer.setPadding(false);
        thirdLayer.setWidthFull();
        thirdLayer.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        Span created = commonComponents.spanCrafter("","stat-title");
        Span buyerName =  commonComponents.spanCrafterWordNoHide(String.format("%s %s", "Buyer name:" ,selectedOrder.getOrderPlacedBy() == null ? selectedOrder.getOrderCreatedByName() == null ? "Unknown" : selectedOrder.getOrderCreatedByName() : selectedOrder.getOrderPlacedBy().getName()),"stat-title");
        Span phoneNumber = commonComponents.spanCrafterWordNoHide(String.format("%s %s", "Buyer phone number:" ,selectedOrder.getPhoneNumber() == null ? "Unknown" : selectedOrder.getPhoneNumber()),"stat-title");
        Span email = commonComponents.spanCrafterWordNoHide(String.format("%s %s", "Buyer Email:" ,selectedOrder.getOrderCreatedByGmail() == null ? "Unknown" : selectedOrder.getOrderCreatedByGmail()),"stat-title");
        totalCost = commonComponents.spanCrafter("","activityFeed-name");




        // CONSUMMER

        ordersLeftSide.setOrderList(e->{

            rightSide.setVisible(true);
            rightSide.addClassName("addLeftSide");
            rightSide.removeClassName("removeLeftSide");

            //get order data
                selectedOrder = ordersService.getSelectedOrder(e);


            String orderStatus = selectedOrder.getOrderStatus() !=null ? selectedOrder.getOrderStatus().getDisplayName() : "None";
            status.getStyle().set("padding","8px");
            status.setText(orderStatus);

            status.removeClassName("status-in-progress");
            status.removeClassName("status-pending");
            status.removeClassName("status-finished");
            status.removeClassName("status-none");

            if(selectedOrder.getOrderStatus() !=null) {
                switch (selectedOrder.getOrderStatus()) {
                    case In_Progress -> status.addClassName("status-in-progress");
                    case Pending -> status.addClassName("status-pending");
                    case Finished -> status.addClassName("status-finished");
                    case CANCELLED -> status.addClassName("stock-out");
                }
            }
            else{
                status.addClassName("status-none");
            }

            String id = selectedOrder.getId() !=null ? "ORD-" + selectedOrder.getId() : "ORD-NULL";


            orderId.setText(id);
            orderId.getStyle().set("color","blue");

            String createdDate = common.dateFormatterWithFormat(selectedOrder.getCreated(),"MMMM d, yyyy ● h:mma");

            created.setText(String.format("%s - %s", "Order created",createdDate));


            orderItemsHolder.removeAll();
            orderItemsHolder.setPadding(false);
            orderItemsHolder.setSpacing(false);
            orderItemsHolder.add(
                    orderAddProductListAddRemove.consumerOrderItems(selectedOrder,false)
            );


            timeLineHoder.removeAll();
            timeLineHoder.setPadding(false);
            timeLineHoder.setSpacing(false);
            timeLineHoder.add(
                    timeline(selectedOrder.getCreated(),selectedOrder.getEstimatedDueDate())
            );


            employeeHolder.removeAll();
            employeeHolder.setPadding(false);
            for(var s : selectedOrder.getEmployees()){
                employeeHolder.add(
                        assignEmployees.loadEmployees(
                                s.getEmployee().getId(),
                                s.getEmployee().getFullName(),
                                s.getEmployee().getEmployeeCategory(),
                                s.getEmployee().getProfileImage(),
                                selectedOrder
                                ));
            }


            // assign employee add remove
            employeeAssigmentHolder.removeAll();
            employeeAssigmentHolder.setPadding(false);
            employeeAssigmentHolder.add(
                    assignEmployees.employeeAssignment(selectedOrder,employeeHolder)
            );


            noteHolder.removeAll();
            noteHolder.setPadding(false);
            noteHolder.add(noteCrafter(selectedOrder.getOrderNote()));



             buyerName.setText(String.format("%s %s", "Buyer name:" ,selectedOrder.getOrderPlacedBy() == null ? selectedOrder.getOrderCreatedByName() == null ? "Unknown" : selectedOrder.getOrderCreatedByName() : selectedOrder.getOrderPlacedBy().getName()));
             phoneNumber.setText(String.format("%s %s", "Buyer phone number:" ,selectedOrder.getPhoneNumber() == null ? "Unknown" : selectedOrder.getPhoneNumber()));
            email.setText(String.format("%s %s", "Buyer Email:" ,selectedOrder.getOrderCreatedByGmail() == null ? "Unknown" : selectedOrder.getOrderCreatedByGmail()));
            addressAuto.setText(
                    selectedOrder.getBillingAddress() == null
                            ? "Buyer address: Unknown"
                            : String.format("Buyer address: %s", selectedOrder.getBillingAddress())
            );
            address.setValue(selectedOrder.getBillingAddress() == null ? "Unknown" : selectedOrder.getBillingAddress());

            payStatusComboBox.setValue(selectedOrder.getPayStatus() == null ? null : selectedOrder.getPayStatus());
            payMethodComboBox.setValue(selectedOrder.getPayMethod() == null ? null : selectedOrder.getPayMethod());

            if(selectedOrder.getOrderStatus().equals(OrderStatus.LACK_OF_SUPPLY)){
                finished.setEnabled(false);
                cancelled.setEnabled(false);
                inProgress.setEnabled(false);
                pending.setEnabled(false);
            }

            if(selectedOrder.getOrderStatus().equals(OrderStatus.Finished)){
                finished.setEnabled(true);
                cancelled.setEnabled(true);
                inProgress.setEnabled(true);
                pending.setEnabled(true);
            }

            if(selectedOrder.getOrderStatus().equals(OrderStatus.Finished) || selectedOrder.getOrderStatus().equals(OrderStatus.LACK_OF_SUPPLY)){
                payStatusComboBox.setReadOnly(true);
                payMethodComboBox.setReadOnly(true);
                address.setReadOnly(true);



            }

            else{
                payStatusComboBox.setReadOnly(false);
                payMethodComboBox.setReadOnly(false);

                finished.setEnabled(true);
                cancelled.setEnabled(true);
                inProgress.setEnabled(true);
                pending.setEnabled(true);
                address.setReadOnly(false);

            }

        });






        Button save = commonComponents.normalThemeButtonNoNavigate("Save",ButtonVariant.LUMO_PRIMARY);

        Button exit = commonComponents.normalThemeButtonNoNavigate("Cancel",ButtonVariant.LUMO_ICON);
        exit.addClickListener(e->{
           hideRightSide();
        });


        save.addClickListener(e->{
            if(binder.validate().isOk()) {
                ordersConsumer.accept(selectedOrder);
            }
            else{
                commonComponents.showNotification("Form is not properly filled",3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.ERROR);
            }
            });







        secondLayer.add(
                orderId
        );









        userSmallInfo.add(
                buyerName,
                phoneNumber,
                addressAuto,
                email

        );

        userData.add(
                commonComponents.spanCrafterWordNoHide("Buyer info","activityFeed-name"),
                userSmallInfo,
                address

        );

        userData.addClassName("island");




        thirdLayer.add(
                created
        );




        HorizontalLayout actions = new HorizontalLayout();
        actions.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        actions.setWidthFull();
        actions.add(
                exit,
                save
        );

        VerticalLayout first = new VerticalLayout();
        first.addClassName("island");
        first.getStyle().set("position","relative");
        first.setPadding(false);
        first.add(
                status,
                actions,
                secondLayer,
                thirdLayer
        );


        VerticalLayout buttons = new VerticalLayout();
        buttons.setWidthFull();
        buttons.setPadding(false);
        buttons.addClassName("island");

        buttons.add(
                commonComponents.spanCrafter("Order settings","activityFeed-name"),
                orderStatusButtons(),
                actionButtons()
        );


        rightSide.add(
                first,
                userData,
                orderItemsHolder,
                timeLineHoder,
                employeeAssigmentHolder,
                noteHolder,
                buttons

        );




        return rightSide;
    }

    public VerticalLayout orderListRight(List<OrderProducts> orderProducts, double totalCost){
        VerticalLayout v = new VerticalLayout();
        v.setWidthFull();
        v.addClassName("island");




        if(orderProducts!=null){
            total.setText(String.format("%.2f %s",totalCost,"Eur"));
        }


        v.add(
                orderAddProductListAddRemove.consumerOrderItems(selectedOrder,false)
        );


        return  v;
    }

    public HorizontalLayout orderListItemsCraft(Long id ,Long amount, String productName, double cost){
        HorizontalLayout h = new HorizontalLayout();
        h.setWidthFull();
        h.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        h.setHeight("50px");
        h.setAlignItems(FlexComponent.Alignment.CENTER);

        Button button = commonComponents.buttonThemeAndIconNoNavigate("", ButtonVariant.LUMO_ICON, VaadinIcon.TRASH,"Blue");
        button.setVisible(false);



        button.addClickListener(e->{
            selectedOrder.getProductsData().removeIf(product -> product.getId().equals(id));

            h.getParent().ifPresent(parent ->{
                ((HasComponents) parent).remove(h);
            });

            commonComponents.showNotification("Removed product " +  productName,3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.LUMO_SUCCESS);


        });

        h.getElement().addEventListener("mouseenter", e -> {
            if(!selectedOrder.getOrderStatus().equals(OrderStatus.Finished) || !selectedOrder.getOrderStatus().equals(OrderStatus.LACK_OF_SUPPLY) ){
                button.setVisible(true);
            }
        });


        h.getElement().addEventListener("mouseleave", e -> {
            if(!selectedOrder.getOrderStatus().equals(OrderStatus.Finished) || !selectedOrder.getOrderStatus().equals(OrderStatus.LACK_OF_SUPPLY)){
                button.setVisible(false);
            }


        });

        Span name  = commonComponents.spanCrafterWordNoHide(String.format("%s %s","●",productName),"stat-title");

        IntegerField amountCounter = new IntegerField();
        amountCounter.setStep(1);
        amountCounter.setMax(100);
        amountCounter.setMin(1);
        amountCounter.setStepButtonsVisible(true);
        amountCounter.setValue(Math.toIntExact(amount == null ? 0 : amount));

        if(selectedOrder.getOrderStatus().equals(OrderStatus.Finished) || selectedOrder.getOrderStatus().equals(OrderStatus.LACK_OF_SUPPLY)){

            amountCounter.setReadOnly(true);

        }


        double estimatedCost = amount == null ? 0 : amount * cost;
        Span costOfProducts = commonComponents.spanCrafterWordNoHide(String.format("%.2f %s",estimatedCost,"Eur"),"stat-title");

        amountCounter.addValueChangeListener(e->{
           if(e.getValue() <= 0){
               commonComponents.showNotification("Cannot make a product quanitity less or equal than 0 ",3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.LUMO_ERROR);
               amountCounter.setValue(1);
           }
           else if(e.getValue() >100){
               commonComponents.showNotification("Cannot make product quantity more than 100 ",3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.LUMO_ERROR);
               amountCounter.setValue(1);
           }

           else{
               for(var s : selectedOrder.getProductsData()){
                   if(s.getId().equals(id)){
                       s.setAmountOfProduct(e.getValue().longValue());
                   }
               }
           }

           double newCost = e.getValue() * cost;

           costOfProducts.setText(String.format("%.2f %s",newCost,"Eur"));



        });



        HorizontalLayout secondHolder = new HorizontalLayout();
        secondHolder.setAlignItems(FlexComponent.Alignment.CENTER);
        secondHolder.add(
                costOfProducts,
                button);

        h.add(
                name,
                amountCounter,
                secondHolder
        );

        return h;

    }

    public  VerticalLayout timeline(LocalDateTime created, LocalDateTime dueDate){

        VerticalLayout v = new VerticalLayout();
        v.addClassName("island");
        v.setWidthFull();

        v.add(
                commonComponents.spanCrafter("Timeline","activityFeed-name")
        );

        HorizontalLayout h = new HorizontalLayout();
        h.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        h.setWidthFull();


        VerticalLayout orderPlaced =new VerticalLayout();
        orderPlaced.setWidthFull();

        orderPlaced.add(
                commonComponents.spanCrafter("Order Placed","stat-title"),
                commonComponents.spanCrafter(common.dateFormatterWithFormat(created,"MMMM d, yyyy ● h:mma"),"stat-title")

        );


        VerticalLayout orderDue =new VerticalLayout();
        orderDue.setWidthFull();


        dueDateForChange = commonComponents.spanCrafter(common.dateFormatterWithFormat(dueDate,"MMMM d, yyyy ● h:mma"),"stat-title");
        Button editDate = commonComponents.buttonThemeAndIconNoNavigate("Edit", ButtonVariant.LUMO_ICON, VaadinIcon.PENCIL,"Blue");

        if(selectedOrder.getOrderStatus().equals(OrderStatus.Finished) || selectedOrder.getOrderStatus().equals(OrderStatus.LACK_OF_SUPPLY)){
            editDate.setEnabled(false);
        }

        editDate.addClickListener(e->{
            showEditDateDialog();
        });

        orderDue.add(
                commonComponents.spanCrafter("Due Date","stat-title"),
                dueDateForChange,
                editDate

        );



        h.add(
                orderPlaced,
                orderDue
        );

        v.add(h);



        return  v;
    }


    public Dialog showEditDateDialog(){

        Dialog dialog = new Dialog("Change Due Date");


        VerticalLayout v = new VerticalLayout();
        v.setWidthFull();

        DateTimePicker datePicker = new DateTimePicker("Select date");
        datePicker.setValue(selectedOrder.getEstimatedDueDate());



        Button button = new Button("Change");
        button.addClickListener(e->{
            LocalDateTime newDate = datePicker.getValue();
            dueDateForChange.setText(common.dateFormatterWithFormat(newDate,"MMMM d, yyyy ● h:mma"));
            selectedOrder.setEstimatedDueDate(newDate);
            dialog.close();
        });

        v.add(
                datePicker,
                button
        );

        dialog.add(
                v
        );


        dialog.open();

        return  dialog;

    }












    public VerticalLayout noteCrafter(String text){

        VerticalLayout v = new VerticalLayout();
        v.setWidthFull();
        v.addClassName("island");


        TextArea note = new TextArea();
        note.setPlaceholder("Add special instructions or notes...");
        note.setWidthFull();
        note.setMinHeight("100px");

        if(text != null) {
            note.setValue(text);
        }
        if(selectedOrder.getOrderStatus().equals(OrderStatus.Finished) || selectedOrder.getOrderStatus().equals(OrderStatus.LACK_OF_SUPPLY)){
            note.setReadOnly(true);
        }
        note.addValueChangeListener(e->{
           selectedOrder.setOrderNote(note.getValue());


        });


        v.add(
                commonComponents.doubleValueRow(
                        commonComponents.spanCrafter("Add note","activityFeed-name")
                        ,commonComponents.spanCrafter("(Optional)","stat-title")),
                note
        );



        return v;
    }


    public HorizontalLayout actionButtons(){

        HorizontalLayout h = new HorizontalLayout();

        h.setWidthFull();
        h.addClassName("layout-flex");

        h.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

         pending = commonComponents.buttonThemeAndIconNoNavigate("Mark as Pending", ButtonVariant.LUMO_ICON, VaadinIcon.CLOCK,"Blue");

        pending.addClickListener(e->{
           selectedOrder.setOrderStatus(OrderStatus.Pending);
           commonComponents.showNotification("Order was set to Pending",3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.LUMO_SUCCESS);
            changeStatusDisplay(OrderStatus.Pending);
        });

         inProgress = commonComponents.buttonThemeAndIconNoNavigate("Mark as In Progress", ButtonVariant.LUMO_PRIMARY, VaadinIcon.HOURGLASS_START,"White");

        inProgress.addClickListener(e->{
            selectedOrder.setOrderStatus(OrderStatus.In_Progress);
            commonComponents.showNotification("Order was set to In Progress",3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.LUMO_SUCCESS);
            changeStatusDisplay(OrderStatus.In_Progress);
        });

         cancelled = commonComponents.buttonThemeAndIconNoNavigate("Mark as Cancelled", ButtonVariant.LUMO_ERROR, VaadinIcon.CLOSE,"red");

        cancelled.addClickListener(e->{
            selectedOrder.setOrderStatus(OrderStatus.CANCELLED);
            commonComponents.showNotification("Order was set to Cancelled",3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.LUMO_SUCCESS);
            changeStatusDisplay(OrderStatus.CANCELLED);
        });


         finished = commonComponents.buttonThemeAndIconNoNavigate("Mark as Finished", ButtonVariant.LUMO_SUCCESS, VaadinIcon.CHECK,"green");

        finished.addClickListener(e->{
            selectedOrder.setOrderStatus(OrderStatus.Finished);
            commonComponents.showNotification("Order was set to Finished",3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.LUMO_SUCCESS);
            changeStatusDisplay(OrderStatus.Finished);
        });




        h.add(
                pending,
                inProgress,
                cancelled,
                finished
        );


        return h;
    }


    public HorizontalLayout orderStatusButtons(){

        HorizontalLayout h = new HorizontalLayout();
        h.setJustifyContentMode(FlexComponent.JustifyContentMode.EVENLY);
        h.setWidthFull();
        h.addClassName("layout-flex");

        payStatusComboBox.setItems(Arrays.stream(PayStatus.values()).filter(e-> e!= PayStatus.ALL).toList());


        payMethodComboBox.setItems(Arrays.stream(PayMethod.values()).filter(e-> e != PayMethod.ALL).toList());

        payStatusComboBox.addValueChangeListener(e->{

            if(e.isFromClient()) {
                selectedOrder.setPayStatus(e.getValue());
                commonComponents.showNotification("Order was set as " + e.getValue(), 3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.LUMO_SUCCESS);
            }
        });

        payMethodComboBox.addValueChangeListener(e->{

            if(e.isFromClient()) {
                selectedOrder.setPayMethod(e.getValue());
                commonComponents.showNotification("Order was set as " + e.getValue(), 3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.LUMO_SUCCESS);
            }
        });


        h.add(
                payStatusComboBox,
                payMethodComboBox
        );


        return h;
    }

    public void changeStatusDisplay(OrderStatus orderStatus){

        status.setText(orderStatus.getDisplayName());

        status.removeClassName("status-in-progress");
        status.removeClassName("status-pending");
        status.removeClassName("status-finished");
        status.removeClassName("status-cancelled");
        status.removeClassName("status-none");

        switch (selectedOrder.getOrderStatus()) {
            case In_Progress -> status.addClassName("status-in-progress");
            case Pending -> status.addClassName("status-pending");
            case Finished -> status.addClassName("status-finished");
            case CANCELLED -> status.addClassName("status-cancelled");
            case LACK_OF_SUPPLY -> status.addClassName("status-lack-of-supply");
        }
    }


    public void hideRightSide() {
        rightSide.addClassName("removeLeftSide");
        rightSide.removeClassName("addLeftSide");
    }


    public void binder(){
        binder.forField(payStatusComboBox)
                .asRequired("Pay status is required")
                .bind(v -> null, (v, value) -> {});

        binder.forField(payMethodComboBox)
                .asRequired("Pay Method is required")
                .bind(v -> null, (v, value) -> {});

        binder.forField(address)
                .asRequired("Address is required")
                .bind(v -> null, (v, value) -> {});




    }

}
