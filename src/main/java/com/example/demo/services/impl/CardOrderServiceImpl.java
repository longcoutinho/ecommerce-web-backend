package com.example.demo.services.impl;

import com.example.demo.dtos.CardOrderResponse;
import com.example.demo.dtos.RequestAllOrder;
import com.example.demo.repositories.CardOrderRepository;
import com.example.demo.services.CardOrderService;
import com.example.demo.services.tables.ResponseAllOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CardOrderServiceImpl implements CardOrderService {
    @Autowired
    CardOrderRepository cardOrderRepository;

    @Override
    public ResponseAllOrder getListOrder(RequestAllOrder request) {
        return cardOrderRepository.getListOrder(request);
    }
}
