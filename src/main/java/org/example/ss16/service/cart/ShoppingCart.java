package org.example.ss16.service.cart;

import org.example.ss16.model.Product;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class ShoppingCart {
    private final Map<Long, CartItem> items = new LinkedHashMap<>();

    public void add(Product product, int quantity) {
        CartItem item = items.get(product.getId());
        if (item == null) {
            items.put(product.getId(), new CartItem(product, quantity));
        } else {
            item.setQuantity(item.getQuantity() + quantity);
        }
    }

    public void update(Long productId, int quantity) {
        if (!items.containsKey(productId)) {
            return;
        }
        if (quantity <= 0) {
            items.remove(productId);
            return;
        }
        items.get(productId).setQuantity(quantity);
    }

    public void remove(Long productId) {
        items.remove(productId);
    }

    public Collection<CartItem> getItems() {
        return items.values();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public BigDecimal getTotalAmount() {
        return items.values()
                .stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void clear() {
        items.clear();
    }
}
