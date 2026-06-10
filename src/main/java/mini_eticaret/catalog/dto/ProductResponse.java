package mini_eticaret.catalog.dto;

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
public class ProductResponse {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String slug;
    private Boolean active;
    private Long categoryId;
    private String categoryName;
    private Long sellerId;
    private String sellerName;
    private List<VariantResponse> variants;
}