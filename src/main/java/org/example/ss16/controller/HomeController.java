package org.example.ss16.controller;

import lombok.RequiredArgsConstructor;
import org.example.ss16.service.CategoryService;
import org.example.ss16.service.ProductService;
import org.example.ss16.service.dto.ProductSearchCriteria;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping("/")
    public String home(@RequestParam(required = false) String name,
                       @RequestParam(required = false) String minPrice,
                       @RequestParam(required = false) String maxPrice,
                       @RequestParam(required = false) String categoryId,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "6") int size,
                       Model model) {
        ProductSearchCriteria criteria = new ProductSearchCriteria();
        criteria.setName(StringUtils.hasText(name) ? name.trim() : null);
        criteria.setMinPrice(parseBigDecimal(minPrice));
        criteria.setMaxPrice(parseBigDecimal(maxPrice));
        criteria.setCategoryId(parseLong(categoryId));

        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        var productPage = productService.search(criteria, pageable);

        model.addAttribute("criteria", criteria);
        model.addAttribute("productPage", productPage);
        model.addAttribute("categories", categoryService.findAll());
        return "client/home";
    }

    private static BigDecimal parseBigDecimal(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static Long parseLong(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
