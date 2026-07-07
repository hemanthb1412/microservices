package com.tnf.product_service.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tnf.product_service.entites.Product;
import com.tnf.product_service.repository.ProductRepository;

@Service
public class productService {
      @Autowired
      private ProductRepository productRepository;

      public Product createProduct(Product product){
        return productRepository.save(product);
      }
      public List<Product> getAllProducts(){
        return productRepository.findAll();
      }
      public Product getProductById(String id){
        return productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
      }
}
