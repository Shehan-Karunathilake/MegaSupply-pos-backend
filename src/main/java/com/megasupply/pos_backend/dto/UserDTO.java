package com.megasupply.pos_backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.megasupply.pos_backend.entity.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for User (Employee).
 * Notice that we DO NOT include the 'password' field here for security reasons!
 * We should never send passwords back to the frontend.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private Long userId;
    private String username;
    private String fullName;
    private Role role;
    private boolean isActive;

    /**
     * 🎩 The Magic Trick:
     * WRITE_ONLY කියන්නේ - කස්ටමර්ට පාස්වර්ඩ් එක ඇතුළට එවන්න (Save) පුළුවන්.
     * හැබැයි අපි කස්ටමර්ට දත්ත යවද්දී (Get), මේක ඉබේම හැංගෙනවා!
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

}