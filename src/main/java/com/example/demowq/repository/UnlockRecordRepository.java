package com.example.demowq.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demowq.model.UnlockRecord;

public interface UnlockRecordRepository extends JpaRepository<UnlockRecord, Long> {

    boolean existsByUsernameAndItemTypeAndItemId(String username, String itemType, Long itemId);

    long countByUsernameAndPaidFalse(String username);

    boolean existsByPaymentId(String paymentId);
}