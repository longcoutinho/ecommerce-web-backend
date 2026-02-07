package com.example.demo.services.tables;

import com.example.demo.controllers.RequestTopUp;
import com.example.demo.dtos.card.CardOrderDTO;
import com.example.demo.services.payment.PayOSService;
import com.example.demo.services.payment.StripeService;
import com.example.demo.services.payment.YookassaService;
import com.stripe.exception.StripeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.repositories.tables.PaymentRepositoryJPA;
import com.example.demo.repositories.tables.entities.PaymentEntity;
import com.example.demo.repositories.tables.entities.UserEntity;
import com.example.demo.utils.constants.Constants;
import com.example.demo.utils.enums.ErrorApp;
import com.example.demo.utils.exception.CustomException;

import java.util.List;

@Service
public class PaymentServiceJPA {
    @Autowired
    PaymentRepositoryJPA paymentRepositoryJPA;

    @Autowired
    PaymentMethodServiceJPA paymentMethodServiceJPA;

    @Autowired
    UserServiceJPA userServiceJPA;

    @Autowired
    StripeService stripeService;

    @Autowired
    YookassaService yookassaService;

    @Autowired
    PayOSService payOSService;

    public PaymentEntity create(PaymentEntity paymentEntity, List<CardOrderDTO> cardInfo) throws StripeException {
        switch (Constants.PaymentMethod.valueOf(paymentEntity.getMethod())) {
            case EP:
                return createEpointPayment(paymentEntity);
            case STP:
                return createStripePayment(paymentEntity, cardInfo);
            case YKS:
                return createYookassaPayment(paymentEntity, cardInfo);
            case QB:
                return createQRBankingPayment(paymentEntity, cardInfo);
            default:
                return null;
        }
    }

    public PaymentEntity createTopUp(PaymentEntity paymentEntity, RequestTopUp requestTopUp) throws StripeException {
        switch (Constants.PaymentMethod.valueOf(paymentEntity.getMethod())) {
            case STP:
                return stripeService.createPaymentTopUp(paymentEntity, requestTopUp);
//            case YKS:
//                return createYookassaPayment(paymentEntity, cardInfo);
            case QB:
                return payOSService.createPaymentTopUp(paymentEntity, requestTopUp);
            default:
                return null;
        }
    }

    private PaymentEntity createQRBankingPayment(PaymentEntity paymentEntity, List<CardOrderDTO> cardInfo) {
        paymentEntity = paymentRepositoryJPA.save(paymentEntity);
        PaymentEntity paymentEntity1 = payOSService.createPayment(paymentEntity, cardInfo);
        paymentRepositoryJPA.save(paymentEntity1);
        return paymentEntity1;
    }

    private PaymentEntity createYookassaPayment(PaymentEntity paymentEntity, List<CardOrderDTO> cardInfo) throws StripeException {
        PaymentEntity paymentEntity1 = yookassaService.createPayment(paymentEntity, cardInfo);
        paymentRepositoryJPA.save(paymentEntity1);
        return paymentEntity1;
    }

    private PaymentEntity createStripePayment(PaymentEntity paymentEntity, List<CardOrderDTO> cardInfo) throws StripeException {
        PaymentEntity paymentEntity1 = stripeService.createPayment(paymentEntity, cardInfo);
        paymentRepositoryJPA.save(paymentEntity1);
        return paymentEntity1;
    }

    private PaymentEntity createEpointPayment(PaymentEntity paymentEntity) {
        UserEntity user = (UserEntity) userServiceJPA.findByUsername(paymentEntity.getCreateUser());
        userServiceJPA.changeBalance(user, -(long)paymentEntity.getPrice(), 1L);
        paymentEntity.setStatus(PaymentEntity.Status.SUCCESS.name());
        paymentRepositoryJPA.save(paymentEntity);
        return paymentEntity;
    }

    public PaymentEntity findById(Long paymentId) {
        // TODO Auto-generated method stub
        return paymentRepositoryJPA.findById(paymentId).get();
    }

    public PaymentEntity findByOrderId(String orderId) {
        return paymentRepositoryJPA.findByOrderId(orderId);
    }

    public PaymentEntity save(PaymentEntity payment) {
        return paymentRepositoryJPA.save(payment);
    }
}
