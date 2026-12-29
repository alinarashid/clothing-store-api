package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Order;
import org.yearup.models.ShoppingCart;
import org.yearup.models.Profile;
import java.time.LocalDateTime;
import org.yearup.models.OrderLineItem;
import org.yearup.models.ShoppingCartItem;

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

    // Turn the user's cart into an order.
    // If any step fails, nothing is saved.
    @Transactional
    public Order checkout(int userId)
    {
        // Get everything in the user's cart
        ShoppingCart cart = shoppingCartService.getByUserId(userId);

        // You can't check out with an empty cart
        if (cart.getItems().isEmpty())
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Your cart is empty.");
        }
        // Get the user's profile, because it has their address
        Profile profile = profileService.getByUserId(userId);

        // Start a new order and fill it in
        Order order = new Order();
        order.setUserId(userId);
        order.setDate(LocalDateTime.now());
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());

        // Save the order first, so MySQL gives it an order number
        order = orderRepository.save(order);

        // Save each product in the cart as one line on the order
        for (ShoppingCartItem item : cart.getItems().values())
        {
            OrderLineItem line = new OrderLineItem();
            line.setOrderId(order.getOrderId());
            line.setProductId(item.getProductId());
            line.setSalesPrice(item.getProduct().getPrice());
            line.setQuantity(item.getQuantity());

            orderLineItemRepository.save(line);
        }

        // The order is saved, so empty the cart
        shoppingCartService.clearCart(userId);

        // Give back the finished order
        return order;    }


}