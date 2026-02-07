package com.example.demo.repositories.tables.entities;

import com.example.demo.controllers.product.CreateProductOrder;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "PRODUCT_ORDERS")
public class ProductOrdersEntity implements Serializable {
    @Id
    @Column(name = "ID")
    String id;

    @Column(name = "REQUEST")
    String request;

    @Column(name = "price")
    float price;

    @Column(name = "STATUS")
    Long status;

    @Column(name = "CREATE_DATE")
    Date create_date;

    @Column(name = "CREATE_USER")
    String create_user;

    @Column(name = "address")
    String address;

    @Column(name = "phone_number")
    String phone_number;

    @Column(name = "categories_id")
    Long categories_id;

    public ProductOrdersEntity(CreateProductOrder rq) {
        this.id = String.valueOf(UUID.randomUUID());
        this.request = rq.getProductCategoriesList().toString();
        this.status = 0L;
        this.create_date = new Date(System.currentTimeMillis());
        this.create_user = rq.getUsername();
        this.address = rq.getAddress();
        this.phone_number = rq.getPhoneNumber();
        this.categories_id = rq.getProductCategoriesList().get(0);
    }
}
