package com.yakovlev.itkspringpractice.service;

import com.yakovlev.itkspringpractice.dto.ProductDTO;
import com.yakovlev.itkspringpractice.model.Product;
import com.yakovlev.itkspringpractice.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Продукт не найден с ID: " + id));
    }

    public Product getProductByName(String name) {
        return productRepository.findByName(name)
                .orElseThrow(() -> new EntityNotFoundException("Продукт не найден с названием: " + name));
    }

    public Product createProduct(ProductDTO productDTO) {
        if (productRepository.existsByName(productDTO.getName())) {
            throw new IllegalArgumentException("Продукт с названием '" + productDTO.getName() + "' уже существует");
        }

        Product product = new Product();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setQuantityInStock(productDTO.getQuantityInStock());

        return productRepository.save(product);
    }

    public Product updateProduct(Long id, ProductDTO productDTO) {
        Product product = getProductById(id);

        if (!product.getName().equals(productDTO.getName()) &&
                productRepository.existsByName(productDTO.getName())) {
            throw new IllegalArgumentException("Продукт с названием '" + productDTO.getName() + "' уже существует");
        }

        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setQuantityInStock(productDTO.getQuantityInStock());

        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productRepository.delete(product);
    }

    public void updateProductStock(Long id, Integer quantity) {
        Product product = getProductById(id);

        int newQuantity = product.getQuantityInStock() + quantity;
        if (newQuantity < 0) {
            throw new IllegalStateException("Недостаточно товара на складе. Текущее количество: " +
                    product.getQuantityInStock() + ", запрошено: " + Math.abs(quantity));
        }

        product.setQuantityInStock(newQuantity);
        productRepository.save(product);
    }

    public boolean isProductAvailable(Long id, Integer quantity) {
        Product product = getProductById(id);
        return product.getQuantityInStock() >= quantity;
    }
}