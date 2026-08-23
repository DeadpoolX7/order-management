package com.example.ordermanagement.cart;

import com.example.ordermanagement.cart.dto.CartItemForm;
import com.example.ordermanagement.inventory.InventoryService;
import com.example.ordermanagement.product.Product;
import com.example.ordermanagement.product.ProductRepository;
import com.example.ordermanagement.user.User;
import com.example.ordermanagement.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final InventoryService inventoryService;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            InventoryService inventoryService
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.inventoryService = inventoryService;
    }

    @Transactional
    public Cart getOrCreateCart(Long userId) {

        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {

                    User user = userRepository.findById(userId)
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "User not found"
                                    )
                            );

                    Cart cart = new Cart();
                    cart.setUser(user);

                    return cartRepository.save(cart);
                });
    }

    @Transactional(readOnly = true)
    public Cart getCart(Long userId) {

        return cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Cart not found"
                        )
                );
    }

    public void addItem(
            Long userId,
            CartItemForm form
    ) {

        if (form.getQuantity() == null ||
                form.getQuantity() < 1) {

            throw new IllegalArgumentException(
                    "Quantity must be at least 1"
            );
        }

        Product product = productRepository
                .findById(form.getProductId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Product not found"
                        )
                );

        Cart cart = getOrCreateCart(userId);

        CartItem existingItem =
                cartItemRepository
                        .findByCartIdAndProductId(
                                cart.getId(),
                                product.getId()
                        )
                        .orElse(null);

        int existingQuantity =
                existingItem == null
                        ? 0
                        : existingItem.getQuantity();

        int requestedTotal =
                existingQuantity + form.getQuantity();

        int availableQuantity =
                inventoryService.getAvailableQuantity(
                        product.getId()
                );

        if (requestedTotal > availableQuantity) {
            throw new IllegalArgumentException(
                    "Only "
                            + availableQuantity
                            + " units are currently available"
            );
        }

        if (existingItem != null) {

            existingItem.increaseQuantity(
                    form.getQuantity()
            );

            cartItemRepository.save(existingItem);

        } else {

            CartItem cartItem = new CartItem();

            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(form.getQuantity());

            cart.addItem(cartItem);

            cartItemRepository.save(cartItem);
        }
    }

    public void updateItem(
            Long userId,
            Long productId,
            int quantity
    ) {

        if (quantity < 1) {
            throw new IllegalArgumentException(
                    "Quantity must be at least 1"
            );
        }

        Cart cart = getCart(userId);

        CartItem item =
                cartItemRepository
                        .findByCartIdAndProductId(
                                cart.getId(),
                                productId
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Product is not in your cart"
                                )
                        );

        int availableQuantity =
                inventoryService.getAvailableQuantity(
                        productId
                );

        if (quantity > availableQuantity) {
            throw new IllegalArgumentException(
                    "Only "
                            + availableQuantity
                            + " units are currently available"
            );
        }

        item.setQuantity(quantity);

        cartItemRepository.save(item);
    }

    public void removeItem(
            Long userId,
            Long productId
    ) {

        Cart cart = getCart(userId);

        cartItemRepository.deleteByCartIdAndProductId(
                cart.getId(),
                productId
        );
    }

    public void clearCart(Long userId) {

        Cart cart = getCart(userId);

        cart.getItems().clear();

        cartRepository.save(cart);
    }
}