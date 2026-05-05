package org.example.ss16.controller;

import lombok.RequiredArgsConstructor;
import org.example.ss16.model.Product;
import org.example.ss16.service.CategoryService;
import org.example.ss16.service.ProductService;
import org.example.ss16.service.dto.ProductSearchCriteria;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductController {
    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        var productPage = productService.search(new ProductSearchCriteria(), PageRequest.of(page, 10, Sort.by("id").descending()));
        model.addAttribute("productPage", productPage);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("productForm", new Product());
        return "admin/product-list";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("productForm") Product product,
                       @RequestParam Long categoryId,
                       RedirectAttributes redirectAttributes) {
        var category = categoryService.findById(categoryId).orElseThrow();
        product.setCategory(category);
        if (product.getPrice() == null) {
            product.setPrice(BigDecimal.ZERO);
        }
        if (product.getStock() == null) {
            product.setStock(0);
        }
        productService.save(product);
        redirectAttributes.addFlashAttribute("successMessage", "Lưu sản phẩm thành công");
        return "redirect:/admin/products";
    }

    @GetMapping("/{id}")
    public String edit(@PathVariable Long id, @RequestParam(defaultValue = "0") int page, Model model) {
        var productPage = productService.search(new ProductSearchCriteria(), PageRequest.of(page, 10, Sort.by("id").descending()));
        model.addAttribute("productPage", productPage);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("productForm", productService.findById(id).orElse(new Product()));
        return "admin/product-list";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Xóa sản phẩm thành công");
        return "redirect:/admin/products";
    }
}
