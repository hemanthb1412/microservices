package com.tnf.order_service.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.tnf.order_service.entities.ProductDto;
import com.tnf.order_service.entities.order;
import com.tnf.order_service.entities.paymentDto;
import com.tnf.order_service.repositories.orderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class orderService {
        private static final Logger logger = LoggerFactory.getLogger(orderService.class);
    @Autowired
    WebClient webClient;
      private final orderRepository orderRepository;
      private final WebClient.Builder webClientBuilder;

      public orderService(orderRepository orderRepository, WebClient.Builder webClientBuilder) {
            this.orderRepository = orderRepository;
            this.webClientBuilder = webClientBuilder;
      }

      public order placeOrder(order order){
        logger.info("Placing order for productId: {}, quantity: {}", order.getProductId(), order.getQuantity());
            try {
                if(order.getOrderDate() == null){
                    order.setOrderDate(java.time.LocalDateTime.now());
                }

                //validate product availability and stock quantity
                ProductDto product = fetchProduct(order.getProductId());
                        if(product == null){
                            logger.error("Product not found for productId: {}", order.getProductId());
                            order.setStatus("FAILED");
                            order.setTotalPrice(BigDecimal.ZERO);
                            order.setProductName("Unknown Product");
                            return orderRepository.save(order);
                        }
                        logger.info("Product found: {} with price: {}", product.getName(), product.getPrice());

                        BigDecimal totalPrice = product.getPrice().multiply(BigDecimal.valueOf(order.getQuantity()));
                        order.setTotalPrice(totalPrice);
                        order.setStatus("COMPLETED");
                        order.setProductName(product.getName());
                        
                        //3.calculate total price
                        BigDecimal total = product.getPrice().multiply(BigDecimal.valueOf(order.getQuantity()));
                        order.setTotalPrice(total);
                        order.setProductName(product.getName());

                        //4.save order first(Status = PENDING)
                        order.setStatus("PENDING");
                        order savedOrder = orderRepository.save(order);
                        logger.info("Order saved with id: {}", savedOrder.getId());
                        //5.call payment service to process payment
                        paymentDto payment = processPayment(savedOrder);

                        //6.update order status based on payment response
                        if(payment != null && "COMPLETED".equals(payment.getStatus())){
                            savedOrder.setStatus("COMPLETED");
                            savedOrder.setPaymentTransactionId(payment.getTransactionId());
                            savedOrder.setPaymentStatus(payment.getStatus());
                            logger.info("Payment successful for orderId: {}, transactionId: {}", savedOrder.getId(), payment.getTransactionId());
                        }else{
                            savedOrder.setStatus("FAILED");
                            savedOrder.setPaymentStatus("FAILED");
                            logger.error("Payment failed for orderId: {}", savedOrder.getId());
            } 
            return orderRepository.save(savedOrder);
        } catch (WebClientResponseException.NotFound e) {
            logger.error("Product not found for productId: {}", order.getProductId());
            order.setStatus("FAILED");
            order.setTotalPrice(BigDecimal.ZERO);
            order.setProductName("Unknown Product");
            return orderRepository.save(order);
        } catch (Exception e) {
            logger.error("Error occurred while placing order: {}", e.getMessage());
            order.setStatus("FAILED");
            return orderRepository.save(order);
        }
      }

      private ProductDto fetchProduct(String productId) {
        try{
            String productServiceUrl = "http://product-service/api/products/" + productId;
            logger.info("Fetching product details from URL: {}", productServiceUrl);
            return webClient.get()
                    .uri(productServiceUrl)
                    .retrieve()
                    .bodyToMono(ProductDto.class)
                    .block();
        } catch (WebClientResponseException.NotFound e) {
            logger.error("Product not found for productId: {}", productId);
            return null;
        } catch (Exception e) {
            logger.error("Error occurred while fetching product details: {}", e.getMessage());
            return null;
           
        }
      }
             private paymentDto processPayment(order order) {
            try {
                String paymentServiceUrl = "http://payment-service/api/payments?orderId=" + order.getId() +
                        "&customerEmail=" + order.getCustomerEmail() +
                        "&amount=" + order.getTotalPrice();
                logger.info("Calling payment service at URL: {}", paymentServiceUrl);
                return webClient.post()
                        .uri(paymentServiceUrl)
                        .retrieve()
                        .bodyToMono(paymentDto.class)
                        .block();
            } catch (WebClientResponseException e) {
                logger.error("Error occurred while processing payment: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
                return null;
            }
            catch (Exception e) {
                logger.error("Unexpected error occurred while processing payment: {}", e.getMessage());
                return null;
            }
        }

        //new
        //get all orders
        public List<order> getAllOrders() {
            List<order> orders = orderRepository.findAll();
                if(orders.isEmpty()){
                    throw new RuntimeException("No orders found");
                }
                return orders;
            }
            //get order by id
            public order getOrderById(String id) {
                return orderRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
            }
            //get orders by customer email
            public List<order> getOrdersByCustomerEmail(String customerEmail) {
                List<order> orders = orderRepository.findByCustomerEmail(customerEmail);
                if(orders.isEmpty()){
                    throw new RuntimeException("No orders found for customer email: " + customerEmail);
                }
                return orders;
            }

}
