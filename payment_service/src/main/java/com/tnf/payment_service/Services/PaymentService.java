package com.tnf.payment_service.Services;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tnf.payment_service.entities.Payment;
import com.tnf.payment_service.repository.PaymentRepository;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    public Payment processPayment(Payment payment) {
        if (Math.random() > 0.3) {
            payment.setStatus("SUCCESS");
            payment.setTransactionId("TXN" + UUID.randomUUID().toString());
        } else {
            payment.setStatus("FAILED");
        }
        return paymentRepository.save(payment);
    }

    public Payment getPaymentById(String id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + id));
    }
}
