package com.example.demo.DTOS;

import com.example.demo.Enums.Category;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RelatedProducts {


    private Long id;
    private String productName;
    private Category productCategory;
    private Long amountUsed;
    private String imageUrl;



    private boolean custom;
    private boolean multiVariant;



}
