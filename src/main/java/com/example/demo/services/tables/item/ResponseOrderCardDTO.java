package com.example.demo.services.tables.item;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ResponseOrderCardDTO {
    String returnURL;
    String orderId;

    public ResponseOrderCardDTO(String url, String orderId) {
        this.returnURL = url;
        this.orderId = orderId;
    }
}
