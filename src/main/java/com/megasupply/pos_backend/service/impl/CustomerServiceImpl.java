package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.CustomerDTO;
import com.megasupply.pos_backend.entity.Customer;
import com.megasupply.pos_backend.repo.CustomerRepo;
import com.megasupply.pos_backend.service.CustomerService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import com.megasupply.pos_backend.exception.BadRequestException;
import com.megasupply.pos_backend.exception.NotFoundException;
import com.megasupply.pos_backend.repo.OrdersRepo;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import com.megasupply.pos_backend.util.SecurityUtils;

/**
 * Implementation of the Customer Service.
 * Handles the core business logic for customer management within the POS system,
 * orchestrating data persistence and retrieval operations.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
@Slf4j
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepo customerRepo;
    private final ModelMapper modelMapper;
    private final OrdersRepo ordersRepo;

    /**
     * Constructor-based dependency injection for required repositories and mapping utilities.
     *
     * @param customerRepo The repository handling database operations for customers.
     * @param modelMapper  The utility for object mapping between DTOs and Entities.
     * @param ordersRepo   The repository used to check whether a customer already has orders.
     */
    public CustomerServiceImpl(CustomerRepo customerRepo, ModelMapper modelMapper, OrdersRepo ordersRepo) {
        this.customerRepo = customerRepo;
        this.modelMapper = modelMapper;
        this.ordersRepo = ordersRepo;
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

    /**
     * Updates a customer's contact details.
     * Only the name, phone number, email and address change; the loyalty points are left exactly as they are.
     *
     * @param customerId  The customer to update.
     * @param customerDTO The new details (already validated by @Valid in the controller).
     * @return A success message.
     */
    @Override
    @Transactional
    public String updateCustomer(Long customerId, CustomerDTO customerDTO) {
        Customer customer = customerRepo.findByIdForUpdate(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found with ID: " + customerId));

        // A phone number identifies a customer, so two customers cannot share one
        if (customerRepo.existsByPhoneNumberAndCustomerIdNot(customerDTO.getPhoneNumber(), customerId)) {
            throw new BadRequestException("Another customer already uses this phone number.");
        }

        customer.setCustomerName(customerDTO.getCustomerName());
        customer.setPhoneNumber(customerDTO.getPhoneNumber());
        customer.setAddress(customerDTO.getAddress());
        customer.setEmail(customerDTO.getEmail());
        customerRepo.saveAndFlush(customer);

        log.info("Customer #{} updated by '{}'", customerId, SecurityUtils.currentUsername());
        return "Customer Updated Successfully!";
    }

    /**
     * Deletes a customer, but only if they have no orders. Orders must always keep their customer,
     * because sales history and loyalty records depend on it.
     *
     * @param customerId The customer to delete.
     * @return A success message.
     */
    @Override
    @Transactional
    public String deleteCustomer(Long customerId) {
        if (!customerRepo.existsById(customerId)) {
            throw new NotFoundException("Customer not found with ID: " + customerId);
        }
        if (ordersRepo.existsByCustomer_CustomerId(customerId)) {
            throw new BadRequestException("This customer has past orders and cannot be deleted.");
        }

        customerRepo.deleteById(customerId);

        log.info("Customer #{} deleted by '{}'", customerId, SecurityUtils.currentUsername());
        return "Customer Deleted Successfully!";
    }
}
