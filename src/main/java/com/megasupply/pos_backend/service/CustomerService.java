package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.dto.CustomerDTO;
import java.util.List;

public interface CustomerService {

    String saveCustomer(CustomerDTO customerDTO);

    List<CustomerDTO> getAllCustomers();
}