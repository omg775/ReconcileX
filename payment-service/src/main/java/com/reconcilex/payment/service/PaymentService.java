package com.reconcilex.payment.service;

import com.reconcilex.payment.model.PaymentRequestDTO;
import com.reconcilex.payment.model.PaymentState;
import com.reconcilex.payment.model.Transaction;
import com.reconcilex.payment.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final TransactionRepository transactionRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String TOPIC_PAYMENT_CREATED = "PAYMENT_CREATED";
    private static final String TOPIC_PAYMENT_COMPLETED = "PAYMENT_COMPLETED";

    @Transactional
    public Transaction createPayment(PaymentRequestDTO request) {
        Optional<Transaction> existing = transactionRepository.findByIdempotencyKey(request.getIdempotencyKey());
        if (existing.isPresent()) {
            return existing.get();
        }

        Transaction transaction = new Transaction();
        transaction.setIdempotencyKey(request.getIdempotencyKey());
        transaction.setUserId(request.getUserId());
        transaction.setTargetBankAccountId(request.getTargetBankAccountId());
        transaction.setAmount(request.getAmount());
        transaction.setCurrency(request.getCurrency());
        transaction.setState(PaymentState.INITIATED);

        transaction = transactionRepository.save(transaction);
        
        kafkaTemplate.send(TOPIC_PAYMENT_CREATED, transaction.getId(), transaction);

        return transaction;
    }

    @Transactional
    public Transaction processPayment(String transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        if (transaction.getState() == PaymentState.COMPLETED) {
            return transaction;
        }

        // Simulating some processing...
        transaction.setState(PaymentState.COMPLETED);
        transaction = transactionRepository.save(transaction);
        
        kafkaTemplate.send(TOPIC_PAYMENT_COMPLETED, transaction.getId(), transaction);

        return transaction;
    }

    public Transaction getPaymentStatus(String transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
    }
}
