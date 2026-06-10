package mini_eticaret.catalog.dto;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class CreateVariantRequest {

    private String size;
    private String color;
    private Integer stock;
    private BigDecimal price;
}