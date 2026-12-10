package com.example.demo.FilterDTO.Client;

import com.example.demo.Enums.Category;
import com.example.demo.Enums.FilterItemsRules;
import com.example.demo.Enums.Stock;
import lombok.*;

import java.util.Collections;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ClientProductsFilter {

    private String prompt = "All";  // Searches names descriptions and the extra detail like width height depth
    private List<String> categories = Collections.singletonList(Category.All.name());
    private Double priceFrom = 0.0;
    private Double priceTo = 10000.0;
    private List<String> materials = Collections.singletonList("All");
    private String color = "All"; // searches according to color in the product
    private String stocks = Stock.ALL.toString();
    private Boolean discount = null;
    private String stars = "All";
    private int page = 0;
    private int pageCount = 20;
    private FilterItemsRules filterItemsRules = FilterItemsRules.MOST_POPULAR;

}
