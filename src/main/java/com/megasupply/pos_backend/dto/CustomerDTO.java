package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Data Transfer Object for Customer.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDTO {

    private Long customerId;
    private String customerName;
    private String phoneNumber;
    private String address;
    private String email;


    /**
     * Current loyalty balance. READ_ONLY: it is sent to the client but any value a client
     * sends back is ignored, so nobody can give themselves free points.
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int loyaltyPoints;

}