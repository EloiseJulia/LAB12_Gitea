package com.example.product_api.service;

import com.example.product_api.exception.DuplicateResourceException;
import com.example.product_api.exception.ResourceNotFoundException;
import com.example.product_api.model.Product;
import com.example.product_api.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    public List<Product> getActiveProducts() {
        return repository.findByActiveTrue();
    }

    public Product getProductById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    public Product createProduct(Product product) {
        repository.findByName(product.getName())
                .ifPresent(existingProduct -> {
                    throw new DuplicateResourceException(
                            "Product already exists with name: " + product.getName());
                });

        return repository.save(product);
    }

    public Product updateProduct(Long id, Product productDetails) {
        Product existing = getProductById(id);

        repository.findByName(productDetails.getName())
                .ifPresent(foundProduct -> {
                    if (!foundProduct.getId().equals(id)) {
                        throw new DuplicateResourceException(
                                "Another product exists with name: " + productDetails.getName());
                    }
                });

        existing.setName(productDetails.getName());
        existing.setDescription(productDetails.getDescription());
        existing.setPrice(productDetails.getPrice());
        existing.setStockQuantity(productDetails.getStockQuantity());
        existing.setCategory(productDetails.getCategory());
        existing.setBrand(productDetails.getBrand());

        return repository.save(existing);
    }

    public void deleteProduct(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        repository.deleteById(id);
    }

    public Product deactivateProduct(Long id) {
        Product product = getProductById(id);
        product.setActive(false);
        return repository.save(product);
    }

    public List<Product> getProductsByCategory(String category) {
        return repository.findByCategoryAndActiveTrue(category);
    }

    public List<Product> getProductsByBrand(String brand) {
        return repository.findByBrandAndActiveTrue(brand);
    }

    public List<Product> getProductsByPriceRange(Double minPrice, Double maxPrice) {
        return repository.findByPriceBetween(minPrice, maxPrice);
    }

    public List<Product> getLowStockProducts(Integer threshold) {
        return repository.findByStockQuantityLessThanEqual(threshold);
    }

    public Long countProductsByCategory(String category) {
        return repository.countByCategory(category);
    }
}