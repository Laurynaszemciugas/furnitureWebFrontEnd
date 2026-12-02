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

    Consumer<Double> totalValue;

    public OrderGridProductRemoveAdd(CommonComponents commonComponents, Common common) {
        this.commonComponents = commonComponents;
        this.common = common;
    }

    public void assembleGrid(Grid<OrderAddProducts> orderItems, List<OrderAddProducts> selectedProducts, Orders orders){


        orderItems.addComponentColumn(e->{

            Image image = commonComponents.imageCrafter(e.getMainImage() == null ? "No_picture.png" : e.getMainImage() ,"80px","80px","15px");

            Span productName = commonComponents.spanCrafterWordNoHide(e.getProductName() == null ? "None" : e.getProductName(),"stat-example");
            Span productSku = commonComponents.spanCrafterWordNoHide(e.getSku() == null ? "None" : e.getSku(),"stat-title");






            VerticalLayout nameHolder = new VerticalLayout();
            nameHolder.add(
                    productName,
                    productSku

            );

            if(e.getColor() != null){
                VerticalLayout circle = new VerticalLayout();
                circle.setWidth("25px");
                circle.setHeight("25px");
                circle.getStyle().setBorderRadius("50%");
                circle.getStyle().setBackgroundColor(e.getColor());

                nameHolder.add(
                        circle
                );
            }

            HorizontalLayout productHolder = new HorizontalLayout();
            productHolder.setAlignItems(FlexComponent.Alignment.CENTER);
            productHolder.add(
                    image,
                    nameHolder
            );



            return  productHolder;
        }).setAutoWidth(true).setHeader("Product");


//        orderItems.addComponentColumn(e->{
//
//
//
//            Span productCategory = commonComponents.spanCrafterWordNoHide(e.getCategory() == null ? "None" : e.getCategory().toString(),"stat-title");
//
//            return  productCategory;
//        }).setAutoWidth(true).setHeader("Category");

        orderItems.addComponentColumn(e->{

            Span stockQuantity = commonComponents.spanCrafterWordNoHide(e.getStockQuantity() == null ? "None" : String.format("%s %d","In stock:",e.getStockQuantity()),"stat-title");
            Span lowStockThreshold = commonComponents.spanCrafterWordNoHide(e.getLowStockThreshold() == null ? "None" : String.format("%s %d","Threshold:",e.getLowStockThreshold()),"stat-title");

            VerticalLayout stockLevel = new VerticalLayout();
            stockLevel.add(
                    stockQuantity,
                    lowStockThreshold
            );

            return  stockLevel;
        }).setAutoWidth(true).setHeader("Stock levels");

        orderItems.addComponentColumn(e->{

            Span productPrice = commonComponents.spanCrafterWordNoHide(e.getPrice() == null ? "None" : String.format("%.2f %s",e.getPrice(),"Eur"),"stat-example");

            return  productPrice;
        }).setAutoWidth(true).setHeader("Price");

        orderItems.addComponentColumn(e->{

            IntegerField quantity = new IntegerField();
            quantity.setStep(1);
            quantity.setMin(1);
            quantity.setMax(100);
            quantity.setValue(e.getAmountSelected() == null ? 1: e.getAmountSelected().intValue());
            quantity.setStepButtonsVisible(true);



            OrderStatus status = orders.getOrderStatus();

            if (status == OrderStatus.Finished
                    || status == OrderStatus.LACK_OF_SUPPLY) {
                quantity.setEnabled(false);
                quantity.addClassName("no-gray-disabled");
            }

            quantity.addValueChangeListener(ee->{

                if(ee.isFromClient()) {
                    e.setAmountSelected(Long.valueOf(String.valueOf(ee.getValue())));
                    updateGrid(orderItems, selectedProducts);
                    calculateTotal(selectedProducts);

                    if (orders.getProductsData() != null) {
                        orders.getProductsData().clear();
                    }
                    List<OrderProducts> orderProducts = new ArrayList<>();
                    for (var s : selectedProducts) {

                        Product product = new Product();
                        ProductMultiple productMultiple = new ProductMultiple();
                        productMultiple.setId(s.getId());
                        product.setId(s.getId());
                        OrderProducts orderProducts1 = new OrderProducts();
                        orderProducts1.setAmountOfProduct(s.getAmountSelected());
                        if(s.getVariant()){
                            orderProducts1.setProduct(null);
                            orderProducts1.setProductMultiple(productMultiple);
                        }
                        else{
                            orderProducts1.setProduct(product);
                            orderProducts1.setProductMultiple(null);
                        }

                        orderProducts.add(orderProducts1);
                    }
                    orders.setProductsData(orderProducts);
                }
            });

            return  quantity;
        }).setAutoWidth(true).setHeader("Quantity");




        orderItems.addComponentColumn(e->{
            calculateTotal(selectedProducts);
            Button button = new Button("", VaadinIcon.TRASH.create());

            button.addClickListener(ee->{
                selectedProducts.removeIf(item-> item.getUuid().equals(e.getUuid()));
                updateGrid(orderItems, selectedProducts);
                calculateTotal(selectedProducts);

                if(orders.getProductsData() != null) {
                    orders.getProductsData().clear();
                }
                List<OrderProducts> orderProducts = new ArrayList<>();
                for(var s : selectedProducts){
                    Product product = new Product();
                    ProductMultiple productMultiple = new ProductMultiple();


                    if(s.getVariant() == true){
                        productMultiple.setId(s.getId());
                        productMultiple.setUuid(s.getUuid());
                        product = null;
                    }
                    else{
                        product.setId(s.getId());
                        product.setUuid(s.getUuid());
                        productMultiple = null;
                    }




                    OrderProducts orderProducts1 = new OrderProducts();
                    orderProducts1.setAmountOfProduct(s.getAmountSelected());
                    orderProducts1.setProduct(product);
                    orderProducts1.setProductMultiple(productMultiple);
                    orderProducts.add(orderProducts1);
                }
                orders.setProductsData(orderProducts);

            });

            OrderStatus status = orders.getOrderStatus();
            if (status == OrderStatus.Finished
                    || status == OrderStatus.LACK_OF_SUPPLY) {
                button.setEnabled(false);
            }


            return  button;
        }).setAutoWidth(true).setHeader("Actions");






    }




    public void updateGrid(Grid<OrderAddProducts> orderItems, List<OrderAddProducts> selectedProducts){
        orderItems.setItems(selectedProducts);
    }

    public void calculateTotal(List<OrderAddProducts> selectedProducts){
        Double total = 0.0;
        for(var s : selectedProducts){
            Long taken = s.getAmountSelected() == null ? 0 : s.getAmountSelected();
            total+= s.getPrice()* taken;
        }
        totalValue.accept(total);


    }






}
