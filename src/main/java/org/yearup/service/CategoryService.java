package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.List;

// CategoryService: everything the store can do with categories.
//
// What it does: get all, get one, add, change and delete.
// How it works: the controller calls a method here, and this class
//               asks the repository to read or save the data.
// The path:     Controller -> CategoryService -> Repository -> MySQL
@Service
public class CategoryService {
    // Talks to the categories table in the database
    private final CategoryRepository categoryRepository;

    // Spring hands us the repository when the app starts
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // Get every category
    public List<Category> getAllCategories() {
        // findAll() is built into Spring. It returns every row in the table.
        return categoryRepository.findAll();
    }

    // Get one category by its ID
    public Category getById(int categoryId) {
        // If nothing is found, return null. The controller turns that into a 404.
        return categoryRepository.findById(categoryId).orElse(null);
    }

    // Add a new category
    public Category create(Category category) {
        // Set the ID to 0 so this always adds a new row and never overwrites one
        category.setCategoryId(0);

        // Save it and return it with its new ID
        return categoryRepository.save(category);
    }

    // Change a category that already exists
    public Category update(int categoryId, Category category) {
        // Find the one that's saved now. Stop with an error if it isn't there.
        Category existing = categoryRepository.findById(categoryId).orElseThrow();

        // Copy the new name and description onto it
        existing.setName(category.getName());
        existing.setDescription(category.getDescription());

        // It already has an ID, so save() changes that row instead of adding one
        return categoryRepository.save(existing);
    }

    // Delete a category by its ID. Nothing is returned, so it's void.
    public void delete(int categoryId) {
        categoryRepository.deleteById(categoryId);
    }
}