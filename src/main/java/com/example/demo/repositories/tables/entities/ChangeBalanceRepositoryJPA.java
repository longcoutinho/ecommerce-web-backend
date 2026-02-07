package com.example.demo.repositories.tables.entities;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChangeBalanceRepositoryJPA extends JpaRepository<ChangeBalance, Long> {
    @Query("select e from ChangeBalance e where e.userId = :userId order by e.createDate desc")
    List<ChangeBalance> findByUserId(String userId);
}
