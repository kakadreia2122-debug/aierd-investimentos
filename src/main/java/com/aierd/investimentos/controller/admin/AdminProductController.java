package com.aierd.investimentos.controller.admin;

import com.aierd.investimentos.model.Category;
import com.aierd.investimentos.model.Product;
import com.aierd.investimentos.service.CategoryService;
import com.aierd.investimentos.service.ProductService;
import com.aierd.investimentos.util.SlugUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Controller
public class AdminProductController {
    private final ProductService productService;
    private final CategoryService categoryService;

    public AdminProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/admin/produtos")
    public String list(Model model) {
        model.addAttribute("products", productService.findAll());
        return "admin/products";
    }

    @GetMapping("/admin/produtos/novo")
    public String createForm(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin/product-form";
    }

    @PostMapping("/admin/produtos")
    public String create(
        @RequestParam String name,
        @RequestParam(required = false) String slug,
        @RequestParam String description,
        @RequestParam BigDecimal price,
        @RequestParam String imageUrl,
        @RequestParam Long categoryId,
        @RequestParam(defaultValue = "true") boolean active
    ) {
        Category category = categoryService.findById(categoryId);
        Product product = new Product();
        product.setName(name.trim());
        product.setSlug(slug == null || slug.isBlank() ? SlugUtil.slugify(name) : SlugUtil.slugify(slug));
        product.setDescription(description);
        product.setPrice(price);
        product.setImageUrl(imageUrl);
        product.setCategory(category);
        product.setActive(active);
        product.setCreatedAt(LocalDateTime.now());
        productService.save(product);
        return "redirect:/admin/produtos";
    }

    @GetMapping("/admin/produtos/editar/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        model.addAttribute("categories", categoryService.findAll());
        return "admin/product-form";
    }

    @PostMapping("/admin/produtos/editar/{id}")
    public String update(
        @PathVariable Long id,
        @RequestParam String name,
        @RequestParam(required = false) String slug,
        @RequestParam String description,
        @RequestParam BigDecimal price,
        @RequestParam String imageUrl,
        @RequestParam Long categoryId,
        @RequestParam(defaultValue = "true") boolean active
    ) {
        Category category = categoryService.findById(categoryId);
        Product product = productService.findById(id);
        product.setName(name.trim());
        product.setSlug(slug == null || slug.isBlank() ? SlugUtil.slugify(name) : SlugUtil.slugify(slug));
        product.setDescription(description);
        product.setPrice(price);
        product.setImageUrl(imageUrl);
        product.setCategory(category);
        product.setActive(active);
        productService.save(product);
        return "redirect:/admin/produtos";
    }

    @PostMapping("/admin/produtos/excluir/{id}")
    public String delete(@PathVariable Long id) {
        productService.delete(id);
        return "redirect:/admin/produtos";
    }
}
