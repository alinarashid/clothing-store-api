package org.yearup.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Order;
import org.yearup.models.User;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.security.Principal;

// Handles checkout requests from the website
@RestController
@RequestMapping("orders")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class OrdersController
{
    private final OrderService orderService;
    private final UserService userService;

    public OrdersController(OrderService orderService, UserService userService)
    {
        this.orderService = orderService;
        this.userService = userService;
    }

    // Check out: turn the logged-in user's cart into an order
    @PostMapping
    public Order checkout(Principal principal)
    {
        // Find out who is logged in
        User user = userService.getByUserName(principal.getName());

        // Create the order and send it back
        return orderService.checkout(user.getId());
    }
}