package com.example.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.model.Category;

@Service
public class CategoryService {
	// Simple in-memory store for demo purposes
	private final List<Category> listCategory = new ArrayList<>();

	public CategoryService() {
		// seed some demo categories
		listCategory.add(new Category(1, "Electronics"));
		listCategory.add(new Category(2, "Books"));
		listCategory.add(new Category(3, "Clothing"));
	}

	// Lấy toàn bộ danh mục
	public List<Category> getAll() {
		return listCategory;
	}

	// Lấy danh mục theo id
	public Category get(int id) {
		return listCategory.stream()
				.filter(c -> c.getId() == id)
				.findFirst()
				.orElse(null);
	}

	// Thêm danh mục (nếu cần)
	public void add(Category category) {
		int maxId = listCategory.stream()
				.mapToInt(Category::getId)
				.max()
				.orElse(0);
		category.setId(maxId + 1);
		listCategory.add(category);
	}
}
