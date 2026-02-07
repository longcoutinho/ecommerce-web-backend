package com.example.demo.services.payment;

import com.example.demo.controllers.RequestTopUp;
import com.example.demo.dtos.StripeCreatePaymentRes;
import com.example.demo.dtos.card.CardOrderDTO;
import com.example.demo.repositories.tables.entities.CardEntity;
import com.example.demo.repositories.tables.entities.CardItemEntity;
import com.example.demo.repositories.tables.entities.PaymentEntity;
import com.example.demo.services.tables.CardServiceJPA;
import com.example.demo.services.tables.item.CardItemServiceJPA;
import com.example.demo.utils.constants.FnCommon;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.stripe.model.Product;
import com.stripe.param.PriceCreateParams;
import com.stripe.param.ProductCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.*;
import com.stripe.model.checkout.Session;


import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StripeService {
    @Autowired
    CardItemServiceJPA cardItemServiceJPA;

    @Autowired
    CardServiceJPA cardServiceJPA;

    @Value("${STRIPE_API_KEY}")
    String stripeApiKey;

    public PaymentEntity createPayment(PaymentEntity paymentEntity, List<CardOrderDTO> cardInfo) throws StripeException {
        CardItemEntity cardItemEntity = cardItemServiceJPA.findById(cardInfo.get(0).getCardId());
        CardEntity cardEntity = cardServiceJPA.findById(cardItemEntity.getCardId());
        Stripe.apiKey = stripeApiKey;
        Product product = Product.create(
                ProductCreateParams.builder()
                        .setName(cardEntity.getName() + " " + cardItemEntity.getName())
                        .build()
        );

        Price price = Price.create(
                PriceCreateParams.builder()
                        .setProduct(product.getId())
                        .setCurrency("usd")
                        .setUnitAmount((long) (paymentEntity.getPrice() * 100L)) // 20 USD
                        .build()
        );

        String successUrl = "https://elitagame.com/history/" + paymentEntity.getOrderId();
        String cancelUrl = "https://elitagame.com/history/" + paymentEntity.getOrderId();
        SessionCreateParams params = SessionCreateParams.builder()
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setPrice(price.getId())
                                .setQuantity(Long.valueOf(cardInfo.get(0).getQuantity()))
                                .build()
                )
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl)
                .setCancelUrl(cancelUrl)
                .build();

        Session session = Session.create(params);
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        try {
//            StripeCreatePaymentRes res = objectMapper.readValue(response.body(), StripeCreatePaymentRes.class);
            paymentEntity.setUrl(session.getUrl());
            paymentEntity.setOrderExternalId(session.getId());
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return paymentEntity;
    }

    public boolean checkPaymentSuccess(PaymentEntity paymentEntity) {
        Stripe.apiKey = stripeApiKey;
        try {
            // Lấy ID của Checkout Session
            String checkoutSessionId = paymentEntity.getOrderExternalId();

// Lấy thông tin về Checkout Session
            Session checkoutSession = Session.retrieve(checkoutSessionId);

// Kiểm tra trạng thái của Checkout Session
            String checkoutSessionStatus = checkoutSession.getStatus();

// Xử lý trạng thái của Checkout Session
            if (checkoutSessionStatus.equals("complete")) {
                System.out.println("Payment complete!");
                return true;
                // Checkout Session đã hoàn thành
                // Thực hiện các hành động tiếp theo
            } else if (checkoutSessionStatus.equals("canceled")) {
                System.out.println("Payment canceled!");
                return false;
                // Checkout Session đã bị hủy
                // Xử lý tình huống này
            } else {
                System.out.println("Payment status: " + checkoutSessionStatus);
                // Trạng thái khác
                // Xử lý tình huống này
            }
        }
        catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }
        return false;
    }

    public PaymentEntity createPaymentTopUp(PaymentEntity paymentEntity, RequestTopUp requestTopUp) throws StripeException {
        Stripe.apiKey = stripeApiKey;
        Product product = Product.create(
                ProductCreateParams.builder()
                        .setName("TOP UP " + (long)requestTopUp.getAmount() + " EP")
                        .build()
        );

        Price price = Price.create(
                PriceCreateParams.builder()
                        .setProduct(product.getId())
                        .setCurrency("usd")
                        .setUnitAmount((long) (paymentEntity.getPrice() * 100L)) // 20 USD
                        .build()
        );

        String successUrl = "https://elitagame.com/deposit/" + requestTopUp.getTopUpId();
        String cancelUrl = "https://elitagame.com/deposit/" + requestTopUp.getTopUpId();
        SessionCreateParams params = SessionCreateParams.builder()
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setPrice(price.getId())
                                .setQuantity(1L)
                                .build()
                )
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl)
                .setCancelUrl(cancelUrl)
                .build();

        Session session = Session.create(params);
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        try {
//            StripeCreatePaymentRes res = objectMapper.readValue(response.body(), StripeCreatePaymentRes.class);
            paymentEntity.setUrl(session.getUrl());
            paymentEntity.setOrderExternalId(session.getId());
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return paymentEntity;
    }
}
