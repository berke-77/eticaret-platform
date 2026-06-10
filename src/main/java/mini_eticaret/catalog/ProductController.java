package mini_eticaret.catalog;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mini_eticaret.catalog.dto.CreateProductRequest;
import mini_eticaret.catalog.dto.ProductResponse;
import mini_eticaret.common.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody CreateProductRequest request,
            Authentication authentication) {

        String email = authentication.getName();
        ProductResponse response = productService.createProduct(request, email);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Ürün oluşturuldu"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProducts(
            @RequestParam(required = false) Long categoryId) {

        List<ProductResponse> response = categoryId != null
                ? productService.getProductsByCategory(categoryId)
                : productService.getAllProducts();

        return ResponseEntity.ok(ApiResponse.success(response, "Ürünler listelendi"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(
            @PathVariable Long id) {

        ProductResponse response = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Ürün bulundu"));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductBySlug(
            @PathVariable String slug) {

        ProductResponse response = productService.getProductBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(response, "Ürün bulundu"));
    }
}