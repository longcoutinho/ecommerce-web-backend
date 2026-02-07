package com.example.demo.services;

import com.example.demo.dtos.CardOrderResponse;
import com.example.demo.dtos.RequestAllOrder;
import com.example.demo.services.tables.ResponseAllOrder;
import org.springframework.stereotype.Service;

import java.util.List;

public interface CardOrderService {
    ResponseAllOrder getListOrder(RequestAllOrder request);
}
