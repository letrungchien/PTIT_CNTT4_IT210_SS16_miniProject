package org.example.ss16.controller;

import lombok.RequiredArgsConstructor;
import org.example.ss16.model.Category;
import org.example.ss16.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {
    private final CategoryService categoryService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("categoryForm", new Category());
        return "admin/category-list";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("categoryForm") Category category, RedirectAttributes redirectAttributes) {
        categoryService.save(category);
        redirectAttributes.addFlashAttribute("successMessage", "Lưu danh mục thành công");
        return "redirect:/admin/categories";
    }

    @GetMapping("/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("categoryForm", categoryService.findById(id).orElse(new Category()));
        return "admin/category-list";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        boolean deleted = categoryService.deleteById(id);
        if (!deleted) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa danh mục vì đang có sản phẩm");
            return "redirect:/admin/categories";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Xóa danh mục thành công");
        return "redirect:/admin/categories";
    }
}
