package com.example.demo.Entity.ProductJoin;

import com.example.demo.Entity.Product;
import com.example.demo.Entity.User;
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
public class UserFavoriteProducts {

    private Long id;
    private User user;
    private Long product;
    private LocalDateTime whiteListedAt;




}
