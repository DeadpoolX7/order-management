package com.example.ordermanagement.cart;

import com.example.ordermanagement.cart.dto.CartItemForm;
import com.example.ordermanagement.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public String viewCart(
            @AuthenticationPrincipal UserPrincipal principal,
            Model model
    ) {

        Long userId = principal.getId();

        Cart cart;

        try {
            cart = cartService.getCart(userId);
        } catch (IllegalArgumentException exception) {
            cart = cartService.getOrCreateCart(userId);
        }

        model.addAttribute("cart", cart);

        return "cart/view";
    }

    @PostMapping("/items")
    public String addItem(
            @AuthenticationPrincipal UserPrincipal principal,

            @Valid
            @ModelAttribute("cartItemForm")
            CartItemForm form,

            BindingResult bindingResult,
            Model model
    ) {

        if (bindingResult.hasErrors()) {

            model.addAttribute(
                    "cart",
                    cartService.getOrCreateCart(
                            principal.getId()
                    )
            );

            return "cart/view";
        }

        try {

            cartService.addItem(
                    principal.getId(),
                    form
            );

        } catch (IllegalArgumentException exception) {

            model.addAttribute(
                    "cart",
                    cartService.getOrCreateCart(
                            principal.getId()
                    )
            );

            model.addAttribute(
                    "cartError",
                    exception.getMessage()
            );

            return "cart/view";
        }

        return "redirect:/cart";
    }

    @PostMapping("/items/{productId}")
    public String updateItem(
            @AuthenticationPrincipal UserPrincipal principal,

            @PathVariable Long productId,

            @RequestParam int quantity
    ) {

        try {

            cartService.updateItem(
                    principal.getId(),
                    productId,
                    quantity
            );

        } catch (IllegalArgumentException exception) {

            return "redirect:/cart?error="
                    + exception.getMessage();
        }

        return "redirect:/cart";
    }

    @PostMapping("/items/{productId}/remove")
    public String removeItem(
            @AuthenticationPrincipal UserPrincipal principal,

            @PathVariable Long productId
    ) {

        cartService.removeItem(
                principal.getId(),
                productId
        );

        return "redirect:/cart";
    }
}