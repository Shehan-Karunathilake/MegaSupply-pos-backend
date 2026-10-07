package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.CustomerDTO;
import com.megasupply.pos_backend.entity.Customer;
import com.megasupply.pos_backend.repo.CustomerRepo;
import com.megasupply.pos_backend.service.CustomerService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of the Customer Service.
 * Handles the core business logic for customer management within the POS system,
 * orchestrating data persistence and retrieval operations.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepo customerRepo;
    private final ModelMapper modelMapper;

    /**
     * Constructor-based dependency injection for required repositories and mapping utilities.
     *
     * @param customerRepo The repository handling database operations for customers.
     * @param modelMapper  The utility for object mapping between DTOs and Entities.
     */
    public CustomerServiceImpl(CustomerRepo customerRepo, ModelMapper modelMapper) {
        this.customerRepo = customerRepo;
        this.modelMapper = modelMapper;
    }

    /**
     * Persists a new customer record into the database.
     * Converts the incoming data transfer object (DTO) into a manageable database entity before saving.
     *
     * @param customerDTO The data transfer object containing customer details.
     * @return A standard success message upon successful persistence.
     */
    @Override
    public String saveCustomer(CustomerDTO customerDTO) {

        // 1. Map the incoming DTO directly to the Customer Entity blueprint
        Customer customer = modelMapper.map(customerDTO, Customer.class);


        // Always create a NEW customer with zero points. Without this, a request carrying an existing
        // customerId would silently overwrite that customer (and reset their loyalty balance).
        customer.setCustomerId(null);
        customer.setLoyaltyPoints(0);

        // 2. Persist the mapped entity to the database
        customerRepo.save(customer);

        return "Customer Saved Successfully!";
    }

    /**
     * Retrieves a comprehensive list of all registered customers from the database.
     * Maps the retrieved database entities back into DTOs for secure client-side consumption.
     *
     * @return A list of CustomerDTOs representing the active client base.
     */
    @Override
    public List<CustomerDTO> getAllCustomers() {

        List<Customer> customers = customerRepo.findAll();
        List<CustomerDTO> customerDTOList = new ArrayList<>();

        for (Customer customer : customers) {
            customerDTOList.add(modelMapper.map(customer, CustomerDTO.class));
        }

        return customerDTOList;
    }
}