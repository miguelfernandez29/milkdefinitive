package com.example.app.service;

import com.example.app.dto.TransactionDTO;
import com.example.app.entity.Customer;
import com.example.app.entity.Product;
import com.example.app.entity.Transaction;
import com.example.app.repository.CustomerRepository;
import com.example.app.repository.ProductRepository;
import com.example.app.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public TransactionService(TransactionRepository transactionRepository,
                              CustomerRepository customerRepository,
                              ProductRepository productRepository) {
        this.transactionRepository = transactionRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    public List<TransactionDTO> findAll() {
        List<Transaction> transactions = transactionRepository.findAll();
        List<TransactionDTO> dtos = new ArrayList<>();
        for (Transaction transaction : transactions) {
            dtos.add(convertToDTO(transaction));
        }
        return dtos;
    }

    public Optional<TransactionDTO> findById(Long id) {
        return transactionRepository.findById(id).map(this::convertToDTO);
    }

    public TransactionDTO create(TransactionDTO dto) {
        validateRequiredFields(dto);
        if (transactionRepository.existsById(dto.getId())) {
            throw new IllegalArgumentException("Transaction with ID " + dto.getId() + " already exists");
        }
        
        validateCustomerExists(dto.getCustId());
        validateProductExists(dto.getProdId());
        
        BigDecimal calculatedPrice = calculateTotalPrice(dto.getProdId(), dto.getQuantity());
        dto.setPrice(calculatedPrice);
        
        if (dto.getTDate() == null) {
            dto.setTDate(LocalDate.now());
        }
        
        Transaction transaction = convertToEntity(dto);
        Transaction saved = transactionRepository.save(transaction);
        return convertToDTO(saved);
    }

    public TransactionDTO update(Long id, TransactionDTO dto) {
        validateRequiredFields(dto);
        if (!transactionRepository.existsById(id)) {
            throw new IllegalArgumentException("Transaction with ID " + id + " not found");
        }
        
        validateCustomerExists(dto.getCustId());
        validateProductExists(dto.getProdId());
        
        BigDecimal calculatedPrice = calculateTotalPrice(dto.getProdId(), dto.getQuantity());
        dto.setPrice(calculatedPrice);
        
        dto.setId(id);
        Transaction transaction = convertToEntity(dto);
        Transaction saved = transactionRepository.save(transaction);
        return convertToDTO(saved);
    }

    public void delete(Long id) {
        if (!transactionRepository.existsById(id)) {
            throw new IllegalArgumentException("Transaction with ID " + id + " not found");
        }
        transactionRepository.deleteById(id);
    }

    public BigDecimal calculateTotalPrice(Long productId, Integer quantity) {
        Optional<BigDecimal> priceOpt = productRepository.findPriceById(productId);
        if (priceOpt.isPresent()) {
            return priceOpt.get().multiply(BigDecimal.valueOf(quantity));
        }
        return BigDecimal.ZERO;
    }

    private void validateRequiredFields(TransactionDTO dto) {
        if (dto.getId() == null) {
            throw new IllegalArgumentException("Transaction ID is required");
        }
        if (dto.getCustId() == null) {
            throw new IllegalArgumentException("Customer ID is required");
        }
        if (dto.getProdId() == null) {
            throw new IllegalArgumentException("Product ID is required");
        }
        if (dto.getQuantity() == null) {
            throw new IllegalArgumentException("Quantity is required");
        }
        if (dto.getTDate() == null) {
            throw new IllegalArgumentException("Transaction Date is required");
        }
    }

    private void validateCustomerExists(Long custId) {
        if (!customerRepository.existsById(custId)) {
            throw new IllegalArgumentException("Customer with ID " + custId + " not found");
        }
    }

    private void validateProductExists(Long prodId) {
        if (!productRepository.existsById(prodId)) {
            throw new IllegalArgumentException("Product with ID " + prodId + " not found");
        }
    }

    private TransactionDTO convertToDTO(Transaction transaction) {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(transaction.getId());
        dto.setCustId(transaction.getCustId());
        dto.setProdId(transaction.getProdId());
        dto.setQuantity(transaction.getQuantity());
        dto.setPrice(transaction.getPrice());
        dto.setTDate(transaction.getTDate());
        
        Optional<Customer> customer = customerRepository.findById(transaction.getCustId());
        customer.ifPresent(c -> dto.setCustName(c.getName()));
        
        Optional<Product> product = productRepository.findById(transaction.getProdId());
        product.ifPresent(p -> dto.setProdName(p.getName()));
        
        return dto;
    }

    private Transaction convertToEntity(TransactionDTO dto) {
        return new Transaction(
                dto.getId(),
                dto.getCustId(),
                dto.getProdId(),
                dto.getQuantity(),
                dto.getPrice(),
                dto.getTDate()
        );
    }
}