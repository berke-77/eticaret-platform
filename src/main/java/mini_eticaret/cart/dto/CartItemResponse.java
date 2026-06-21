package mini_eticaret.cart.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemResponse {

    private Long productId;
    private Long variantId;
    private String productName;
    private String variantInfo;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal subtotal;
}