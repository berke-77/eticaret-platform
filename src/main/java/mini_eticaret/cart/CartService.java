package mini_eticaret.cart;

import lombok.RequiredArgsConstructor;
import mini_eticaret.cart.dto.AddToCartRequest;
import mini_eticaret.cart.dto.CartItemResponse;
import mini_eticaret.cart.dto.CartResponse;
import mini_eticaret.catalog.ProductVariant;
import mini_eticaret.catalog.ProductVariantRepository;
import mini_eticaret.common.exception.ResourceNotFoundException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ProductVariantRepository productVariantRepository;

    public CartResponse addToCart(Long userId, AddToCartRequest request) {

        Cart cart = getOrCreateCart(userId);

        ProductVariant variant = productVariantRepository.findById(request.getVariantId())
                .orElseThrow(() -> new ResourceNotFoundException("Varyant", request.getVariantId()));

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getVariantId().equals(request.getVariantId()))
                .findFirst();

        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(existingItem.get().getQuantity() + request.getQuantity());
        } else {
            CartItem newItem = CartItem.builder()
                    .productId(variant.getProduct().getId())
                    .variantId(variant.getId())
                    .productName(variant.getProduct().getName())
                    .variantInfo(variant.getSize() + ", " + variant.getColor())
                    .quantity(request.getQuantity())
                    .price(variant.getPrice() != null ? variant.getPrice() : variant.getProduct().getPrice())
                    .build();
            cart.getItems().add(newItem);
        }

        saveCart(userId, cart);

        return toResponse(cart);
    }

    public CartResponse getCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return toResponse(cart);
    }

    public CartResponse removeFromCart(Long userId, Long variantId) {

        Cart cart = getOrCreateCart(userId);

        cart.getItems().removeIf(item -> item.getVariantId().equals(variantId));

        saveCart(userId, cart);

        return toResponse(cart);
    }

    public CartResponse updateQuantity(Long userId, Long variantId, Integer quantity) {

        Cart cart = getOrCreateCart(userId);

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getVariantId().equals(variantId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Sepet öğesi", variantId));

        item.setQuantity(quantity);

        saveCart(userId, cart);

        return toResponse(cart);
    }

    public void clearCart(Long userId) {
        String key = "cart:user:" + userId;
        redisTemplate.delete(key);
    }

    private Cart getOrCreateCart(Long userId) {
        String key = "cart:user:" + userId;
        Cart cart = (Cart) redisTemplate.opsForValue().get(key);

        if (cart == null) {
            cart = Cart.builder()
                    .userId(userId)
                    .items(new ArrayList<>())
                    .build();
        }
        return cart;
    }

    private void saveCart(Long userId, Cart cart) {
        String key = "cart:user:" + userId;
        redisTemplate.opsForValue().set(key, cart, Duration.ofHours(24));
    }

    private CartResponse toResponse(Cart cart) {

        List<CartItemResponse> itemResponses = cart.getItems().stream()
                .map(item -> CartItemResponse.builder()
                        .productId(item.getProductId())
                        .variantId(item.getVariantId())
                        .productName(item.getProductName())
                        .variantInfo(item.getVariantInfo())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .subtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                        .build())
                .collect(Collectors.toList());

        BigDecimal totalPrice = itemResponses.stream()
                .map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Integer totalItemCount = cart.getItems().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();

        return CartResponse.builder()
                .userId(cart.getUserId())
                .items(itemResponses)
                .totalPrice(totalPrice)
                .totalItemCount(totalItemCount)
                .build();
    }
}