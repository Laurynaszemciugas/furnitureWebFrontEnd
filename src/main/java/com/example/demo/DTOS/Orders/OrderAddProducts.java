package com.example.demo.DTOS.Orders;

import com.example.demo.Entity.ExtraDetails;
import com.example.demo.Entity.ProductImageData;
import com.example.demo.Entity.ProductJoin.ProductFinishSteps;
import com.example.demo.Entity.ProductJoin.ProductMaterials;
import com.example.demo.Entity.User;
import com.example.demo.Enums.Category;
import com.example.demo.Enums.MaterialType;
import com.example.demo.Enums.Stock;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OrderAddProducts {

    private Long id;
    private Long multiId;
    private String uuid;
    @ToString.Exclude
    private String mainImage;
    private String productName;
    private String sku;
    private Category category;
    private Long stockQuantity;
    private Long lowStockThreshold;
    private Stock stock;
    private Double price;
    private Long amountSelected;
    private String color = null;
    private Boolean variant = false;
    private double discount;

    private Boolean customProduct = false;
    private String notes;
    private MaterialType materialType;
    private Double height;
    private Double width;
    private Double depth;
    private String productDescription;


    private List<ProductImageData> images = new ArrayList<>();

    private List<ProductMaterials> materials = new ArrayList<>();

    private List<ProductFinishSteps> productFinishSteps = new ArrayList<>();






}
