package com.foodbook.service;

import com.foodbook.exception.BadRequestException;
import com.foodbook.exception.ResourceNotFoundException;
import com.foodbook.model.dto.cart.AddToCartRequest;
import com.foodbook.model.dto.cart.CartDTO;
import com.foodbook.model.dto.cart.CartItemDTO;
import com.foodbook.model.dto.cart.UpdateCartItemRequest;
import com.foodbook.model.entity.Cart;
import com.foodbook.model.entity.CartItem;
import com.foodbook.model.entity.MenuItem;
import com.foodbook.model.entity.Restaurant;
import com.foodbook.model.entity.User;
import com.foodbook.repository.CartItemRepository;
import com.foodbook.repository.CartRepository;
import com.foodbook.repository.MenuItemRepository;
import com.foodbook.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final AuthService authService;

    public CartDTO getCart() {
        User user = authService.getCurrentUserEntity();
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElse(createEmptyCart(user));
        return mapToCartDTO(cart);
    }

    @Transactional
    public CartDTO addToCart(AddToCartRequest request) {
        User user = authService.getCurrentUserEntity();
        MenuItem menuItem = menuItemRepository.findByIdWithCategoryAndRestaurant(request.getMenuItemId())
                .orElseThrow(() -> new ResourceNotFoundException("MenuItem", "id", request.getMenuItemId()));

        if (!menuItem.getIsAvailable()) {
            throw new BadRequestException("This item is currently not available");
        }

        Restaurant targetRestaurant = menuItem.getCategory().getRestaurant();

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseGet(() -> createNewCart(user, targetRestaurant));

        if (cart.getRestaurant() != null && !cart.getRestaurant().getId().equals(targetRestaurant.getId())) {
            cartItemRepository.deleteByCartId(cart.getId());
            cart.setRestaurant(targetRestaurant);
        }

        Optional<CartItem> existingItem = cartItemRepository
                .findByCartIdAndMenuItemId(cart.getId(), request.getMenuItemId());

        if (existingItem.isPresent()) {
            CartItem cartItem = existingItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + request.getQuantity());
            if (request.getSpecialInstructions() != null) {
                cartItem.setSpecialInstructions(request.getSpecialInstructions());
            }
            cartItemRepository.save(cartItem);
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .menuItem(menuItem)
                    .quantity(request.getQuantity())
                    .price(menuItem.getPrice())
                    .specialInstructions(request.getSpecialInstructions())
                    .build();
            cartItemRepository.save(newItem);
        }

        return getCart();
    }

    @Transactional
    public CartDTO updateCartItem(Long itemId, UpdateCartItemRequest request) {
        User user = authService.getCurrentUserEntity();
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", itemId));

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Cart item does not belong to your cart");
        }

        cartItem.setQuantity(request.getQuantity());
        if (request.getSpecialInstructions() != null) {
            cartItem.setSpecialInstructions(request.getSpecialInstructions());
        }

        cartItemRepository.save(cartItem);
        return getCart();
    }

    @Transactional
    public CartDTO removeFromCart(Long itemId) {
        User user = authService.getCurrentUserEntity();
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", itemId));

        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Cart item does not belong to your cart");
        }

        cartItemRepository.delete(cartItem);

        List<CartItem> remainingItems = cartItemRepository.findByCartId(cart.getId());
        if (remainingItems.isEmpty()) {
            cart.setRestaurant(null);
            cartRepository.save(cart);
        }

        return getCart();
    }

    @Transactional
    public void clearCart() {
        User user = authService.getCurrentUserEntity();
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        cartItemRepository.deleteByCartId(cart.getId());
        cart.setRestaurant(null);
        cartRepository.save(cart);
    }

    private Cart createEmptyCart(User user) {
        Cart cart = Cart.builder()
                .user(user)
                .build();
        return cartRepository.save(cart);
    }

    private Cart createNewCart(User user, Restaurant restaurant) {
        Cart cart = Cart.builder()
                .user(user)
                .restaurant(restaurant)
                .build();
        return cartRepository.save(cart);
    }

    private CartDTO mapToCartDTO(Cart cart) {
        List<CartItemDTO> items = cartItemRepository.findByCartId(cart.getId()).stream()
                .map(this::mapToCartItemDTO)
                .collect(Collectors.toList());

        double subtotal = items.stream()
                .mapToDouble(CartItemDTO::getItemTotal)
                .sum();

        double deliveryFee = cart.getRestaurant() != null ? cart.getRestaurant().getDeliveryFee() : 0.0;

        return CartDTO.builder()
                .id(cart.getId())
                .userId(cart.getUser().getId())
                .restaurantId(cart.getRestaurant() != null ? cart.getRestaurant().getId() : null)
                .restaurantName(cart.getRestaurant() != null ? cart.getRestaurant().getName() : null)
                .deliveryFee(deliveryFee)
                .items(items)
                .subtotal(subtotal)
                .totalItems(items.stream().mapToInt(CartItemDTO::getQuantity).sum())
                .total(subtotal + deliveryFee)
                .build();
    }

    private CartItemDTO mapToCartItemDTO(CartItem item) {
        MenuItem menuItem = item.getMenuItem();
        return CartItemDTO.builder()
                .id(item.getId())
                .menuItemId(menuItem.getId())
                .name(menuItem.getName())
                .description(menuItem.getDescription())
                .price(item.getPrice())
                .imageUrl(menuItem.getImageUrl())
                .quantity(item.getQuantity())
                .specialInstructions(item.getSpecialInstructions())
                .itemTotal(item.getPrice() * item.getQuantity())
                .build();
    }
}
