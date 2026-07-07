package com.tnf.payment_service.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.tnf.payment_service.entities.Payment;

@Repository
public interface PaymentRepository extends MongoRepository<Payment, String> {

}
