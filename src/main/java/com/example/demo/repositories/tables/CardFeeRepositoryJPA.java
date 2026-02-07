package com.example.demo.repositories.tables;
import com.example.demo.repositories.tables.entities.CardFeeEntity;
import com.example.demo.repositories.tables.entities.CardItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardFeeRepositoryJPA extends JpaRepository<CardFeeEntity, Long> {
    List<CardFeeEntity> findByCardItemId(Long id);

    Optional<CardFeeEntity> findByCardItemIdAndCurrency(Long cardId, String currency);
}
