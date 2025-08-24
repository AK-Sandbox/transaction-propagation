package com.example.tx.web;

import com.example.tx.domain.Customer;
import com.example.tx.domain.TxRecord;
import com.example.tx.repo.CustomerRepository;
import com.example.tx.repo.TxRecordRepository;
import com.example.tx.service.OuterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tx")
@RequiredArgsConstructor
public class TxController {

    private final OuterService outerService;
    private final CustomerRepository customerRepository;
    private final TxRecordRepository txRecordRepository;

    private Map<String, Object> snapshot() {
        Map<String, Object> m = new HashMap<>();
        m.put("customersCount", customerRepository.count());
        m.put("txRecordsCount", txRecordRepository.count());
        return m;
    }

    @PostMapping("/required-required-inner-throws")
    public ResponseEntity<?> requiredRequiredInnerThrows() {
        Map<String, Object> res = new HashMap<>();
        try {
            outerService.outerRequired_callsInnerRequired_thenInnerThrows();
            res.put("status", "OK (unexpected)");
        } catch (Exception e) {
            res.put("status", "EXCEPTION");
            res.put("error", e.getMessage());
        }
        res.putAll(snapshot());
        return ResponseEntity.ok(res);
    }

    @PostMapping("/required-requires-new-inner-throws")
    public ResponseEntity<?> requiredRequiresNewInnerThrows() {
        Map<String, Object> res = new HashMap<>();
        try {
            outerService.outerRequired_callsInnerRequiresNew_thenInnerThrows();
            res.put("status", "OK");
        } catch (Exception e) {
            res.put("status", "EXCEPTION (unexpected)");
            res.put("error", e.getMessage());
        }
        res.putAll(snapshot());
        return ResponseEntity.ok(res);
    }

    @PostMapping("/required-requires-new-outer-throws")
    public ResponseEntity<?> requiredRequiresNewOuterThrows() {
        Map<String, Object> res = new HashMap<>();
        try {
            outerService.outerRequired_callsInnerRequiresNew_thenOuterThrows();
            res.put("status", "OK (unexpected)");
        } catch (Exception e) {
            res.put("status", "EXCEPTION");
            res.put("error", e.getMessage());
        }
        res.putAll(snapshot());
        return ResponseEntity.ok(res);
    }

    @PostMapping("/nested-inner-throws")
    public ResponseEntity<?> nestedInnerThrows() {
        Map<String, Object> res = new HashMap<>();
        try {
            outerService.outerRequired_callsNested_thenInnerThrows();
            res.put("status", "OK");
        } catch (Exception e) {
            res.put("status", "EXCEPTION (unexpected)");
            res.put("error", e.getMessage());
        }
        res.putAll(snapshot());
        return ResponseEntity.ok(res);
    }

    @PostMapping("/supports")
    public ResponseEntity<?> supports() {
        Map<String, Object> res = new HashMap<>();
        try {
            outerService.outerRequired_callsSupports();
            res.put("status", "OK");
        } catch (Exception e) {
            res.put("status", "EXCEPTION (unexpected)");
            res.put("error", e.getMessage());
        }
        res.putAll(snapshot());
        return ResponseEntity.ok(res);
    }

    @PostMapping("/supports-with-exception")
    public ResponseEntity<?> outerRequired_callsSupportsWithException() {
        Map<String, Object> res = new HashMap<>();
        try {
            outerService.outerRequired_callsSupportsWithException();
            res.put("status", "OK");
        } catch (Exception e) {
            res.put("status", "EXCEPTION (unexpected)");
            res.put("error", e.getMessage());
        }
        res.putAll(snapshot());
        return ResponseEntity.ok(res);
    }

    @PostMapping("/mandatory-no-tx")
    public ResponseEntity<?> mandatoryNoTx() {
        Map<String, Object> res = new HashMap<>();
        try {
            outerService.noTx_callsMandatory_shouldThrow();
            res.put("status", "OK (unexpected)");
        } catch (Exception e) {
            res.put("status", "EXCEPTION");
            res.put("error", e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        res.putAll(snapshot());
        return ResponseEntity.ok(res);
    }

    @PostMapping("/never-inside-tx")
    public ResponseEntity<?> neverInsideTx() {
        Map<String, Object> res = new HashMap<>();
        try {
            outerService.outerRequired_callsNever_shouldThrow();
            res.put("status", "OK (unexpected)");
        } catch (Exception e) {
            res.put("status", "EXCEPTION");
            res.put("error", e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        res.putAll(snapshot());
        return ResponseEntity.ok(res);
    }

    @PostMapping("/not-supported-outer-throws")
    public ResponseEntity<?> notSupportedOuterThrows() {
        Map<String, Object> res = new HashMap<>();
        try {
            outerService.outerRequired_callsNotSupported_thenOuterThrows();
            res.put("status", "OK (unexpected)");
        } catch (Exception e) {
            res.put("status", "EXCEPTION");
            res.put("error", e.getMessage());
        }
        res.putAll(snapshot());
        return ResponseEntity.ok(res);
    }

    @GetMapping("/customers")
    public List<Customer> customers() {
        return customerRepository.findAll();
    }

    @GetMapping("/records")
    public List<TxRecord> records() {
        return txRecordRepository.findAll();
    }

    @DeleteMapping("/clear")
    public Map<String, Object> clear() {
        txRecordRepository.deleteAll();
        customerRepository.deleteAll();
        return snapshot();
    }
}
