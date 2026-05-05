package org.example.ss16.config;

import lombok.RequiredArgsConstructor;
import org.example.ss16.model.Category;
import org.example.ss16.model.Order;
import org.example.ss16.model.OrderDetail;
import org.example.ss16.model.Product;
import org.example.ss16.model.User;
import org.example.ss16.repository.CategoryRepository;
import org.example.ss16.repository.OrderDetailRepository;
import org.example.ss16.repository.OrderRepository;
import org.example.ss16.repository.ProductRepository;
import org.example.ss16.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;

    private final Random random = new Random();

    @Override
    public void run(String... args) {
        if (productRepository.count() >= 100) {
            return;
        }

        List<Category> categories = seedCategories();
        List<Product> products = seedProducts(categories);
        List<User> users = seedUsers();
        seedOrders(users, products);
    }

    private List<Category> seedCategories() {
        if (categoryRepository.count() > 0) {
            return categoryRepository.findAll();
        }

        String[] names = {
                "Điện thoại", "Laptop", "Phụ kiện", "Âm thanh", "Thiết bị văn phòng",
                "Thiết bị mạng", "Nhà thông minh", "Gaming", "Linh kiện PC", "Màn hình"
        };
        List<Category> categories = new ArrayList<>();
        for (String name : names) {
            Category category = new Category();
            category.setName(name);
            category.setDescription("Danh mục " + name);
            categories.add(category);
        }
        return categoryRepository.saveAll(categories);
    }

    private List<Product> seedProducts(List<Category> categories) {
        List<Product> products = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            Product product = new Product();
            product.setName("Sản phẩm " + i);
            product.setDescription("Mô tả sản phẩm test số " + i);
            product.setPrice(BigDecimal.valueOf(100_000L + random.nextInt(9_900_001)));
            product.setStock(5 + random.nextInt(96));
            product.setCategory(categories.get(random.nextInt(categories.size())));
            products.add(product);
        }
        return productRepository.saveAll(products);
    }

    private List<User> seedUsers() {
        List<User> users = new ArrayList<>();
        for (int i = 1; i <= 30; i++) {
            User user = new User();
            user.setFullName("Khách hàng " + i);
            user.setEmail("customer" + i + "@mail.com");
            user.setPhone("0900000" + String.format("%03d", i));
            user.setAddress("Địa chỉ số " + i + ", TP.HCM");
            users.add(user);
        }
        return userRepository.saveAll(users);
    }

    private void seedOrders(List<User> users, List<Product> products) {
        for (int i = 1; i <= 40; i++) {
            User user = users.get(random.nextInt(users.size()));
            Order order = new Order();
            order.setUser(user);
            order.setReceiverName(user.getFullName());
            order.setReceiverPhone(user.getPhone());
            order.setShippingAddress(user.getAddress());
            order.setCreatedAt(LocalDateTime.now().minusDays(random.nextInt(30)));

            Order savedOrder = orderRepository.save(order);

            int itemCount = 1 + random.nextInt(4);
            BigDecimal total = BigDecimal.ZERO;
            for (int j = 0; j < itemCount; j++) {
                Product product = products.get(random.nextInt(products.size()));
                int quantity = 1 + random.nextInt(3);

                OrderDetail detail = new OrderDetail();
                detail.setOrder(savedOrder);
                detail.setProduct(product);
                detail.setQuantity(quantity);
                detail.setUnitPrice(product.getPrice());
                orderDetailRepository.save(detail);

                total = total.add(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
            }
            savedOrder.setTotalAmount(total);
            orderRepository.save(savedOrder);
        }
    }
}
