package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// ProductServiceTest: proves that my two bug fixes work.
//
// What it does: checks that search finds every product, and that update saves the stock.
// How it works: it uses a small test database, so the real store is never touched.

// Sets up only the database parts of Spring
@DataJpaTest
// Fills the test database with sample products before each test
@Sql(scripts = "classpath:test-insert-data.sql")
class ProductServiceTest
{
    // There's no constructor here, so @Autowired is needed to get the repository
    @Autowired
    private ProductRepository productRepository;

    // Bug 1: search used to leave out products that weren't featured
    @Test
    public void search_shouldReturn_nonFeaturedProductsToo()
    {
        // Arrange: make the service we want to test
        ProductService productService = new ProductService(productRepository);

        // Act: search category 1 with no other filters
        List<Product> results = productService.search(1, null, null, null);

        // Assert: category 1 has 3 products, but only 1 is featured.
        // With the bug, this would find 1 instead of 3.
        assertEquals(3, results.size());
    }

    // Bug 2: update used to ignore the new stock number
    @Test
    public void update_shouldSave_newStock()
    {
        // Arrange: pick a product, and make a new version with a stock of 99
        ProductService productService = new ProductService(productRepository);
        int id = productRepository.findByCategoryId(1).get(0).getProductId();
        Product changes = new Product(0, "Smartphone", new BigDecimal("499.99"), 1,
                "A smartphone.", "Black", 99, false, "smartphone.jpg");

        // Act: save the changes
        productService.update(id, changes);

        // Assert: the stock is now 99
        assertEquals(99, productService.getById(id).getStock());
    }
}