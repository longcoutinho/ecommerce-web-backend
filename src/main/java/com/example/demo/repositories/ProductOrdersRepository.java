package com.example.demo.repositories;

import com.example.demo.dtos.RequestAllOrder;
import com.example.demo.services.tables.ResponseAllOrder;

public interface ProductOrdersRepository {
    ResponseAllOrder getListOrder(RequestAllOrder request);
}
