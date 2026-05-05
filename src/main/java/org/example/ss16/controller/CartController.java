package org.example.ss16.controller;

import jakarta.validation.Valid;
import org.example.ss16.service.OrderService;
import org.example.ss16.service.ProductService;
import org.example.ss16.service.cart.ShoppingCart;
import org.example.ss16.service.dto.CheckoutForm;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@SessionAttributes("cart")
public class CartController {
    private final ProductService productService;
    private final OrderService orderService;

    @ModelAttribute("cart")
    public ShoppingCart initCart() {
        return new ShoppingCart();
    }

    @GetMapping("/cart")
    public String cartPage(@ModelAttribute("cart") ShoppingCart cart, Model model) {
        model.addAttribute("cartItems", cart.getItems());
        model.addAttribute("totalAmount", cart.getTotalAmount());
        return "client/cart";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            @ModelAttribute("cart") ShoppingCart cart,
                            RedirectAttributes redirectAttributes) {
        var productOpt = productService.findById(productId);
        if (productOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Sản phẩm không tồn tại");
            return "redirect:/";
        }
        cart.add(productOpt.get(), Math.max(quantity, 1));
        redirectAttributes.addFlashAttribute("successMessage", "Đã thêm vào giỏ hàng");
        return "redirect:/";
    }

    @PostMapping("/cart/update")
    public String update(@RequestParam Long productId, @RequestParam int quantity, @ModelAttribute("cart") ShoppingCart cart) {
        cart.update(productId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String remove(@RequestParam Long productId, @ModelAttribute("cart") ShoppingCart cart) {
        cart.remove(productId);
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkoutPage(@ModelAttribute("cart") ShoppingCart cart, Model model, RedirectAttributes redirectAttributes) {
        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Giỏ hàng đang trống");
            return "redirect:/cart";
        }
        model.addAttribute("checkoutForm", new CheckoutForm());
        return "client/checkout";
    }

    @PostMapping("/checkout")
    public String checkout(@Valid @ModelAttribute("checkoutForm") CheckoutForm checkoutForm,
                           BindingResult bindingResult,
                           @ModelAttribute("cart") ShoppingCart cart,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "client/checkout";
        }
        try {
            orderService.placeOrder(checkoutForm, cart);
            cart.clear();
            redirectAttributes.addFlashAttribute("successMessage", "Đặt hàng thành công");
            return "redirect:/";
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/cart";
        }
    }
}
