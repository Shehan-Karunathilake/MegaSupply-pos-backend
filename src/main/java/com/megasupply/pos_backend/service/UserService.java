package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.dto.UserDTO;
import java.util.List;

public interface UserService {

    String saveUser(UserDTO userDTO);

    List<UserDTO> getAllUsers();
}