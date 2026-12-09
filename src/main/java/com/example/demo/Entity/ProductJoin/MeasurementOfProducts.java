package com.example.demo.Entity.ProductJoin;

import com.example.demo.Entity.Product;
import com.example.demo.Entity.ProductMultiple;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MeasurementOfProducts {

    private Long id;

    private Double length;
    private Double height;
    private Double depth;
    private Long unit;

    private Double price;

    private Product product;

    private ProductMultiple productMultiple;



    private LocalDateTime created;


}
