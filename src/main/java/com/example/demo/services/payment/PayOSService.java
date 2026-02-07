package com.example.demo.services.payment;

import com.example.demo.controllers.RequestTopUp;
import com.example.demo.dtos.card.CardOrderDTO;
import com.example.demo.repositories.tables.entities.CardEntity;
import com.example.demo.repositories.tables.entities.CardItemEntity;
import com.example.demo.repositories.tables.entities.PaymentEntity;
import com.example.demo.services.tables.CardServiceJPA;
import com.example.demo.services.tables.item.CardItemServiceJPA;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.stripe.model.checkout.Session;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.payos.PayOS;
import vn.payos.type.CheckoutResponseData;
import vn.payos.type.ItemData;
import vn.payos.type.PaymentData;
import vn.payos.type.PaymentLinkData;

import java.util.Date;
import java.util.List;

@Service
public class PayOSService {
    @Autowired
    CardItemServiceJPA cardItemServiceJPA;

    @Autowired
    CardServiceJPA cardServiceJPA;

    private final PayOS payOS;

    public PayOSService(PayOS payOS) {
        this.payOS = payOS;
    }

    public PaymentEntity createPayment(PaymentEntity paymentEntity, List<CardOrderDTO> cardInfo) {
        try {
            CardItemEntity cardItemEntity = cardItemServiceJPA.findById(cardInfo.get(0).getCardId());
            CardEntity cardEntity = cardServiceJPA.findById(cardItemEntity.getCardId());
            final String productName = cardEntity.getName() + " " + cardItemEntity.getName();
            final String description = "Thanh toan don hang";
//            final String returnUrl = "http://localhost:3000/history/" + paymentEntity.getOrderId();
//            final String cancelUrl = "http://localhost:3000/history/" + paymentEntity.getOrderId();

            final String returnUrl = "https://elitagame.com/history/" + paymentEntity.getOrderId();
            final String cancelUrl = "https://elitagame.com/history/" + paymentEntity.getOrderId();
            final int price = (int) paymentEntity.getPrice();
//            int price = 2000;
            // Gen order code
            ItemData item = ItemData.builder().name(productName).quantity(1).price(price).build();
            PaymentData paymentData = PaymentData.builder().orderCode(paymentEntity.getId()).amount(price).description(description)
                    .returnUrl(returnUrl).cancelUrl(cancelUrl).item(item).build();
            CheckoutResponseData data = payOS.createPaymentLink(paymentData);

            String checkoutUrl = data.getCheckoutUrl();
            System.out.println(checkoutUrl);
            paymentEntity.setUrl(checkoutUrl);
            paymentEntity.setOrderExternalId(String.valueOf(data.getOrderCode()));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return paymentEntity;
    }

    public boolean checkPaymentSuccess(PaymentEntity paymentEntity) {
        try {
            // Lấy thông tin giao dịch từ body của request
            String paymentId = paymentEntity.getOrderExternalId();
            PaymentLinkData order = payOS.getPaymentLinkInformation(Long.valueOf(paymentId));
            System.out.println(order);

            return order.getStatus().equals("PAID");
        }
        catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public PaymentEntity createPaymentTopUp(PaymentEntity paymentEntity, RequestTopUp requestTopUp) {
        try {
            final String productName = "TOP UP " + (long)requestTopUp.getAmount() + " EP";
            final String description = "Thanh toan yeu cau nap EP";

            String successUrl = "https://elitagame.com/deposit/" + requestTopUp.getTopUpId();
            String cancelUrl = "https://elitagame.com/deposit/" + requestTopUp.getTopUpId();
            final int price = (int) paymentEntity.getPrice();
            // Gen order code
            ItemData item = ItemData.builder().name(productName).quantity(1).price(price).build();
            PaymentData paymentData = PaymentData.builder().orderCode(paymentEntity.getId()).amount(price).description(description)
                    .returnUrl(successUrl)
                    .cancelUrl(cancelUrl)
                    .item(item).build();
            CheckoutResponseData data = payOS.createPaymentLink(paymentData);

            String checkoutUrl = data.getCheckoutUrl();
            System.out.println(checkoutUrl);
            paymentEntity.setUrl(checkoutUrl);
            paymentEntity.setOrderExternalId(String.valueOf(data.getOrderCode()));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return paymentEntity;
    }
}
