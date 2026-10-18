package com.megasupply.pos_backend.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for Customer.
 */
@Data
@NoArgsConstructor
public class CustomerDTO {

    private Long customerId;
    @NotBlank(message = "Customer name is required.")
    @Size(max = 100, message = "Customer name must be 100 characters or fewer.")
    private String customerName;
    @NotBlank(message = "Phone number is required.")
    @Pattern(regexp = "^[0-9+]{7,15}$", message = "Phone number must be 7 to 15 digits (a leading + is allowed).")
    private String phoneNumber;
    @Size(max = 255, message = "Address must be 255 characters or fewer.")
    private String address;
    @Email(message = "Email address is not valid.")
    @Size(max = 100, message = "Email must be 100 characters or fewer.")

    private String email;


    /**
     * Current loyalty balance, sent to the client for display.
     * A value sent BACK by a client is never used: CustomerServiceImpl always creates new customers with
     * 0 points and never changes the points when editing a customer, so nobody can give themselves points.
     */
    private int loyaltyPoints;

}