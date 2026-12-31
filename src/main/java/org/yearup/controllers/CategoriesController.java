package org.yearup.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;

import java.util.List;

// CategoriesController: takes every request that starts with /categories.
//
// What it does: get all, get one, get a category's products, add, change and delete.
// Who can use it: anyone can look, but only admins can add, change or delete.
// The path:     Request -> CategoriesController -> Service -> Repository -> MySQL

// Answers web requests and sends the results back as JSON
@RestController
// Every URL in this class starts with /categories
@RequestMapping("categories")
// Lets the website call this API, even though it runs at a different address
@CrossOrigin
public class CategoriesController {
    // The services this controller asks for help
    private CategoryService categoryService;
    private ProductService productService;

    // Spring hands us both services when the app starts
    @Autowired
    public CategoriesController(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    // GET /categories
    // Get every category
    @GetMapping("")
    public List<Category> getAll() {
        return categoryService.getAllCategories();
    }

    // GET /categories/1
    // Get one category. The number in the URL becomes the id.
    @GetMapping("{id}")
    public Category getById(@PathVariable int id) {
        Category category = categoryService.getById(id);

        // Nothing found, so send a 404
        if (category == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        return category;
    }

    // GET /categories/1/products
    // Get every product in one category. We want products, so we ask the product service.
    @GetMapping("{categoryId}/products")
    public List<Product> getProductsById(@PathVariable int categoryId) {
        // Check that the category exists first
        if (categoryService.getById(categoryId) == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        return productService.listByCategoryId(categoryId);
    }

    // POST /categories (admins only)
    // Add a category. @RequestBody turns the JSON that was sent into a Category.
    @PostMapping("")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Category> addCategory(@RequestBody Category category) {
        Category saved = categoryService.create(category);

        // Send back 201 Created, with the new category
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /categories/1 (admins only)
    // Change a category. The URL says which one, and the body has the new details.
    @PutMapping("{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Category updateCategory(@PathVariable int id, @RequestBody Category category) {
        // Check that it exists before changing it
        if (categoryService.getById(id) == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        return categoryService.update(id, category);
    }

    // DELETE /categories/1 (admins only)
    // Delete a category
    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable int id) {
        // Check that it exists before deleting it
        if (categoryService.getById(id) == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        categoryService.delete(id);

        // Send back 204, which means it worked and there's nothing to show
        return ResponseEntity.noContent().build();
    }
}