package com.example.demo.Entity;

import com.example.demo.Entity.ProductJoin.ProductFinishSteps;
import com.example.demo.Entity.ProductJoin.ProductMaterials;
import com.example.demo.Enums.MaterialType;
import com.example.demo.Enums.Stock;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomProduct {

    private Long id;

    private String uuid;
    private String color;

    private MaterialType materialType;

    private String productName;
    private String productDescription;
    private String notes;
    private Double width;
    private Double height;
    private Double depth;

    private Double price;

    private Stock stock;
    private Long stockQuantity;
    private Long lowStockThreshold;


    private List<ProductImageData> images = new ArrayList<>();

    private List<ProductMaterials> materials = new ArrayList<>();

    private List<ProductFinishSteps> productFinishSteps = new ArrayList<>();

    private User user;

    private LocalDateTime created;

}
