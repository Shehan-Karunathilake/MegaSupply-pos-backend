package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for Customer.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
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
     * Current loyalty balance. READ_ONLY: it is sent to the client but any value a client
     * sends back is ignored, so nobody can give themselves free points.
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int loyaltyPoints;

}