package com.example.realestate.controller;

import com.example.realestate.model.Payment;
import com.example.realestate.model.Lease;
import com.example.realestate.service.PaymentService;
import com.example.realestate.repository.LeaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.HashMap;
import java.util.stream.Collectors;

import com.example.realestate.model.dto.PaymentResponse; // Новый DTO для выборочной отдачи

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "http://localhost:3000")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private LeaseRepository leaseRepository;

    // Полный объект Payment (только для админов или с авторизацией)
    @GetMapping("/full/{id}")
    public ResponseEntity<Payment> getFullPaymentById(@PathVariable Long id) {
        Optional<Payment> payment = paymentService.getPaymentById(id);
        return payment.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // Упрощенный объект для клиентов
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable Long id) {
        Optional<Payment> paymentOpt = paymentService.getPaymentById(id);
        if (paymentOpt.isPresent()) {
            Payment payment = paymentOpt.get();
            PaymentResponse response = new PaymentResponse(
                    payment.getId(),
                    payment.getAmount(),
                    payment.getDueDate(),
                    payment.getPaymentDate(),
                    payment.getStatus(),
                    payment.getLease() != null ? payment.getLease().getId() : null
            );
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        try {
            List<Payment> payments = paymentService.getAllPayments();
            List<PaymentResponse> responses = payments.stream()
                    .map(payment -> new PaymentResponse(
                            payment.getId(),
                            payment.getAmount(),
                            payment.getDueDate(),
                            payment.getPaymentDate(),
                            payment.getStatus(),
                            payment.getLease() != null ? payment.getLease().getId() : null
                    ))
                    .collect(Collectors.toList());
            return new ResponseEntity<>(responses, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/simple")
    public ResponseEntity<PaymentResponse> createSimplePayment(@RequestBody Map<String, Object> request) {
        try {
            Payment payment = new Payment();

            Map<String, Object> leaseMap = (Map<String, Object>) request.get("lease");
            Long leaseId = Long.valueOf(leaseMap.get("id").toString());

            Optional<Lease> leaseOpt = leaseRepository.findById(leaseId);
            if (leaseOpt.isPresent()) {
                payment.setLease(leaseOpt.get());
                payment.setAmount(new BigDecimal(request.get("amount").toString()));
                payment.setDueDate(LocalDate.parse(request.get("dueDate").toString()));
                payment.setStatus("PENDING");

                Payment savedPayment = paymentService.createPayment(payment);

                PaymentResponse response = new PaymentResponse(
                        savedPayment.getId(),
                        savedPayment.getAmount(),
                        savedPayment.getDueDate(),
                        savedPayment.getPaymentDate(),
                        savedPayment.getStatus(),
                        savedPayment.getLease().getId()
                );

                return new ResponseEntity<>(response, HttpStatus.CREATED);
            } else {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }

    // Остальные методы...
    @PutMapping("/{id}")
    public ResponseEntity<PaymentResponse> updatePayment(@PathVariable Long id, @RequestBody Payment paymentDetails) {
        Payment updatedPayment = paymentService.updatePayment(id, paymentDetails);
        if (updatedPayment != null) {
            PaymentResponse response = new PaymentResponse(
                    updatedPayment.getId(),
                    updatedPayment.getAmount(),
                    updatedPayment.getDueDate(),
                    updatedPayment.getPaymentDate(),
                    updatedPayment.getStatus(),
                    updatedPayment.getLease() != null ? updatedPayment.getLease().getId() : null
            );
            return new ResponseEntity<>(response, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deletePayment(@PathVariable Long id) {
        try {
            boolean deleted = paymentService.deletePayment(id);
            if (deleted) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/lease/{leaseId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByLease(@PathVariable Long leaseId) {
        try {
            List<Payment> payments = paymentService.getPaymentsByLeaseId(leaseId);
            List<PaymentResponse> responses = payments.stream()
                    .map(payment -> new PaymentResponse(
                            payment.getId(),
                            payment.getAmount(),
                            payment.getDueDate(),
                            payment.getPaymentDate(),
                            payment.getStatus(),
                            payment.getLease() != null ? payment.getLease().getId() : null
                    ))
                    .collect(Collectors.toList());
            return new ResponseEntity<>(responses, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<PaymentResponse>> getOverduePayments() {
        try {
            List<Payment> payments = paymentService.getOverduePayments();
            List<PaymentResponse> responses = payments.stream()
                    .map(payment -> new PaymentResponse(
                            payment.getId(),
                            payment.getAmount(),
                            payment.getDueDate(),
                            payment.getPaymentDate(),
                            payment.getStatus(),
                            payment.getLease() != null ? payment.getLease().getId() : null
                    ))
                    .collect(Collectors.toList());
            return new ResponseEntity<>(responses, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Тестовые методы остаются без изменений
    @GetMapping("/check-lease/{id}")
    public ResponseEntity<String> checkLease(@PathVariable Long id) {
        try {
            boolean exists = leaseRepository.existsById(id);
            return ResponseEntity.ok("Lease with ID " + id + " exists: " + exists);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error checking lease: " + e.getMessage());
        }
    }

    @PostMapping("/test")
    public ResponseEntity<String> testCreatePayment() {
        try {
            Payment payment = new Payment();
            Lease lease = new Lease();
            lease.setId(1L);
            payment.setLease(lease);
            payment.setAmount(new BigDecimal("1000.00"));
            payment.setDueDate(LocalDate.of(2024, 12, 1));
            payment.setStatus("PENDING");

            Payment savedPayment = paymentService.createPayment(payment);
            return ResponseEntity.ok("Payment created with ID: " + savedPayment.getId());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}