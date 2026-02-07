package com.example.demo.controllers;

import com.example.demo.repositories.tables.entities.UserEntity;
import lombok.Data;

@Data
public class RequestTopUp {
    float amount;
    UserEntity userInfo;
    String ip_address;
    String paymentMethodCode;
    String topUpId;
}
