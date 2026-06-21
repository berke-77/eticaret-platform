package mini_eticaret.cart.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateQuantityRequest {

    @NotNull(message = "Adet boş olamaz")
    @Positive(message = "Adet pozitif olmalı")
    private Integer quantity;
}