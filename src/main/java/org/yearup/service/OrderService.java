package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;

// Turns a customer's cart into an order
@Service
public class OrderService
{
    // Checkout needs the cart, the address, and somewhere to save the order
    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;
    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;

    // Spring hands us all four when the app starts
    public OrderService(ShoppingCartService shoppingCartService,
                        ProfileService profileService,
                        OrderRepository orderRepository,
                        OrderLineItemRepository orderLineItemRepository)
    {
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
    }
}