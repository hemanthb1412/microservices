package com.tnf.order_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tnf.order_service.entities.order;
import com.tnf.order_service.services.orderService;

@RestController
@RequestMapping("/api/orders")
public class orderController {

    @Autowired
    private orderService orderService;

    @PostMapping
    public ResponseEntity<order> placeOrder(@RequestBody order order) {
        order savedOrder = orderService.placeOrder(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedOrder);
    }

    @GetMapping
    public ResponseEntity<List<order>> getAllOrders() {
        List<order> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }
}
