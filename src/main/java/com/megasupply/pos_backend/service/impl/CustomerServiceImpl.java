package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.CustomerDTO;
import com.megasupply.pos_backend.entity.Customer;
import com.megasupply.pos_backend.repo.CustomerRepo;
import com.megasupply.pos_backend.service.CustomerService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepo customerRepo;
    private final ModelMapper modelMapper;

    public CustomerServiceImpl(CustomerRepo customerRepo, ModelMapper modelMapper) {
        this.customerRepo = customerRepo;
        this.modelMapper = modelMapper;
    }

    @Override
    public String saveCustomer(CustomerDTO customerDTO) {

        // 1. DTO එක කෙලින්ම Entity අච්චුවට හරවනවා
        Customer customer = modelMapper.map(customerDTO, Customer.class);

        // 2. ගබඩාවේ සේව් කරනවා (Database Save)
        customerRepo.save(customer);

        return "Customer Saved Successfully!";
    }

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