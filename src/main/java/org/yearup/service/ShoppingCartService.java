package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.support.GroovyWebApplicationContext;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    // Builds and returns the shopping cart for one user.
    // The database only stores product IDs and quantities,
    // so we look up each full product before sending the cart back.
    public ShoppingCart getByUserId(int userId)
    {

        // Start with the empty cart
        ShoppingCart cart = new ShoppingCart();

        // Get all the items this user saved - each row has a productid and quantity
        List <CartItem> rows = shoppingCartRepository.findByUserId(userId);

        // Go through the saved items one at a time
        for (CartItem row : rows)
        {
            // Use the product ID to find the full product (name, price,image)
            Product product = productService.getById(row.getProductId());

            // Create a cart item that holds the products and its quantity
            ShoppingCartItem item = new ShoppingCartItem();
            item.setProduct(product);
            item.setQuantity(row.getQuantity());

            // Add that item to the cart
            cart.add(item);

        }

        // Return the finished cart - empty if the user has no saved items
        return cart;

    }

    // Add a product to the cart
    public ShoppingCart addProduct(int userId, int productId)
    {
        // Look for this product in the user's cart
        CartItem item = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (item == null)
        {
            // Not in the cart yet, so make a new row (quantity starts at 1)
            item = new CartItem();
            item.setUserId(userId);
            item.setProductId(productId);
        }
        else
        {
            // Already in the cart, so add 1 more
            item.setQuantity(item.getQuantity() + 1);
        }

        // Save it and return the updated cart
        shoppingCartRepository.save(item);
        return getByUserId(userId);
    }

    // Remove everything from the user's cart
    @Transactional
    public ShoppingCart clearCart(int userId)
    {
        shoppingCartRepository.deleteByUserId(userId);
        return getByUserId(userId);
    }

    // Change the quantity of a product that's already in the cart
    public ShoppingCart updateQuantity(int userId, int productId, int quantity)
    {
        CartItem item = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        // Only update it if it's in the cart
        if (item != null)
        {
            if (quantity <= 0)
            {
                // Nothing left, so remove it from the cart
                shoppingCartRepository.delete(item);
            }
            else
            {
                // Save the new quantity
                item.setQuantity(quantity);
                shoppingCartRepository.save(item);
            }
        }

        return getByUserId(userId);
    }

    // Remove one product from the user's cart
    public ShoppingCart removeProduct(int userId, int productId)
    {
        return updateQuantity(userId, productId, 0);
    }
}
