package com.example.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.model.Product;

@Service
public class ProductService {
    // Danh sách lưu trữ tạm thời trong bộ nhớ
    private List<Product> listProduct = new ArrayList<>();

    // Lấy toàn bộ danh sách sản phẩm
    public List<Product> getAll() {
        return listProduct;
    }

    // Tìm sản phẩm theo ID
    public Product get(int id) {
        return listProduct.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
    }

    // Thêm sản phẩm mới và tự động tăng ID
    public void add(Product newProduct) {
        int maxId = listProduct.stream()
                .mapToInt(Product::getId)
                .max()
                .orElse(0);
        newProduct.setId(maxId + 1);
        listProduct.add(newProduct);
    }

    // Cập nhật thông tin sản phẩm
    public void update(Product editProduct) {
        Product find = get(editProduct.getId());
        if (find != null) {
            find.setPrice(editProduct.getPrice());
            find.setName(editProduct.getName());
            if (editProduct.getImage() != null) {
                find.setImage(editProduct.getImage());
            }
        }
    }

    // Xóa sản phẩm theo ID (bao gồm xóa file ảnh nếu có)
    public boolean delete(int id) {
        Product find = get(id);
        if (find == null) return false;

        // Xóa file ảnh nếu có
        if (find.getImage() != null && !find.getImage().isEmpty()) {
            try {
                Path dirImages = Paths.get("static/images");
                Path pathFile = dirImages.resolve(find.getImage());
                if (Files.exists(pathFile)) {
                    Files.delete(pathFile);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return listProduct.remove(find);
    }

    // Logic xử lý và lưu hình ảnh
    public void updateImage(Product newProduct, MultipartFile imageProduct) {
        String contentType = imageProduct.getContentType();
        
        // Kiểm tra định dạng tệp tin
        if (contentType != null && !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Tệp tải lên không phải là hình ảnh!");
        }

        if (!imageProduct.isEmpty()) {
            try {
                // Thiết lập đường dẫn lưu trữ
                Path dirImages = Paths.get("static/images");
                if (!Files.exists(dirImages)) {
                    Files.createDirectories(dirImages);
                }

                // Tạo tên file duy nhất bằng UUID
                String newFileName = UUID.randomUUID() + "_" + imageProduct.getOriginalFilename();
                Path pathFileUpload = dirImages.resolve(newFileName);
                
                // Lưu file vào hệ thống
                Files.copy(imageProduct.getInputStream(), pathFileUpload, StandardCopyOption.REPLACE_EXISTING);
                
                // Cập nhật tên file vào đối tượng product
                // Lưu trữ chỉ tên file, controller/template sẽ tham chiếu tới /images/{file}
                newProduct.setImage(newFileName);
                
            } catch (IOException e) {
                e.printStackTrace(); // Xử lý lỗi vào/ra tệp tin
            }
        }
    }
}
