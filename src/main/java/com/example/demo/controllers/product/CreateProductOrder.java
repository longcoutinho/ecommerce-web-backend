package com.example.demo.controllers.product;

import lombok.Data;

import java.util.List;

@Data
public class CreateProductOrder {
    List<Long> productCategoriesList;
    String address;
    String phoneNumber;
    String username;
}
