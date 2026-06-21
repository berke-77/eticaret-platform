package mini_eticaret.cart.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {

    private Long userId;
    private List<CartItemResponse> items;
    private BigDecimal totalPrice;
    private Integer totalItemCount;
}