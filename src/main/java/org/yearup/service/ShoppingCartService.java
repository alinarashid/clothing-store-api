package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// ShoppingCartService: everything the store can do with a cart.
//
// What it does: view the cart, add, change the quantity, remove one product, and clear.
// The path:     Controller -> ShoppingCartService -> Repository -> MySQL
//
// The three cart classes:
//   CartItem         = one line in the database (user, product number, quantity)
//   ShoppingCartItem = the same line with the full product (name, price, image)
//   ShoppingCart     = the whole cart, with all the items and the total
//
// Every method returns the whole cart, so the website can show the new total.
@Service
public class ShoppingCartService {
    // Finds and saves the cart lines in the database
    private final ShoppingCartRepository shoppingCartRepository;

    // Turns a product number into the full product
    private final ProductService productService;

    // Spring hands us both when the app starts
    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService) {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    // Build the full cart for one user
    public ShoppingCart getByUserId(int userId) {
        // Start with an empty cart
        ShoppingCart cart = new ShoppingCart();

        // Get this user's lines from the database
        List<CartItem> rows = shoppingCartRepository.findByUserId(userId);

        // Go through the lines one at a time.
        // If there are none, the loop never runs and the cart stays empty.
        for (CartItem row : rows) {
            // The line only has a product number, so look up the full product
            Product product = productService.getById(row.getProductId());

            // Put the product and its quantity together
            ShoppingCartItem item = new ShoppingCartItem();
            item.setProduct(product);
            item.setQuantity(row.getQuantity());

            // Add it to the cart
            cart.add(item);
        }

        return cart;
    }

    // Add one of a product to the cart.
    // Look first, then decide: make a new line, or add 1 to the one that's there.
    public ShoppingCart addProduct(int userId, int productId) {

        // You can't add a product that doesn't exist, so send a 404
        if (productService.getById(productId) == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found.");

        // Is this product already in this user's cart? If not, item is null.
        // We check the user too, so we never touch someone else's cart.
        CartItem item = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (item == null) {
            // Not there yet, so make a new line.
            // The quantity starts at 1, which is set in the CartItem class.
            item = new CartItem();
            item.setUserId(userId);
            item.setProductId(productId);
        } else {
            // Already there, so add 1 instead of making a second line
            item.setQuantity(item.getQuantity() + 1);
        }

        // Nothing changes in the database until we save.
        // save() adds a new line, or updates the one that already has an ID.
        shoppingCartRepository.save(item);

        // Build the cart again and return it with the new total
        return getByUserId(userId);
    }

    // Remove everything from the user's cart.
    // @Transactional means all the lines are deleted together, or none of them are.
    @Transactional
    public ShoppingCart clearCart(int userId) {
        shoppingCartRepository.deleteByUserId(userId);

        // Return the cart, which is empty now
        return getByUserId(userId);
    }

    // Set the exact quantity of a product, like changing 2 to 5.
    // This is different from addProduct, which always adds 1.
    public ShoppingCart updateQuantity(int userId, int productId, int quantity)
    {
        // Find the line for this user and product
        CartItem item = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        // You can't change something that isn't in the cart, so send a 404
        if (item == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "That product isn't in your cart.");

        if (quantity <= 0)
        {
            // None left, so remove the line
            shoppingCartRepository.delete(item);
        }
        else
        {
            // Save the new quantity
            item.setQuantity(quantity);
            shoppingCartRepository.save(item);
        }

        return getByUserId(userId);
    }

    // Remove one product from the cart.
    // A quantity of 0 already removes it, so we reuse updateQuantity.
    public ShoppingCart removeProduct(int userId, int productId) {
        return updateQuantity(userId, productId, 0);
    }
}