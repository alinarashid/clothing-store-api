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

@DataJpaTest
@Sql(scripts = "classpath:test-insert-data.sql")
class ProductServiceTest
{
    @Autowired
    private ProductRepository productRepository;

    @Test
    public void search_shouldReturn_nonFeaturedProductsToo()
    {
        // Arrange
        ProductService productService = new ProductService(productRepository);

        // Act
        List<Product> results = productService.search(1, null, null, null);

        // Assert
        assertEquals(3, results.size());
    }

    @Test
    public void update_shouldSave_newStock()
    {
        // Arrange
        ProductService productService = new ProductService(productRepository);
        int id = productRepository.findByCategoryId(1).get(0).getProductId();
        Product changes = new Product(0, "Smartphone", new BigDecimal("499.99"), 1,
                "A smartphone.", "Black", 99, false, "smartphone.jpg");

        // Act
        productService.update(id, changes);

        // Assert
        assertEquals(99, productService.getById(id).getStock());
    }
}