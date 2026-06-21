package mini_eticaret.cart;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mini_eticaret.cart.dto.AddToCartRequest;
import mini_eticaret.cart.dto.CartResponse;
import mini_eticaret.cart.dto.UpdateQuantityRequest;
import mini_eticaret.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartResponse>> addToCart(
            @Valid @RequestBody AddToCartRequest request,
            HttpServletRequest httpRequest) {

        Long userId = (Long) httpRequest.getAttribute("userId");
        CartResponse response = cartService.addToCart(userId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Ürün sepete eklendi"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart(HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        CartResponse response = cartService.getCart(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Sepet getirildi"));
    }

    @DeleteMapping("/items/{variantId}")
    public ResponseEntity<ApiResponse<CartResponse>> removeFromCart(
            @PathVariable Long variantId,
            HttpServletRequest httpRequest) {

        Long userId = (Long) httpRequest.getAttribute("userId");
        CartResponse response = cartService.removeFromCart(userId, variantId);
        return ResponseEntity.ok(ApiResponse.success(response, "Ürün sepetten çıkarıldı"));
    }

    @PutMapping("/items/{variantId}")
    public ResponseEntity<ApiResponse<CartResponse>> updateQuantity(
            @PathVariable Long variantId,
            @Valid @RequestBody UpdateQuantityRequest request,
            HttpServletRequest httpRequest) {

        Long userId = (Long) httpRequest.getAttribute("userId");
        CartResponse response = cartService.updateQuantity(userId, variantId, request.getQuantity());
        return ResponseEntity.ok(ApiResponse.success(response, "Adet güncellendi"));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearCart(HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        cartService.clearCart(userId);
        return ResponseEntity.ok(ApiResponse.success(null, "Sepet temizlendi"));
    }
}