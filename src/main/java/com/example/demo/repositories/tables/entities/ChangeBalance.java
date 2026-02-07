package com.example.demo.repositories.tables.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;


import java.io.Serializable;

@Data
@NoArgsConstructor
@Entity
@Table(name = "CHANGE_BALANCE")
public class ChangeBalance implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    Long id;

    @Column(name = "USER_ID")
    String userId;

    @Column(name = "USERNAME")
    String username;

    @Column(name = "BALANCE_AFTER")
    Long balanceAfter;

    @Column(name = "BALANCE_BEFORE")
    Long balanceBefore;

    @Column(name = "CREATE_DATE")
    Date createDate;

    @Column(name = "ACT_TYPE")
    Long actType;

    public ChangeBalance(UserEntity user, long afterBalance, Long balanceBefore, Long actType) {
        this.userId = user.getUserId();
        this.username = user.getUsername();
        this.balanceAfter = afterBalance;
        this.balanceBefore = balanceBefore;
        this.createDate = new Date(System.currentTimeMillis());
        this.actType = actType;
    }
}
