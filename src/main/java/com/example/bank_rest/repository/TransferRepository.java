package com.example.bank_rest.repository;

import com.example.bank_rest.entity.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TransferRepository extends JpaRepository<Transfer, Long> {

    @Query(value = "SELECT countTransactionsInLastHourByCard_id(:card_id)", nativeQuery = true)
    Integer countTransactionsInLastHourByCard_id(Long card_id);
}
