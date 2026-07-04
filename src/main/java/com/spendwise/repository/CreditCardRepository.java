package com.spendwise.repository;

import com.spendwise.model.CreditCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CreditCardRepository extends JpaRepository<CreditCard, UUID> {

    List<CreditCard> findByUserIdAndIsActiveTrue(UUID userId);

    @Query("SELECT c FROM CreditCard c WHERE c.isActive = true AND c.cutOffDay = :day")
    List<CreditCard> findByCutOffDay(int day);

    @Query("SELECT c FROM CreditCard c WHERE c.isActive = true AND c.paymentDueDay = :day")
    List<CreditCard> findByPaymentDueDay(int day);
}
