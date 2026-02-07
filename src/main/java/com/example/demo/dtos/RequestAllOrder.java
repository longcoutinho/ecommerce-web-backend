package com.example.demo.dtos;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
public class RequestAllOrder {
    @DateTimeFormat(pattern = "dd-MM-yyyy")
    Date fromDate;
    @DateTimeFormat(pattern = "dd-MM-yyyy")
    Date toDate;
    Integer page;
    Integer pageSize;
    String status;
    String username;
    String transId;
}
