package org.yearup.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;

// ShoppingCartController: takes every request that starts with /cart.
//
// What it does: view the cart, add, change the quantity, remove one product, and clear.
// Who can use it: anyone who is logged in, and they only ever see their own cart.
// The path:     Request -> ShoppingCartController -> ShoppingCartService -> Repository -> MySQL
//
// Every method does the same two things:
//   1. Find out who is logged in. Principal holds the username from their token.
//   2. Ask the service to do the work, and send back the whole cart.
@RestController
@RequestMapping("cart")
@CrossOrigin
// This is on the class, so it covers every method below. Not logged in means a 401.
@PreAuthorize("isAuthenticated()")
public class ShoppingCartController
{
    // The services this controller asks for help
    private ShoppingCartService shoppingCartService;
    private UserService userService;

    // Spring hands us both services when the app starts
    @Autowired
    public ShoppingCartController(ShoppingCartService shoppingCartService,UserService userService){
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }

    // GET /cart
    // View the cart
    @GetMapping("")
    public ShoppingCart getCart(Principal principal)
    {
        // Use the username to find the user, so we have their ID
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        return shoppingCartService.getByUserId(userId);
    }

    // POST /cart/products/15
    // Add one of product 15 to the cart
    @PostMapping("products/{productId}")
    public ResponseEntity<ShoppingCart> addProduct(@PathVariable int productId, Principal principal)
    {
        // Find out who is logged in
        User user = userService.getByUserName(principal.getName());

        // Add the product to their cart
        ShoppingCart cart = shoppingCartService.addProduct(user.getId(), productId);

        // Send back 201 Created, with the updated cart
        return ResponseEntity.status(HttpStatus.CREATED).body(cart);
    }

    // PUT /cart/products/15
    // Set the quantity of product 15. The body has the new number, like { "quantity": 5 }
    @PutMapping("products/{productId}")
    public ShoppingCart updateProduct(@PathVariable int productId, @RequestBody ShoppingCartItem item, Principal principal)
    {
        // Find out who is logged in
        User user = userService.getByUserName(principal.getName());

        return shoppingCartService.updateQuantity(user.getId(), productId, item.getQuantity());
    }

    // DELETE /cart/products/15
    // Remove only product 15 from the cart
    @DeleteMapping("products/{productId}")
    public ShoppingCart removeProduct(@PathVariable int productId, Principal principal)
    {
        // Find out who is logged in
        User user = userService.getByUserName(principal.getName());

        return shoppingCartService.removeProduct(user.getId(), productId);
    }

    // DELETE /cart
    // Remove everything from the cart
    @DeleteMapping("")
    public ShoppingCart clearCart(Principal principal)
    {
        // Find out who is logged in
        User user = userService.getByUserName(principal.getName());

        return shoppingCartService.clearCart(user.getId());
    }
}