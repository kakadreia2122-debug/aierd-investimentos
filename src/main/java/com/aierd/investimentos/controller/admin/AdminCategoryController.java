package com.aierd.investimentos.controller.admin;

import com.aierd.investimentos.model.Category;
import com.aierd.investimentos.service.CategoryService;
import com.aierd.investimentos.util.SlugUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminCategoryController {
    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/admin/categorias")
    public String list(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin/categories";
    }

    @GetMapping("/admin/categorias/novo")
    public String createForm() {
        return "admin/category-form";
    }

    @PostMapping("/admin/categorias")
    public String create(@RequestParam String name, @RequestParam(required = false) String slug, @RequestParam String description) {
        Category category = new Category();
        category.setName(name.trim());
        category.setSlug(slug == null || slug.isBlank() ? SlugUtil.slugify(name) : SlugUtil.slugify(slug));
        category.setDescription(description);
        categoryService.save(category);
        return "redirect:/admin/categorias";
    }

    @GetMapping("/admin/categorias/editar/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.findById(id));
        return "admin/category-form";
    }

    @PostMapping("/admin/categorias/editar/{id}")
    public String update(@PathVariable Long id, @RequestParam String name, @RequestParam(required = false) String slug, @RequestParam String description) {
        Category category = categoryService.findById(id);
        category.setName(name.trim());
        category.setSlug(slug == null || slug.isBlank() ? SlugUtil.slugify(name) : SlugUtil.slugify(slug));
        category.setDescription(description);
        categoryService.save(category);
        return "redirect:/admin/categorias";
    }

    @PostMapping("/admin/categorias/excluir/{id}")
    public String delete(@PathVariable Long id) {
        categoryService.delete(id);
        return "redirect:/admin/categorias";
    }
}
