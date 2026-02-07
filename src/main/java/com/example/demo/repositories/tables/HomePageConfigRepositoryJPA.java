package com.example.demo.repositories.tables;
import com.example.demo.repositories.tables.entities.CardFeeEntity;
import com.example.demo.repositories.tables.entities.HomePageConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HomePageConfigRepositoryJPA extends JpaRepository<HomePageConfigEntity, Long> {
    @Query("select e from HomePageConfigEntity e order by e.idx")
    List<HomePageConfigEntity> getAll();
}
