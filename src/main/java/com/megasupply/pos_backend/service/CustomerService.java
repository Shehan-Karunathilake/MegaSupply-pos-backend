package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.dto.CustomerDTO;
import java.util.List;

public interface CustomerService {

    String saveCustomer(CustomerDTO customerDTO);

    List<CustomerDTO> getAllCustomers();

    /**
     * Updates a customer's contact details. Loyalty points are never changed by this method.
     *
     * @param customerId  The customer to update.
     * @param customerDTO The new name, phone number, email and address.
     * @return A success message.
     */
    String updateCustomer(Long customerId, CustomerDTO customerDTO);

    /**
     * Deletes a customer. A customer who already has orders cannot be deleted.
     *
     * @param customerId The customer to delete.
     * @return A success message.
     */
    String deleteCustomer(Long customerId);
}
