package com.example.tx.service;

import com.example.tx.domain.TxRecord;
import com.example.tx.repo.TxRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InnerService {

    private final TxRecordRepository txRecordRepository;

    @Transactional(propagation = Propagation.REQUIRED)
    public void required(String info, boolean throwEx) {
        txRecordRepository.save(new TxRecord(null, "REQUIRED:" + info));
        if (throwEx) throw new RuntimeException("INNER_REQUIRED_FAIL");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void requiresNew(String info, boolean throwEx) {
        txRecordRepository.save(new TxRecord(null, "REQUIRES_NEW:" + info));
        if (throwEx) throw new RuntimeException("INNER_REQUIRES_NEW_FAIL");
    }

    @Transactional(propagation = Propagation.NESTED)
    public void nested(String info, boolean throwEx) {
        txRecordRepository.save(new TxRecord(null, "NESTED:" + info));
        if (throwEx) throw new RuntimeException("INNER_NESTED_FAIL");
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    public void supports(String info, boolean throwEx) {
        txRecordRepository.save(new TxRecord(null, "SUPPORTS:" + info));
        if (throwEx) throw new RuntimeException("INNER_NESTED_FAIL");
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void mandatory(String info) {
        txRecordRepository.save(new TxRecord(null, "MANDATORY:" + info));
    }

    @Transactional(propagation = Propagation.NEVER)
    public void never(String info) {
        txRecordRepository.save(new TxRecord(null, "NEVER:" + info));
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void notSupported(String info) {
        txRecordRepository.save(new TxRecord(null, "NOT_SUPPORTED:" + info));
    }
}
