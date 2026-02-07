package com.example.demo.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class CardOrderResponse {
    String id;
    String currency;
    float price;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss", locale = "vi_VN", timezone = "Asia/Ho_Chi_Minh")
    Date createDate;
    String status;
    String createUser;
    String ip;
    Long total;
    Long totalRevenue;
}
