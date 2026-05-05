package org.example.ss16.service.cart;

import lombok.Getter;
import lombok.Setter;
import org.example.ss16.model.Product;

import java.math.BigDecimal;

@Getter
@Setter
public class CartItem {
    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public BigDecimal getSubtotal() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
