package ceb.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import ceb.model.Category;
import ceb.model.CategoryRepository;

@Controller
@RequestMapping("/admin/categories")
@PreAuthorize("hasAuthority('admin')")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    @Autowired
    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("category", new Category()); // để dùng trong form thêm mới
        return "admin/categories";
    }

    @PostMapping("/save")
    public String saveCategory(@ModelAttribute Category category) {
        categoryRepository.save(category);
        return "redirect:/admin/categories";
    }

    @GetMapping("/editcate/{id}")
    public String showEditForm(@PathVariable int id, Model model) {
        try {
            Category category = categoryRepository.findById(id);
            model.addAttribute("category", category);
            return "admin/editcate"; // ✅ sửa tên view cho đúng với đường dẫn
        } catch (Exception e) {
            return "redirect:/admin/error";
        }
    }

    @PostMapping("/editcate/{id}")
    public String updateCategory(@PathVariable int id, @ModelAttribute Category category) {
        categoryRepository.update(id, category);
        return "redirect:/admin/categories";
    }

    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable int id) {
        categoryRepository.delete(id);
        return "redirect:/admin/categories";
    }

    @GetMapping("/error")
    public String errorPage() {
        return "admin/error";
    }
}