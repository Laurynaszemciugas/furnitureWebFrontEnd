package com.example.demo.Pages.Orders.OrderAdd.Components;

import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Entity.OrderJoin.OrderProducts;
import com.example.demo.Entity.Orders;
import com.example.demo.Entity.Product;
import com.example.demo.DTOS.Orders.OrderAddProducts;
import com.example.demo.Entity.ProductMultiple;
import com.example.demo.Enums.OrderStatus;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Setter
public class OrderGridProductRemoveAdd {


    CommonComponents commonComponents;
    Common common;



    public OrderGridProductRemoveAdd(CommonComponents commonComponents, Common common) {
        this.commonComponents = commonComponents;
        this.common = common;
    }













}
