package com.example.demo.repositories.tables;
import com.example.demo.repositories.tables.entities.ProductEntity;
import com.example.demo.repositories.tables.entities.ProductOrdersEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductOrdersRepositoryJPA extends JpaRepository<ProductOrdersEntity, Long> {
    @Query(value = "SELECT c FROM ProductOrdersEntity c")
    List<ProductEntity> getAll();

    ProductOrdersEntity findById(String id);
}
