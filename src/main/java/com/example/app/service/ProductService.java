package com.example.app.service;

import com.example.app.dto.LookupDTO;
import com.example.app.dto.ProductDTO;
import com.example.app.entity.Product;
import com.example.app.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductDTO> findAll() {
        List<Product> products = productRepository.findAll();
        List<ProductDTO> dtos = new ArrayList<>();
        for (Product product : products) {
            dtos.add(convertToDTO(product));
        }
        return dtos;
    }

    public Optional<ProductDTO> findById(Long id) {
        return productRepository.findById(id).map(this::convertToDTO);
    }

    public ProductDTO create(ProductDTO dto) {
        validateRequiredFields(dto);
        if (productRepository.existsById(dto.getId())) {
            throw new IllegalArgumentException("Product with ID " + dto.getId() + " already exists");
        }
        Product product = convertToEntity(dto);
        Product saved = productRepository.save(product);
        return convertToDTO(saved);
    }

    public ProductDTO update(Long id, ProductDTO dto) {
        validateRequiredFields(dto);
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Product with ID " + id + " not found");
        }
        dto.setId(id);
        Product product = convertToEntity(dto);
        Product saved = productRepository.save(product);
        return convertToDTO(saved);
    }

    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Product with ID " + id + " not found");
        }
        productRepository.deleteById(id);
    }

    public List<LookupDTO> findAllForLookup() {
        List<Object[]> results = productRepository.findAllForLookup();
        List<LookupDTO> lookups = new ArrayList<>();
        for (Object[] row : results) {
            lookups.add(new LookupDTO((Long) row[0], (String) row[1]));
        }
        return lookups;
    }

    public Optional<BigDecimal> findPriceById(Long productId) {
        return productRepository.findPriceById(productId);
    }

    private void validateRequiredFields(ProductDTO dto) {
        if (dto.getId() == null) {
            throw new IllegalArgumentException("ID is required");
        }
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (dto.getDescription() == null || dto.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Description is required");
        }
        if (dto.getPrice() == null) {
            throw new IllegalArgumentException("Price is required");
        }
    }

    private ProductDTO convertToDTO(Product product) {
        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice()
        );
    }

    private Product convertToEntity(ProductDTO dto) {
        return new Product(
                dto.getId(),
                dto.getName(),
                dto.getDescription(),
                dto.getPrice()
        );
    }
}