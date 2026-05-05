package org.example.ss16.service;

import lombok.RequiredArgsConstructor;
import org.example.ss16.model.Order;
import org.example.ss16.model.OrderDetail;
import org.example.ss16.model.Product;
import org.example.ss16.model.User;
import org.example.ss16.repository.OrderDetailRepository;
import org.example.ss16.repository.OrderRepository;
import org.example.ss16.repository.ProductRepository;
import org.example.ss16.repository.UserRepository;
import org.example.ss16.service.cart.CartItem;
import org.example.ss16.service.cart.ShoppingCart;
import org.example.ss16.service.dto.CheckoutForm;
import org.example.ss16.service.dto.TopProductDTO;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public Order placeOrder(CheckoutForm checkoutForm, ShoppingCart cart) {
        User user = userRepository.findByEmail(checkoutForm.getEmail())
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(checkoutForm.getEmail());
                    return newUser;
                });

        user.setFullName(checkoutForm.getFullName());
        user.setPhone(checkoutForm.getPhone());
        user.setAddress(checkoutForm.getAddress());
        user = userRepository.save(user);

        Order order = new Order();
        order.setUser(user);
        order.setReceiverName(checkoutForm.getFullName());
        order.setReceiverPhone(checkoutForm.getPhone());
        order.setShippingAddress(checkoutForm.getAddress());
        order.setTotalAmount(cart.getTotalAmount());
        order.setCreatedAt(LocalDateTime.now());

        order = orderRepository.save(order);

        for (CartItem item : cart.getItems()) {
            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm"));

            if (product.getStock() < item.getQuantity()) {
                throw new IllegalStateException("Sản phẩm " + product.getName() + " không đủ số lượng");
            }

            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);

            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(product);
            detail.setQuantity(item.getQuantity());
            detail.setUnitPrice(product.getPrice());
            orderDetailRepository.save(detail);
        }
        return order;
    }

    public BigDecimal getTotalRevenue() {
        return orderRepository.calculateTotalRevenue();
    }

    public List<TopProductDTO> getTop5Products() {
        return orderDetailRepository.findTopSellingProducts(PageRequest.of(0, 5));
    }
}
