package com.tnf.order_service.repositories;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.tnf.order_service.entities.order;

public interface orderRepository extends MongoRepository<order, String> {
    // Custom query methods can be defined here if needed
    List<order> findByCustomerEmail(String customerEmail);

    List<order> findByStatus(String status);
    List<order> findByProductId(String productId);
    List<order> findByCustomerEmailAndStatus(String customerEmail, String status);

 
}
