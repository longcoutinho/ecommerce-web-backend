package com.example.demo.controllers;

import com.example.demo.dtos.RequestCardInfoDTO;
import com.example.demo.repositories.tables.entities.PaymentEntity;
import com.example.demo.services.payment.StripeService;
import com.example.demo.services.shopcard.AppotaPayService;
import com.example.demo.services.tables.CardOrderServiceJPA;
import com.stripe.exception.StripeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;

@RestController
@RequestMapping(value = "/test")
public class TestController {
    @Autowired
    AppotaPayService appotaPayService;

    @Autowired
    StripeService stripeService;

    @Autowired
    CardOrderServiceJPA cardOrderServiceJPA;

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> test(@PathVariable String id) throws Exception {
        return new ResponseEntity<>(cardOrderServiceJPA.getInfo(new RequestCardInfoDTO("ce110d61-456a-47aa-9f49-76b154f8ea47"), "longhvh"), HttpStatus.OK);
    }

    @GetMapping(value = "/stripe", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> stripetest() throws StripeException {
        PaymentEntity paymentEntity = new PaymentEntity();
        paymentEntity.setPrice(20000L);
//        System.out.println(stripeService.createPayment(paymentEntity));
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
