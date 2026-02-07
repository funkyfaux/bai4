package com.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.model.Category;
import com.example.model.Product;
import com.example.service.CategoryService;
import com.example.service.ProductService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/products")
public class ProductController {
    @Autowired
    private ProductService productService;
    
    @Autowired
    private CategoryService categoryService;

    @GetMapping()
    public String Index(Model model) {
        model.addAttribute("listproduct", productService.getAll());
        return "product/products";
    }

    @GetMapping("/create")
    public String Create(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAll());
        return "product/create";
    }

    @PostMapping("/create")
    public String Create(@Valid @ModelAttribute("product") Product newProduct, BindingResult result,
                         @RequestParam(value = "category.id", required = false) Integer categoryId,
                         @RequestParam(value = "imageProduct", required = false) MultipartFile imageProduct, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("product", newProduct);
            model.addAttribute("categories", categoryService.getAll());
            return "product/create";
        }
        // Xử lý ảnh (bắt lỗi nếu file không hợp lệ)
        try {
            if (imageProduct != null && !imageProduct.isEmpty()) {
                productService.updateImage(newProduct, imageProduct);
            }
        } catch (IllegalArgumentException ex) {
            // trả lại form với lỗi về file
            result.rejectValue("image", "invalid.image", ex.getMessage());
            model.addAttribute("product", newProduct);
            model.addAttribute("categories", categoryService.getAll());
            return "product/create";
        }

        // Lấy category an toàn: ưu tiên request param, fallback lấy từ đối tượng bound
        Category selectedCategory = null;
        if (categoryId != null) {
            selectedCategory = categoryService.get(categoryId);
        } else if (newProduct.getCategory() != null && newProduct.getCategory().getId() != 0) {
            selectedCategory = categoryService.get(newProduct.getCategory().getId());
        }
        newProduct.setCategory(selectedCategory);
        productService.add(newProduct);
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String Edit(@PathVariable int id, Model model) {
        Product find = productService.get(id);
        if (find == null) {
            return "error/404"; // Trang lỗi tùy chỉnh
        }
        model.addAttribute("product", find);
        model.addAttribute("categories", categoryService.getAll());
        return "product/edit";
    }

    @PostMapping("/edit")
    public String Edit(@Valid @ModelAttribute("product") Product editProduct, BindingResult result,
                       @RequestParam(value = "imageProduct", required = false) MultipartFile imageProduct, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("product", editProduct);
            model.addAttribute("categories", categoryService.getAll());
            return "product/edit";
        }
        if (imageProduct != null && !imageProduct.isEmpty()) {
            try {
                productService.updateImage(editProduct, imageProduct); // Cập nhật ảnh nếu có
            } catch (IllegalArgumentException ex) {
                result.rejectValue("image", "invalid.image", ex.getMessage());
                model.addAttribute("product", editProduct);
                model.addAttribute("categories", categoryService.getAll());
                return "product/edit";
            }
        }
        productService.update(editProduct); // Cập nhật sản phẩm
        return "redirect:/products";
    }

    @PostMapping("/delete/{id}")
    public String Delete(@PathVariable int id, RedirectAttributes redirect) {
        boolean removed = productService.delete(id);
        if (removed) {
            redirect.addFlashAttribute("success", "Đã xóa sản phẩm.");
        } else {
            redirect.addFlashAttribute("error", "Không tìm thấy sản phẩm.");
        }
        return "redirect:/products";
    }
}
