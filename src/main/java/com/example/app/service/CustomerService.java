package com.example.app.service;

import com.example.app.dto.CustomerDTO;
import com.example.app.dto.LookupDTO;
import com.example.app.entity.Customer;
import com.example.app.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<CustomerDTO> findAll() {
        List<Customer> customers = customerRepository.findAll();
        List<CustomerDTO> dtos = new ArrayList<>();
        for (Customer customer : customers) {
            dtos.add(convertToDTO(customer));
        }
        return dtos;
    }

    public Optional<CustomerDTO> findById(Long id) {
        return customerRepository.findById(id).map(this::convertToDTO);
    }

    public CustomerDTO create(CustomerDTO dto) {
        validateRequiredFields(dto);
        if (customerRepository.existsById(dto.getId())) {
            throw new IllegalArgumentException("Customer with ID " + dto.getId() + " already exists");
        }
        Customer customer = convertToEntity(dto);
        Customer saved = customerRepository.save(customer);
        return convertToDTO(saved);
    }

    public CustomerDTO update(Long id, CustomerDTO dto) {
        validateRequiredFields(dto);
        if (!customerRepository.existsById(id)) {
            throw new IllegalArgumentException("Customer with ID " + id + " not found");
        }
        dto.setId(id);
        Customer customer = convertToEntity(dto);
        Customer saved = customerRepository.save(customer);
        return convertToDTO(saved);
    }

    public void delete(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new IllegalArgumentException("Customer with ID " + id + " not found");
        }
        customerRepository.deleteById(id);
    }

    public List<LookupDTO> findAllForLookup() {
        List<Object[]> results = customerRepository.findAllForLookup();
        List<LookupDTO> lookups = new ArrayList<>();
        for (Object[] row : results) {
            lookups.add(new LookupDTO((Long) row[0], (String) row[1]));
        }
        return lookups;
    }

    private void validateRequiredFields(CustomerDTO dto) {
        if (dto.getId() == null) {
            throw new IllegalArgumentException("ID is required");
        }
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (dto.getAdd1() == null || dto.getAdd1().trim().isEmpty()) {
            throw new IllegalArgumentException("Address Line 1 is required");
        }
        if (dto.getAdd2() == null || dto.getAdd2().trim().isEmpty()) {
            throw new IllegalArgumentException("Address Line 2 is required");
        }
        if (dto.getPincode() == null) {
            throw new IllegalArgumentException("Pincode is required");
        }
        if (dto.getPhone() == null) {
            throw new IllegalArgumentException("Phone is required");
        }
    }

    private CustomerDTO convertToDTO(Customer customer) {
        return new CustomerDTO(
                customer.getId(),
                customer.getName(),
                customer.getAdd1(),
                customer.getAdd2(),
                customer.getPincode(),
                customer.getPhone()
        );
    }

    private Customer convertToEntity(CustomerDTO dto) {
        return new Customer(
                dto.getId(),
                dto.getName(),
                dto.getAdd1(),
                dto.getAdd2(),
                dto.getPincode(),
                dto.getPhone()
        );
    }
}