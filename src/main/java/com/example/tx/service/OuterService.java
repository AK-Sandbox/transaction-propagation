package com.example.tx.service;

import com.example.tx.domain.Customer;
import com.example.tx.domain.TxRecord;
import com.example.tx.repo.CustomerRepository;
import com.example.tx.repo.TxRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OuterService {

    private final CustomerRepository customerRepository;
    private final TxRecordRepository txRecordRepository;
    private final InnerService innerService;

    // Outer REQUIRED calling inner REQUIRED: inner failure should rollback all
    @Transactional
    public void outerRequired_callsInnerRequired_thenInnerThrows() {
        customerRepository.save(new Customer(null, "Alice"));
        innerService.required("inner", true);
    }

    // Outer REQUIRED calling inner REQUIRES_NEW: inner failure rolls back only inner
    @Transactional
    public void outerRequired_callsInnerRequiresNew_thenInnerThrows() {
        customerRepository.save(new Customer(null, "Bob"));
        try {
            innerService.requiresNew("inner", true);
        } catch (RuntimeException e) {
            // swallow to allow outer commit
        }
        txRecordRepository.save(new TxRecord(null, "OUTER_AFTER_REQUIRES_NEW"));
    }

    // Outer REQUIRED then inner REQUIRES_NEW commits, outer throws -> inner committed, outer rolled back
    @Transactional
    public void outerRequired_callsInnerRequiresNew_thenOuterThrows() {
        customerRepository.save(new Customer(null, "Carol"));
        innerService.requiresNew("commit", false);
        throw new RuntimeException("OUTER_FAIL_AFTER_INNER_REQUIRES_NEW");
    }

    // NESTED: inner throws -> only inner rolled back
    @Transactional
    public void outerRequired_callsNested_thenInnerThrows() {
        customerRepository.save(new Customer(null, "Dave"));
        try {
            innerService.nested("inner", true);
        } catch (RuntimeException e) {
            // allow outer to commit
        }
        txRecordRepository.save(new TxRecord(null, "OUTER_AFTER_NESTED"));
    }

    // SUPPORTS inside transaction acts as part of it
    @Transactional
    public void outerRequired_callsSupports() {
        customerRepository.save(new Customer(null, "Eve"));
        innerService.supports("withTx", false);
    }

    // SUPPORTS inside transaction acts as part of it
    @Transactional(propagation = Propagation.SUPPORTS)
    public void outerRequired_callsSupportsWithException() {
        customerRepository.save(new Customer(null, "Eve"));
        innerService.supports("withTx", true);
    }

    // Call MANDATORY without a transaction should throw
    public void noTx_callsMandatory_shouldThrow() {
        innerService.mandatory("noTx");
    }

    // Call NEVER within a transaction should throw
    @Transactional
    public void outerRequired_callsNever_shouldThrow() {
        innerService.never("failInTx");
    }

    // NOT_SUPPORTED should suspend outer transaction
    @Transactional
    public void outerRequired_callsNotSupported_thenOuterThrows() {
        customerRepository.save(new Customer(null, "Frank"));
        innerService.notSupported("suspended");
        throw new RuntimeException("OUTER_FAIL_AFTER_NOT_SUPPORTED");
    }
}
