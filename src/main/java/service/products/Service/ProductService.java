package service.products.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import service.products.DTOs.CreateProductRequest;
import service.products.DTOs.ProductResponseDTO;
import service.products.Exceptions.ProductNotFoundException;
import service.products.Model.Product;
import service.products.Repository.ProductRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public ProductResponseDTO createProduct(CreateProductRequest request) {
        log.info("Creating product with code:{}", request.getProductCode());
        if (productRepository.existsByProductCode(request.getProductCode())) {
            throw new IllegalArgumentException("Product with code " + request.getProductCode() +
                    " already exists");
        }

        Product product = new Product();
        product.setProductCode(request.getProductCode());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(request.getCategory());
        product.setAvailable(request.getAvailable());

        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with ID: {}", savedProduct.getId());

        return convertToDTO(savedProduct);
    }
    public List<ProductResponseDTO> getAllProducts() {
        log.info("Fetching all products");
        return productRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ProductResponseDTO getProductById(Long id) {
        log.info("Fetching product with ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));
        return convertToDTO(product);
    }

    public ProductResponseDTO getProductByCode(String productCode) {
        log.info("Fetching product with code: {}", productCode);
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with code: " + productCode));
        return convertToDTO(product);
    }

    public List<ProductResponseDTO> getProductsByCategory(String category) {
        log.info("Fetching products by category: {}", category);
        return productRepository.findByCategory(category)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public void deleteProduct(Long id) {
        log.info("Deleting product with ID: {}", id);
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException("Product not found with ID: " + id);
        }
        productRepository.deleteById(id);
        log.info("Product deleted successfully with ID: {}", id);
    }

    // Method for Order Service to validate product
    public boolean isProductAvailable(String productCode) {
        log.info("Checking availability for product code: {}", productCode);
        return productRepository.findByProductCode(productCode)
                .map(Product::getAvailable)
                .orElse(false);
    }

    private ProductResponseDTO convertToDTO(Product product) {
        return new ProductResponseDTO(
                product.getId(),
                product.getProductCode(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory(),
                product.getAvailable(),
                product.getCreatedDate(),
                product.getUpdatedDate()
        );
    }
}

