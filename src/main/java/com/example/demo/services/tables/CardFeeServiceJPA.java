package com.example.demo.services.tables;

import com.example.demo.repositories.tables.CardFeeRepositoryJPA;
import com.example.demo.repositories.tables.entities.CardFeeEntity;
import com.example.demo.repositories.tables.entities.PaymentMethodEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CardFeeServiceJPA {
    @Autowired
    CardFeeRepositoryJPA cardFeeRepositoryJPA;

    @Autowired
    PaymentMethodServiceJPA paymentMethodServiceJPA;

    public CardFeeEntity save(CardFeeEntity cardFeeEntity) {
        return cardFeeRepositoryJPA.save(cardFeeEntity);
    }

    public CardFeeEntity findByCardItemIdAndPaymentMethodCode(Long cardId, String paymentMethodCode) {
        PaymentMethodEntity paymentMethodEntity = paymentMethodServiceJPA.findByCode(paymentMethodCode);
        return cardFeeRepositoryJPA.findByCardItemIdAndCurrency(cardId, paymentMethodEntity.getCurrency()).get();
    }

    public List<CardFeeEntity> findByCardItemId(Long id) {
        return cardFeeRepositoryJPA.findByCardItemId(id);
    }

    public Optional<CardFeeEntity> findByCardItemIdAndCurrency(Long cardItemId, String currency) {
        return cardFeeRepositoryJPA.findByCardItemIdAndCurrency(cardItemId, currency);
    }
}
