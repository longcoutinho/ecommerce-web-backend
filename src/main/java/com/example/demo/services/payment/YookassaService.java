package com.example.demo.services.payment;

import com.example.demo.dtos.card.CardOrderDTO;
import com.example.demo.repositories.tables.entities.PaymentEntity;
import com.google.gson.Gson;
import org.springframework.stereotype.Service;

import java.util.*;


import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

@Service
public class YookassaService {
    public boolean checkPaymentSuccess(PaymentEntity paymentEntity) {
        return false;
    }

    public PaymentEntity createPayment(PaymentEntity paymentEntity, List<CardOrderDTO> cardInfo) {
        String url = "https://api.yookassa.ru/v3/payments";
        String username = "353842";
        String password = "live_HhCu9v2PXV1vkvSVS2qyEG8gXIcsg7Y6jrbabgxPCPg";

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("confirmation", "{\"type\": \"redirect\",\"return_url\": \"https://www.example.com/return_url\"}");
        requestBody.put("description", "longhvh");

        Gson gson = new Gson();
        String jsonBody = gson.toJson(requestBody);

        // Tạo HttpClient
        HttpClient httpClient = HttpClient.newHttpClient();

        // Tạo request với BasicAuth
        String authHeader = "Basic " + Base64.getEncoder().encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(java.net.URI.create(url))
                .header("Authorization", authHeader)
                .header("Content-Type", "application/json")
                .header("Idempotence-Key", "123456")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        try {
            // Gửi request và nhận response
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            // Kiểm tra mã trạng thái
            int statusCode = response.statusCode();
            if (statusCode == 200) {
                System.out.println("POST request successful. Response body: " + response.body());
            } else {
                System.out.println("POST request failed with response: " + response.body());
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return paymentEntity;
    }
}
