package com.example.demo.controllers;

import com.example.demo.dtos.GetAllTopUpDTO;
import com.example.demo.dtos.RequestCardInfoDTO;
import com.example.demo.dtos.TopUpRequestDTO;
import com.example.demo.dtos.topup.PaymentStatusRequestDTO;
import com.example.demo.repositories.tables.entities.UserEntity;
import com.example.demo.services.topupgame.TopUpServiceJPA;
import com.example.demo.utils.constants.FnCommon;
import com.stripe.exception.StripeException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/top-up")
public class TopUpController {
    @Autowired
    TopUpServiceJPA topUpServiceJPA;

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> getAll(GetAllTopUpDTO params, HttpServletRequest httpServletRequest) {
        UserEntity userEntity = (UserEntity) httpServletRequest.getAttribute("userInfo");
        if (userEntity.getRole().equals("USER")) {
            params.setUsername(userEntity.getUsername());
        }
        Object result = topUpServiceJPA.getAll(params);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> getPaymentStatus(PaymentStatusRequestDTO params) {
        Object result = topUpServiceJPA.getPaymentStatus(params);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    /**
     * Tao yeu cau nap tien
     * @param request - Thong tin nap tien
     */
    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> create(@RequestBody RequestTopUp request, HttpServletRequest servletRequest) throws StripeException {
        UserEntity userEntity = (UserEntity) servletRequest.getAttribute("userInfo");
        request.setUserInfo(userEntity);
        request.setIp_address(FnCommon.getClientIpAddress(servletRequest));
        return new ResponseEntity<>(topUpServiceJPA.create(request), HttpStatus.OK);
    }

    /**
     * API kiem tra thanh toan va thuc hien mua the
     * @param request - Thong tin mua the
     */
    @PostMapping(value = "/info", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> getInfo(@RequestBody RequestCardInfoDTO request, HttpServletRequest servletRequest) throws Exception {
        UserEntity userEntity = (UserEntity) servletRequest.getAttribute("userInfo");
        return new ResponseEntity<>(topUpServiceJPA.getInfo(request, userEntity.getUsername()), HttpStatus.OK);
    }
}
