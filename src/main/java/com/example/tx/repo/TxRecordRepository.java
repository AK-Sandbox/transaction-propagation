package com.example.tx.repo;

import com.example.tx.domain.TxRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TxRecordRepository extends JpaRepository<TxRecord, Long> {
}
