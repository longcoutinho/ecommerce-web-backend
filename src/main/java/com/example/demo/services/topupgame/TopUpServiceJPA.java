package com.example.demo.services.topupgame;

import com.example.demo.controllers.RequestTopUp;
import com.example.demo.dtos.*;
import com.example.demo.dtos.card.CardOrderDTO;
import com.example.demo.dtos.payment.CreatePaymentLinkRequestBody;
import com.example.demo.dtos.payment.appotaPay.ResponseBuyCardDTO;
import com.example.demo.dtos.topup.PaymentStatusRequestDTO;
import com.example.demo.dtos.topup.RequestTokenLordMobile;
import com.example.demo.dtos.topup.TopUpResponseDTO;
import com.example.demo.repositories.tables.TopUpGameRepositoryJPA;
import com.example.demo.repositories.tables.entities.*;
import com.example.demo.services.payment.PayOSService;
import com.example.demo.services.payment.StripeService;
import com.example.demo.services.payment.YookassaService;
import com.example.demo.services.tables.PaymentMethodServiceJPA;
import com.example.demo.services.tables.PaymentServiceJPA;
import com.example.demo.services.tables.UserServiceJPA;
import com.example.demo.services.tables.item.CardInfo;
import com.example.demo.services.tables.item.CardInfoResponse;
import com.example.demo.services.tables.item.ResponseOrderCardDTO;
import com.example.demo.utils.constants.Constants;
import com.example.demo.utils.enums.ErrorApp;
import com.example.demo.utils.exception.CustomException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.exception.StripeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.LinkedList;
import java.util.List;

@Service
public class TopUpServiceJPA {
    @Autowired
    TopUpGameRepositoryJPA topUpRepositoryJPA;

    @Autowired
    UserServiceJPA userServiceJPA;

    @Autowired
    LordMobileService lordMobileService;

    @Value("${RETURN_URL}")
    String returnURL;

    @Autowired
    PaymentServiceJPA paymentServiceJPA;

    @Autowired
    StripeService stripeService;

    @Autowired
    YookassaService yookassaService;

    @Autowired
    PayOSService payOSService;

    @Autowired
    PaymentMethodServiceJPA paymentMethodServiceJPA;

    public TopUpResponseDTO getAll(GetAllTopUpDTO params) {
        TopUpResponseDTO res = new TopUpResponseDTO();
        res.setListTopUp(topUpRepositoryJPA.getAll(params.getStatus(), params.getUsername(), params.getTransId()));
        res.setTotalRequest(report(params).getTotalRequest());
        res.setTotalAmount(report(params).getTotalAmount());
        return res;
    }

    public ReportTopUp report(GetAllTopUpDTO params) {
        ReportTopUp reportTopUp = new ReportTopUp();
        reportTopUp.setTotalAmount(topUpRepositoryJPA.getSumAmount(params.getStatus(), params.getUsername(), params.getTransId()));
        reportTopUp.setTotalRequest(topUpRepositoryJPA.getSumRequest(params.getStatus(), params.getUsername(), params.getTransId()));
        return reportTopUp;
    }

    public Object getPaymentStatus(PaymentStatusRequestDTO params) {
//        ResponsePaymentStatus response = (ResponsePaymentStatus) paymentService.getOrderById(Math.toIntExact(params.getOrderCode()));
//        if (response.getStatus().equals("PAID")) {
//            confirm(new TopUpRequestDTO(response.getOrderCode()));
//        }
        return 1L;
    }

    public Object sendOtpLordMobile(String id) {
        return lordMobileService.sendOtpLordMobile(id);
    }

    public Object getTokenLordMobile(String id, RequestTokenLordMobile params) {
        return lordMobileService.getAccessToken(id, params);
    }

    public Object create(RequestTopUp request) throws StripeException {
        // Create card order
        TopUpEntity topUpRequest = new TopUpEntity(request);
        topUpRequest = topUpRepositoryJPA.save(topUpRequest);
        request.setTopUpId(topUpRequest.getId());
        PaymentMethodEntity paymentMethodEntity = paymentMethodServiceJPA.findByCode(request.getPaymentMethodCode());
        Long price = (long) (request.getAmount() * paymentMethodEntity.getRatio());

        // Create payment
        CreatePaymentDTO requestPayment = new CreatePaymentDTO(request.getPaymentMethodCode(),
                request.getUserInfo().getUsername(), price, null);
        PaymentEntity payment = new PaymentEntity(requestPayment);
        payment = paymentServiceJPA.save(payment);
        payment = paymentServiceJPA.createTopUp(payment, request);
        payment = paymentServiceJPA.save(payment);
        topUpRequest.setPaymentId(payment.getId());
        topUpRepositoryJPA.save(topUpRequest);

        // Response
        ResponseOrderCardDTO response = new ResponseOrderCardDTO();
        response.setReturnURL(payment.getUrl());
        return response;
    }

    public Object getInfo(RequestCardInfoDTO request, String username) throws Exception {
        TopUpEntity topUpEntity = topUpRepositoryJPA.findById(request.getOrderId());
        try {
            /** CHECK PAYMENT STATUS **/
            if (!topUpEntity.getUsername().equals(username)) throw new CustomException(ErrorApp.ORDER_CARD_FAILED);
            if (!(topUpEntity.getStatus()).equals(CardOrderEntity.Status.PENDING.name()))
                throw new CustomException(ErrorApp.ORDER_CARD_FAILED);
            PaymentEntity paymentEntity = paymentServiceJPA.findById(topUpEntity.getPaymentId());

            switch (Constants.PaymentMethod.valueOf(paymentEntity.getMethod())) {
                case EP:
                    if (!paymentEntity.getStatus().equals(PaymentEntity.Status.SUCCESS.name())) {
                        throw new CustomException(ErrorApp.INVALID_PAYMENT);
                    }
                    break;
                case STP:
                    if (!stripeService.checkPaymentSuccess(paymentEntity)) {
                        throw new CustomException(ErrorApp.INVALID_PAYMENT);
                    }
                    break;
                case YKS:
                    if (!yookassaService.checkPaymentSuccess(paymentEntity)) {
                        throw new CustomException(ErrorApp.INVALID_PAYMENT);
                    }
                    break;
                case QB:
                    if (!payOSService.checkPaymentSuccess(paymentEntity)) {
                        throw new CustomException(ErrorApp.INVALID_PAYMENT);
                    }
                    break;
                default:
                    throw new CustomException(ErrorApp.INVALID_PAYMENT);
            }
            /** TOPUP **/
            topUpEntity.setStatus(CardOrderEntity.Status.SUCCESS.name());
            topUpRepositoryJPA.save(topUpEntity);
            // top up
            TopUpRequestDTO topUpRequestDTO = new TopUpRequestDTO();
            topUpRequestDTO.setUsername(username);
            topUpRequestDTO.setAmount((long) topUpEntity.getAmount());
            userServiceJPA.addBalance(topUpRequestDTO);
            return 1L;
        }
        catch (Exception e) {
            topUpEntity.setStatus(CardOrderEntity.Status.FAILED.name());
            topUpRepositoryJPA.save(topUpEntity);
            throw new Exception(e.getMessage());
        }
    }
}
