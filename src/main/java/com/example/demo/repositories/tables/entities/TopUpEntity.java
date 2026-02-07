package com.example.demo.repositories.tables.entities;

import com.example.demo.controllers.RequestTopUp;
import com.example.demo.dtos.ResponseUserDTO;
import com.example.demo.dtos.UserDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "TOP_UP")
public class TopUpEntity implements Serializable {
    @Id
    @Column(name = "ID")
    String id;

    @Column(name = "AMOUNT")
    float amount;

    @Column(name = "STATUS")
    String status;

    @Column(name = "USERNAME")
    String username;

    @Column(name = "CREATE_DATE")
    Date createDate;

    @Column(name = "IP")
    String ip;

    @Column(name = "PAYMENT_ID")
    Long paymentId;

    public TopUpEntity(RequestTopUp request) {
        this.id = String.valueOf(UUID.randomUUID());
        this.amount = request.getAmount();
        this.status = Status.PENDING.name();
        this.username = request.getUserInfo().getUsername();
        this.createDate = new Date(System.currentTimeMillis());
        this.ip = request.getIp_address();
    }

    public enum Status {
        PENDING,
        SUCCESS,
        FAILED
    }
}
