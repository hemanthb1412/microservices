package com.tnf.product_service.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.tnf.product_service.entites.Product;

public interface ProductRepository extends MongoRepository<Product, String> {

}
