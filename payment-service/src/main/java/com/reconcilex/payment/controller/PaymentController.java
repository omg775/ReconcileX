package com.reconcilex.payment.controller;

import com.reconcilex.payment.model.PaymentRequestDTO;
import com.reconcilex.payment.model.Transaction;
import com.reconcilex.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<Transaction> createPayment(@RequestBody PaymentRequestDTO request) {
        return ResponseEntity.ok(paymentService.createPayment(request));
    }

    @PostMapping("/{id}/process")
    public ResponseEntity<Transaction> processPayment(@PathVariable String id) {
        return ResponseEntity.ok(paymentService.processPayment(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Transaction> getPaymentStatus(@PathVariable String id) {
        return ResponseEntity.ok(paymentService.getPaymentStatus(id));
    }
}
