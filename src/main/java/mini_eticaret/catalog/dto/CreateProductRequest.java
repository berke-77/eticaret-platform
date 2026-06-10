package mini_eticaret.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class CreateProductRequest {

    @NotBlank(message = "Ürün adı boş olamaz")
    private String name;

    @NotBlank(message = "Açıklama boş olamaz")
    private String description;

    @NotNull(message = "Fiyat boş olamaz")
    @Positive(message = "Fiyat pozitif olmalı")
    private BigDecimal price;

    @NotNull(message = "Kategori seçilmeli")
    private Long categoryId;

    private List<CreateVariantRequest> variants;
}