package com.example.demo.repositories.tables.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@Entity
@Table(name = "PAYMENT_METHOD")
public class PaymentMethodEntity implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    Long id;

    @Column(name = "NAME")
    String name;

    @Column(name = "IMAGE")
    String image;

    @Column(name="IS_ACTIVE")
    int isActive;

    @Column(name="CODE")
    String code;

    @Column(name="CURRENCY")
    String currency;

    @Column(name="RATIO")
    float ratio;
}
