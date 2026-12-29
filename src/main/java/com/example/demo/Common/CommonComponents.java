package com.example.demo.Common;

import com.example.demo.Common.Logic.SessionCrafter;
import com.example.demo.DTOS.BreadCrums.BreadCrumsDto;
import com.example.demo.Pages.ClientPages.ClientProducts;
import com.example.demo.Pages.Login.LoginPage;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import lombok.Setter;
import org.springframework.stereotype.Service;

import java.util.function.Consumer;

@Service
@Setter
public class CommonComponents {


    SessionCrafter sessionCrafter;

    Consumer<Integer> pageSelectorConsumer;


    public CommonComponents() {
        this.sessionCrafter = new SessionCrafter();
    }

    // components like icons images buttonns spans ect



    public void dialogCloseButton(Dialog dialog){

        Button closeButton = new Button("Close");
        closeButton.addThemeVariants(ButtonVariant.PRIMARY);

        closeButton.addClickListener(e->{
           dialog.close();
        });

        dialog.getFooter().add(closeButton);

    }

    public Hr lineCrafter(String width){
        Hr hr = new Hr();
        hr.setWidth(width);

        return hr;
    }

    public Image imageCrafter(String imageUrl, String width, String height, String borderRadius){
        String src = "" ;
        if(imageUrl !=null){
            src = imageUrl;
        }
        else{
            src = "No_picture.png";
;        }
        Image image = new Image(src, "image error");
        image.setWidth(width);
        image.setHeight(height);
        image.getStyle().set("border-radius",borderRadius);
        return image;
    }

    public Div spaceFiller(){
        Div spacer = new Div();
        spacer.getStyle().set("flex-grow", "1");

        return spacer;
    }



    public TextField textFieldCrafter(String placeHolder, String topText, VaadinIcon icon){

        TextField textField = new TextField(topText);
        textField.setPlaceholder(placeHolder);
        textField.setPrefixComponent(icon.create());

        return  textField;

    }


    public Icon iconCrafter(VaadinIcon chosenIcon, String size, String color){

        Icon icon = chosenIcon.create();
        icon.setSize(size);
        icon.setColor(color);

        return icon;

    }

    public Span spanCrafter(String text, String addClassName){
        Span span = new Span(text);
        span.addClassName(addClassName);
        span.getStyle()
                .set("white-space", "nowrap")
                .set("overflow", "hidden")
                .set("text-overflow", "ellipsis")
                .set("display", "block")
                .set("max-width", "100%");
        return span;
    }

    public Span spanCrafterWordNoHide(String text, String addClassName){
        Span span = new Span(text);
        span.addClassName(addClassName);

        span.getStyle()
                .set("white-space", "normal")
                .set("word-break", "break-word")
                .set("display", "block")
                .set("max-width", "100%");

        return span;
    }

    public Button buttonThemeAndIcon(String text, String navigate , ButtonVariant buttonVariant, VaadinIcon icon, String iconColor){
        Button button = new Button(text);
        button.addClickListener(e->{
           if(navigate !=null){
               UI.getCurrent().navigate(navigate);
           }
        });
        button.addThemeVariants(buttonVariant);
        button.setIcon(iconCrafter(icon,"25px",iconColor));

        return button;
    }

    public Button buttonThemeAndIconNoNavigate(String text , ButtonVariant buttonVariant, VaadinIcon icon, String iconColor){
        Button button = new Button(text);
        button.addThemeVariants(buttonVariant);
        button.setIcon(iconCrafter(icon,"25px",iconColor));

        return button;
    }

    public Button normalThemeButton(String text, String navigate , ButtonVariant buttonVariant){
        Button button = new Button(text, e-> UI.getCurrent().navigate(navigate));
        button.addThemeVariants(buttonVariant);

        return button;
    }

    public Button normalThemeButtonNoNavigate(String text , ButtonVariant buttonVariant){
        Button button = new Button(text);
        button.addThemeVariants(buttonVariant);

        return button;
    }

    public Button normalButtonNoNavigate(String text , String addclass){
        Button button = new Button(text);
        button.addClassName(addclass);

        return button;
    }

    public Button normalThemeButtonWithSize(String text, String navigate , ButtonVariant buttonVariant, String width, String height){
        Button button = new Button(text, e-> UI.getCurrent().navigate(navigate));
        button.addThemeVariants(buttonVariant);


        button.setWidth(width);
        button.setHeight(height);

        return button;
    }

    public Button normalButtons(String navigate, String text, VaadinIcon icon){
        Button button = new Button(text);
        button.addClassName("clean-btn");
        button.setIcon(iconCrafter(icon,"30px","white"));

        button.addClickListener(e->{
            sessionCrafter.createSession("lastSeen",navigate);
            UI.getCurrent().navigate(navigate);
        });



        return button;

    }

    public Button smallIconButtons(String navigate, VaadinIcon icon, String color){
        Button button = new Button();
        button.addClassName("clean-btn");

        button.addClickListener(e->{
            UI.getCurrent().navigate(navigate);
        });

        button.setIcon(iconCrafter(icon,"40px",color));
        return button;

    }

    public Button smallIconButtonsNoNavigate(VaadinIcon icon, String color){
        Button button = new Button();
        button.getStyle().set("background-color","transparent");
        button.setIcon(iconCrafter(icon,"40px",color));
        return button;

    }

    public Button smallIconButtonsNoNavigateCustomSize(
            VaadinIcon icon,
            String color,
            String customSize
    ) {
        Button button = new Button(iconCrafter(icon, customSize, customSize));

        button.getStyle()
                .set("padding", "2px")
                .set("min-width", "20px")
                .set("width", "20px")
                .set("height", "20px");



        button.addThemeVariants(
                ButtonVariant.LUMO_ICON,
                ButtonVariant.LUMO_TERTIARY,
                ButtonVariant.LUMO_SMALL
        );

        return button;
    }

    public HorizontalLayout biefPageExplanation(String title){
        HorizontalLayout explanation = new HorizontalLayout(
                spanCrafterWordNoHide(title,"stat-value")

        );

        return  explanation;
    }





// layouts for components


    public HorizontalLayout doubleValueRow(Component component1, Component component2){
        HorizontalLayout valueRow = new HorizontalLayout(component1, component2);
        valueRow.setAlignItems(FlexComponent.Alignment.BASELINE);
        valueRow.addClassName("stat-row");
        valueRow.getStyle().set("gap", "25px");

        valueRow.setWidthFull();

        return valueRow;
    }

    public HorizontalLayout tripleValueRow(Component component1, Component component2, Component component3){
        HorizontalLayout valueRow = new HorizontalLayout(component1, component2, component3);
        valueRow.setAlignItems(FlexComponent.Alignment.BASELINE);
        valueRow.addClassName("stat-row");

        valueRow.setWidthFull();

        return valueRow;
    }





    // simple no data layout

    public VerticalLayout noDataFound(){

        Image image = new Image("dataNotFound.png","s");
        image.setWidth("150px");
        image.setHeight("200px");

        VerticalLayout emptyView = new VerticalLayout(spanCrafterWordNoHide("No data found","stat-value"),image);
        emptyView.setAlignItems(FlexComponent.Alignment.CENTER);
        emptyView.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        emptyView.setSizeFull();


        return  emptyView;
    }

    public VerticalLayout noDataFoundImproved(String title,String buttonName,String navigateTo){

        Image image = new Image("dataNotFound.png","s");
        image.setWidth("150px");
        image.setHeight("200px");

        Button navigate = buttonThemeAndIcon(buttonName,navigateTo,ButtonVariant.LUMO_PRIMARY,VaadinIcon.PLUS,"white");
        navigate.addThemeVariants(ButtonVariant.PRIMARY);

        if(buttonName == null){
            navigate.setVisible(false);
        }



        VerticalLayout emptyView = new VerticalLayout(spanCrafterWordNoHide(title,"stat-value"),image,navigate);
        emptyView.setAlignItems(FlexComponent.Alignment.CENTER);
        emptyView.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        emptyView.setSizeFull();


        return  emptyView;
    }

    public void showNotification(String text, int duration, Notification.Position position,NotificationVariant variant){
        Notification notification = Notification.show(text);
        notification.setDuration(duration);
        notification.setPosition(position);
        notification.addThemeVariants(variant);

    }

    public void noAccountFound(){
        Notification notification = new Notification();
        notification.setDuration(5000);
        notification.setPosition(Notification.Position.TOP_CENTER);

        Button returnToProducts = new Button("Sign in", VaadinIcon.SIGN_IN.create());
        returnToProducts.addThemeVariants(ButtonVariant.PRIMARY);
        returnToProducts.addClickListener(e->{
           UI.getCurrent().navigate(LoginPage.class);
        });

        HorizontalLayout layout = new HorizontalLayout(
                new Text("This page cannot be accessed without signing in (Please sign in to continue)"), returnToProducts);
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setMinWidth("300px");
        notification.add(layout);

        notification.open();

    }

    public void cartIsEmpty(){
        Notification notification = new Notification();
        notification.setDuration(5000);
        notification.setPosition(Notification.Position.TOP_CENTER);

        Button returnToProducts = new Button("Browse products");
        returnToProducts.addThemeVariants(ButtonVariant.PRIMARY);
        returnToProducts.addClickListener(e->{
            UI.getCurrent().navigate("ClientProducts/All/All");
        });

        HorizontalLayout layout = new HorizontalLayout(
                new Text("Cart is empty this page cannot be accessed"), returnToProducts);
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setMinWidth("300px");
        notification.add(layout);

        notification.open();

    }

    // Page counter

    public Span pageIndicator(int pageChoise, int totalPages){
        Span totalDataAvailable = spanCrafterWordNoHide(String.format("%s %d %s %d", "Page ", pageChoise, "out of ", totalPages),"stat-example");
        totalDataAvailable.getStyle().set("position","absolute").set("right","50px").set("bottom","20px");
        return totalDataAvailable;
    }




    // grid shimmer
    public VerticalLayout shimmer(int size) {

        VerticalLayout table = new VerticalLayout();
        table.setWidthFull();
        table.setPadding(false);
        table.setSpacing(false);

        for (int i = 0; i < size; i++) {
            table.add(shimmerRow());
        }

        return table;
    }

    public HorizontalLayout shimmerRow() {

        HorizontalLayout row = new HorizontalLayout();
        row.addClassName("skeleton-card");
        row.setWidthFull();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);

        row.getStyle().set("max-width", "none");

        Div avatar = new Div();
        avatar.addClassNames("skeleton", "skeleton-avatar");

        VerticalLayout materialColumn = new VerticalLayout();
        materialColumn.setPadding(false);
        materialColumn.setSpacing(false);
        materialColumn.setWidth("260px");

        Div materialName = line("w-70");
        Div materialPrice = line("w-40");

        materialColumn.add(materialName, materialPrice);

        Div type = line("w-10");
        Div description = line("w-10");
        Div status = line("w-5");

        VerticalLayout stockColumn = new VerticalLayout();
        stockColumn.setPadding(false);
        stockColumn.setSpacing(false);
        stockColumn.setWidth("170px");

        Div stockBadge = line("w-70");
        Div currentStock = line("w-85");
        Div minThreshold = line("w-70");

        stockColumn.add(stockBadge, currentStock, minThreshold);

        Div created = line("w-10");

        HorizontalLayout actions = new HorizontalLayout();
        actions.setPadding(false);
        actions.setSpacing(true);

        Div deleteButton = line("w-5");
        Div editButton = line("w-5");

        actions.add(deleteButton, editButton);

        row.add(
                avatar,
                materialColumn,
                type,
                description,
                status,
                stockColumn,
                created,
                actions
        );

        row.expand(materialColumn);

        return row;
    }

    private Div line(String widthClass) {
        Div div = new Div();
        div.addClassNames("skeleton", "skeleton-line", widthClass);
        return div;
    }



    public HorizontalLayout breadCrums(BreadCrumsDto... dto){

        HorizontalLayout h = new HorizontalLayout();
        h.setSpacing(false);

        boolean first = true;

        VaadinIcon icon = VaadinIcon.HOME;

        for(var s : dto){

            if(!first){
                icon = VaadinIcon.ANGLE_RIGHT;
            }

            first = false;



            h.add(breadCrumsItems(s.getName(),s.getNavigateTo(),icon));
        }


        return h;

    }


    public HorizontalLayout breadCrumsItems(String name, String navigateTo, VaadinIcon icon){

        HorizontalLayout h = new HorizontalLayout();
        h.setAlignItems(FlexComponent.Alignment.BASELINE);
        h.setSpacing(false);
        Button button = new Button();
        button.getStyle().set("background-color","transparent");
        button.setText(name);

        button.addClassName("accentText");

        Icon icon1  = icon.create();
        icon1.setSize("20px");
        icon1.addClassName("accentText");

        button.addClickListener(e->{
            if(navigateTo == null){

            }
            else {
                UI.getCurrent().navigate(navigateTo);
            }
        });



        h.add(
                icon1,
                button
        );

        return h;
    }

    public HorizontalLayout paganationExpander(Integer preset){

        HorizontalLayout h = new HorizontalLayout();
        h.getStyle().set("position","absolute").set("bottom","0px").set("right","10px");

        h.setPadding(false);


        ComboBox<Integer> pageSize = new ComboBox<>();
        pageSize.setWidth("100px");
        pageSize.setItems(5,10,20,30);

        pageSize.setValue(preset);

        pageSize.addValueChangeListener(e->{
           pageSelectorConsumer.accept(e.getValue());
        });

        h.add(pageSize);




        return h;
    }



    public VerticalLayout itemInsideTheBox(VaadinIcon icon, String color, String backgroundColor){

        VerticalLayout iconHolder = new VerticalLayout();
        iconHolder.setHeight("60px");
        iconHolder.setWidth("70px");
        iconHolder.getStyle().setBorderRadius("20px");
        iconHolder.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        iconHolder.setAlignItems(FlexComponent.Alignment.CENTER);

        iconHolder.getStyle().set("background-color",backgroundColor);
        iconHolder.add(iconCrafter(icon,"30px",color));


        return iconHolder;

    }


    public VerticalLayout descriptionCrafter(String mainName, String desc){

        VerticalLayout firstLayer = new VerticalLayout();
        firstLayer.setPadding(false);
        firstLayer.setSpacing(false);
        firstLayer.add(
                spanCrafter(mainName,"activityFeed-name"),
                spanCrafter(desc,"stat-description")
        );


        return firstLayer;

    }


    public HorizontalLayout miniStatOfQuick(VaadinIcon icon,String name, Object value, String lilDesc){

        HorizontalLayout h = new HorizontalLayout();
        h.setAlignItems(FlexComponent.Alignment.CENTER);
        h.addClassName("island");

        h.getStyle().set("flex", "1 1 202px");
        h.getStyle().set("max-width", "500px");
        h.getStyle().set("min-width", "202px");

        VerticalLayout v = new VerticalLayout();
        v.setSpacing(false);

        v.add(
                spanCrafterWordNoHide(name,"stat-description"),
                spanCrafterWordNoHide(value.toString(),"stat-example"),
                spanCrafterWordNoHide(lilDesc,"stat-description")
        );

        h.add(
                itemInsideTheBox(icon,"Blue","rgba(59, 130, 246, 0.18)"),
                v
        );


        return h;
    }





}
