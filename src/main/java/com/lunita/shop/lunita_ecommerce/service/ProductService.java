package com.lunita.shop.lunita_ecommerce.service;

import com.lunita.shop.lunita_ecommerce.exceptions.ProductNotAvailableException;
import com.lunita.shop.lunita_ecommerce.exceptions.ProductOperationException;
import com.lunita.shop.lunita_ecommerce.exceptions.ResourceNotFoundException;
import com.lunita.shop.lunita_ecommerce.exceptions.ValidationException;
import com.lunita.shop.lunita_ecommerce.model.Product;
import com.lunita.shop.lunita_ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    public Page<Product> getAllProducts(Pageable pageable, String search, String category,
                                        BigDecimal minPrice, BigDecimal maxPrice, Boolean active) {
        Specification<Product> spec = Specification.not(null);

        if (active != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("active"), active));
        } else {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("active"), true));
        }

        if (search != null && !search.isEmpty()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("name")), "%" + search.toLowerCase() + "%"));
        }

        if (category != null && !category.isEmpty()) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(cb.lower(root.get("category")), category.toLowerCase()));
        }

        if (minPrice != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("price"), minPrice));
        }

        if (maxPrice != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("price"), maxPrice));
        }

        return productRepository.findAll(spec, pageable);
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findByIdAndActiveTrue(id);
    }

    public Product getActiveProductById(Long id) {
        return productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ProductNotAvailableException(id));
    }

    public Product createProduct(Product product) {
        // Validaciones antes de crear el producto
        validateProduct(product);

        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product productDetails) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));

        // Validar que el producto esté activo para actualización
        if (!product.getActive()) {
            throw new ProductOperationException("No se puede actualizar un producto inactivo");
        }

        // Validaciones antes de actualizar
        validateProduct(productDetails);

        product.setName(productDetails.getName());
        product.setCategory(productDetails.getCategory());
        product.setDescription(productDetails.getDescription());
        product.setPrice(productDetails.getPrice());
        product.setStock(productDetails.getStock());
        product.setActive(productDetails.getActive());

        if (productDetails.getImages() != null) {
            product.setImages(productDetails.getImages());
        }

        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));

        // Validar que el producto esté activo para eliminación
        if (!product.getActive()) {
            throw new ProductOperationException("El producto ya está inactivo");
        }

        product.setActive(false);
        productRepository.save(product);
    }

    public void permanentDeleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));
        productRepository.delete(product);
    }

    public List<Product> getLowStockProducts(Integer threshold) {
        if (threshold == null || threshold < 0) {
            throw new ValidationException("threshold", "El umbral de stock debe ser un número positivo");
        }

        return productRepository.findByStockLessThan(threshold);
    }

    public long countActiveProducts() {
        return productRepository.countByActiveTrue();
    }

    public Product activateProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));

        if (product.getActive()) {
            throw new ProductOperationException("El producto ya está activo");
        }

        product.setActive(true);
        return productRepository.save(product);
    }

    public Product updateProductStock(Long id, Integer newStock) {
        if (newStock == null || newStock < 0) {
            throw new ValidationException("stock", "El stock debe ser un número positivo");
        }

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));

        product.setStock(newStock);
        return productRepository.save(product);
    }

    private void validateProduct(Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new ValidationException("name", "El nombre del producto es obligatorio");
        }

        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("price", "El precio debe ser un valor positivo");
        }

        if (product.getStock() == null || product.getStock() < 0) {
            throw new ValidationException("stock", "El stock debe ser un número positivo");
        }

        if (product.getCategory() == null || product.getCategory().trim().isEmpty()) {
            throw new ValidationException("category", "La categoría es obligatoria");
        }

        // Validar formato de precio
        if (product.getPrice().scale() > 2) {
            throw new ValidationException("price", "El precio no puede tener más de 2 decimales");
        }
    }

    public List<Product> getProductsByCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new ValidationException("category", "La categoría no puede estar vacía");
        }

        return productRepository.findByCategoryIgnoreCaseAndActiveTrue(category);
    }



    public boolean isProductAvailable(Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new ValidationException("quantity", "La cantidad debe ser mayor a 0");
        }

        return productRepository.findById(productId)
                .map(product -> product.getActive() && product.getStock() >= quantity)
                .orElse(false);
    }
}