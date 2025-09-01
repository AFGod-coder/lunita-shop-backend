package com.lunita.shop.lunita_ecommerce.Service;
import com.lunita.shop.lunita_ecommerce.model.Product;
import com.lunita.shop.lunita_ecommerce.repository.ProductRepository;
import com.lunita.shop.lunita_ecommerce.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void getAllProducts_WithAllFilters_ShouldReturnFilteredProducts() {
        Pageable pageable = PageRequest.of(0, 10);
        String search = "camiseta";
        String category = "ROPA";
        BigDecimal minPrice = new BigDecimal("10.00");
        BigDecimal maxPrice = new BigDecimal("100.00");
        Boolean active = true;

        Product product = new Product();
        product.setId(1L);
        product.setName("Camiseta Premium");
        product.setCategory("ROPA");
        product.setPrice(new BigDecimal("29.99"));
        product.setActive(true);

        Page<Product> expectedPage = new PageImpl<>(List.of(product));

        when(productRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expectedPage);

        Page<Product> result = productService.getAllProducts(pageable, search, category, minPrice, maxPrice, active);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Camiseta Premium", result.getContent().get(0).getName());
        verify(productRepository, times(1)).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void getAllProducts_WithSearchOnly_ShouldReturnSearchedProducts() {
        Pageable pageable = PageRequest.of(0, 10);
        String search = "zapatilla";

        Product product = new Product();
        product.setId(1L);
        product.setName("Zapatilla Deportiva");

        Page<Product> expectedPage = new PageImpl<>(List.of(product));

        when(productRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expectedPage);

        // Act
        Page<Product> result = productService.getAllProducts(pageable, search, null, null, null, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Zapatilla Deportiva", result.getContent().get(0).getName());
        verify(productRepository, times(1)).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void getAllProducts_WithCategoryOnly_ShouldReturnCategoryProducts() {
        
        Pageable pageable = PageRequest.of(0, 10);
        String category = "ELECTRONICA";

        Product product = new Product();
        product.setId(1L);
        product.setName("Smartphone");
        product.setCategory("ELECTRONICA");

        Page<Product> expectedPage = new PageImpl<>(List.of(product));

        when(productRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expectedPage);

        // Act
        Page<Product> result = productService.getAllProducts(pageable, null, category, null, null, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("ELECTRONICA", result.getContent().get(0).getCategory());
        verify(productRepository, times(1)).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void getAllProducts_WithPriceRange_ShouldReturnPriceFilteredProducts() {
        
        Pageable pageable = PageRequest.of(0, 10);
        BigDecimal minPrice = new BigDecimal("50.00");
        BigDecimal maxPrice = new BigDecimal("200.00");

        Product product = new Product();
        product.setId(1L);
        product.setName("Tablet");
        product.setPrice(new BigDecimal("149.99"));

        Page<Product> expectedPage = new PageImpl<>(List.of(product));

        when(productRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expectedPage);

        // Act
        Page<Product> result = productService.getAllProducts(pageable, null, null, minPrice, maxPrice, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(new BigDecimal("149.99"), result.getContent().get(0).getPrice());
        verify(productRepository, times(1)).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void getAllProducts_WithActiveFalse_ShouldReturnInactiveProducts() {
        
        Pageable pageable = PageRequest.of(0, 10);
        Boolean active = false;

        Product product = new Product();
        product.setId(1L);
        product.setName("Producto Descontinuado");
        product.setActive(false);

        Page<Product> expectedPage = new PageImpl<>(List.of(product));

        when(productRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expectedPage);

        // Act
        Page<Product> result = productService.getAllProducts(pageable, null, null, null, null, active);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertFalse(result.getContent().get(0).getActive());
        verify(productRepository, times(1)).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void getAllProducts_WithNullActive_ShouldReturnActiveProducts() {
        
        Pageable pageable = PageRequest.of(0, 10);

        Product product = new Product();
        product.setId(1L);
        product.setName("Producto Activo");
        product.setActive(true);

        Page<Product> expectedPage = new PageImpl<>(List.of(product));

        when(productRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expectedPage);

        // Act
        Page<Product> result = productService.getAllProducts(pageable, null, null, null, null, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertTrue(result.getContent().get(0).getActive());
        verify(productRepository, times(1)).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void getProductById_WithExistingActiveProduct_ShouldReturnProduct() {
        
        Long productId = 1L;
        Product product = new Product();
        product.setId(productId);
        product.setName("Test Product");
        product.setActive(true);

        when(productRepository.findByIdAndActiveTrue(productId)).thenReturn(Optional.of(product));

        Optional<Product> result = productService.getProductById(productId);

        assertTrue(result.isPresent());
        assertEquals(productId, result.get().getId());
        assertEquals("Test Product", result.get().getName());
        verify(productRepository, times(1)).findByIdAndActiveTrue(productId);
    }

    @Test
    void getProductById_WithNonExistentProduct_ShouldReturnEmpty() {
        Long productId = 999L;
        when(productRepository.findByIdAndActiveTrue(productId)).thenReturn(Optional.empty());

        Optional<Product> result = productService.getProductById(productId);

        assertFalse(result.isPresent());
        verify(productRepository, times(1)).findByIdAndActiveTrue(productId);
    }

    @Test
    void getProductById_WithInactiveProduct_ShouldReturnEmpty() {
        Long productId = 1L;
        when(productRepository.findByIdAndActiveTrue(productId)).thenReturn(Optional.empty());

        Optional<Product> result = productService.getProductById(productId);

        assertFalse(result.isPresent());
        verify(productRepository, times(1)).findByIdAndActiveTrue(productId);
    }

    @Test
    void createProduct_WithValidData_ShouldSaveAndReturnProduct() {
        Product product = new Product();
        product.setName("New Product");
        product.setPrice(new BigDecimal("19.99"));
        product.setStock(50);
        product.setActive(true);
        product.setImages(List.of("image1.jpg", "image2.jpg"));
        product.setCategory("ROPA");

        when(productRepository.save(product)).thenAnswer(invocation -> {
            Product savedProduct = invocation.getArgument(0);
            savedProduct.setId(1L);
            return savedProduct;
        });

        Product result = productService.createProduct(product);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("New Product", result.getName());
        assertEquals(new BigDecimal("19.99"), result.getPrice());
        verify(productRepository, times(1)).save(product);
    }

    @Test
    void updateProduct_WithExistingProduct_ShouldUpdateAndReturnProduct() {
        Long productId = 1L;
        Product existingProduct = new Product();
        existingProduct.setId(productId);
        existingProduct.setName("Old Name");
        existingProduct.setPrice(new BigDecimal("10.00"));
        existingProduct.setStock(100);
        existingProduct.setActive(true);

        Product updateDetails = new Product();
        updateDetails.setName("New Name");
        updateDetails.setPrice(new BigDecimal("15.00"));
        updateDetails.setStock(50);
        updateDetails.setActive(false);
        updateDetails.setImages(List.of("image1.jpg", "image2.jpg"));
        updateDetails.setCategory("ROPA");
        updateDetails.setId(productId);


        when(productRepository.findById(productId)).thenReturn(Optional.of(existingProduct));
        when(productRepository.save(existingProduct)).thenReturn(existingProduct);

        Product result = productService.updateProduct(productId, updateDetails);

        assertNotNull(result);
        assertEquals("New Name", result.getName());
        assertEquals(new BigDecimal("15.00"), result.getPrice());
        assertEquals(50, result.getStock());
        assertFalse(result.getActive());
        assertEquals(2, result.getImages().size());
        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, times(1)).save(existingProduct);
    }

    @Test
    void updateProduct_WithNonExistentProduct_ShouldThrowException() {
        Long productId = 999L;
        Product updateDetails = new Product();

        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> productService.updateProduct(productId, updateDetails));

        assertEquals("Producto no encontrado", exception.getMessage());
        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, never()).save(any());
    }

    @Test
    void updateProduct_WithNullImages_ShouldNotUpdateImages() {
        Long productId = 1L;
        Product existingProduct = new Product();
        existingProduct.setId(productId);
        existingProduct.setImages(List.of("old-image.jpg"));

        Product updateDetails = new Product();
        updateDetails.setName("Updated Product");
        updateDetails.setImages(null);
        updateDetails.setCategory("ROPA");
        updateDetails.setActive(true);
        updateDetails.setStock(100);
        updateDetails.setPrice(new BigDecimal("10.00"));


        when(productRepository.findById(productId)).thenReturn(Optional.of(existingProduct));
        when(productRepository.save(existingProduct)).thenReturn(existingProduct);

        Product result = productService.updateProduct(productId, updateDetails);

        assertNotNull(result);
        assertEquals("Updated Product", result.getName());
        assertEquals(1, result.getImages().size()); // Debería mantener las imágenes existentes
        assertEquals("old-image.jpg", result.getImages().get(0));
        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, times(1)).save(existingProduct);
    }

    @Test
    void deleteProduct_WithExistingProduct_ShouldSetInactive() {
        Long productId = 1L;
        Product product = new Product();
        product.setId(productId);
        product.setName("Test Product");
        product.setActive(true);

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        productService.deleteProduct(productId);

        assertFalse(product.getActive()); // Debería estar inactivo
        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, times(1)).save(product);
    }

    @Test
    void deleteProduct_WithNonExistentProduct_ShouldThrowException() {
        Long productId = 999L;
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> productService.deleteProduct(productId));

        assertEquals("Producto no encontrado", exception.getMessage());
        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, never()).save(any());
    }

    @Test
    void getLowStockProducts_WithThreshold_ShouldReturnLowStockProducts() {
        Integer threshold = 10;
        Product lowStockProduct = new Product();
        lowStockProduct.setId(1L);
        lowStockProduct.setName("Low Stock Product");
        lowStockProduct.setStock(5);

        when(productRepository.findByStockLessThan(threshold)).thenReturn(List.of(lowStockProduct));

        List<Product> result = productService.getLowStockProducts(threshold);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Low Stock Product", result.get(0).getName());
        assertEquals(5, result.get(0).getStock());
        verify(productRepository, times(1)).findByStockLessThan(threshold);
    }

    @Test
    void getLowStockProducts_WithNoLowStock_ShouldReturnEmptyList() {
        Integer threshold = 5;
        when(productRepository.findByStockLessThan(threshold)).thenReturn(List.of());

        List<Product> result = productService.getLowStockProducts(threshold);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(productRepository, times(1)).findByStockLessThan(threshold);
    }

    @Test
    void countActiveProducts_ShouldReturnCount() {
        when(productRepository.countByActiveTrue()).thenReturn(25L);

        long result = productService.countActiveProducts();

        assertEquals(25L, result);
        verify(productRepository, times(1)).countByActiveTrue();
    }

    @Test
    void getAllProducts_WithEmptySearch_ShouldIgnoreSearch() {
        Pageable pageable = PageRequest.of(0, 10);
        String search = "";
        Product product = new Product();
        product.setId(1L);
        product.setName("Test Product");

        Page<Product> expectedPage = new PageImpl<>(List.of(product));

        when(productRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expectedPage);

        Page<Product> result = productService.getAllProducts(pageable, search, null, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(productRepository, times(1)).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void getAllProducts_WithEmptyCategory_ShouldIgnoreCategory() {
        Pageable pageable = PageRequest.of(0, 10);
        String category = "";

        Product product = new Product();
        product.setId(1L);
        product.setName("Test Product");

        Page<Product> expectedPage = new PageImpl<>(List.of(product));

        when(productRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(expectedPage);

        Page<Product> result = productService.getAllProducts(pageable, null, category, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(productRepository, times(1)).findAll(any(Specification.class), eq(pageable));
    }
}