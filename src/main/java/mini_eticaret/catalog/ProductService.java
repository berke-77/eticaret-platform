package mini_eticaret.catalog;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import mini_eticaret.catalog.dto.CreateProductRequest;
import mini_eticaret.catalog.dto.ProductResponse;
import mini_eticaret.catalog.dto.VariantResponse;
import mini_eticaret.common.exception.ResourceNotFoundException;
import mini_eticaret.common.util.SlugUtils;
import mini_eticaret.user.User;
import mini_eticaret.user.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request, String sellerEmail) {

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Kategori", request.getCategoryId()));

        User seller = userRepository.findByEmail(sellerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı", sellerEmail));

        String slug = SlugUtils.generate(request.getName());

        if (productRepository.findBySlug(slug).isPresent()) {
            throw new IllegalArgumentException("Bu isimde bir ürün var");
        }

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .slug(slug)
                .category(category)
                .seller(seller)
                .active(true)
                .build();

        Product saved = productRepository.save(product);

        if (request.getVariants() != null && !request.getVariants().isEmpty()) {
            List<ProductVariant> variants = request.getVariants().stream()
                    .map(v -> ProductVariant.builder()
                            .product(saved)
                            .size(v.getSize())
                            .color(v.getColor())
                            .stock(v.getStock())
                            .price(v.getPrice())
                            .build())
                    .collect(Collectors.toList());
            productVariantRepository.saveAll(variants);
            saved.setVariants(variants);
        }

        return toResponse(saved);
    }

    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<ProductResponse> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ürün", id));
        return toResponse(product);
    }

    public ProductResponse getProductBySlug(String slug) {
        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Ürün", slug));
        return toResponse(product);
    }

    private ProductResponse toResponse(Product product) {
        List<VariantResponse> variants = product.getVariants() != null
                ? product.getVariants().stream()
                .map(v -> VariantResponse.builder()
                        .id(v.getId())
                        .size(v.getSize())
                        .color(v.getColor())
                        .stock(v.getStock())
                        .price(v.getPrice())
                        .build())
                .collect(Collectors.toList())
                : List.of();

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .slug(product.getSlug())
                .active(product.getActive())
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .sellerId(product.getSeller().getId())
                .sellerName(product.getSeller().getFirstName() + " " + product.getSeller().getLastName())
                .variants(variants)
                .build();
    }
}