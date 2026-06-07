package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.UserDTO;
import com.megasupply.pos_backend.service.UserService;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/user") // 💡 අලුත් පාර: සේවකයින්ට
@CrossOrigin
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/save")
    public ResponseEntity<StandardResponse> saveUser(@RequestBody UserDTO userDTO) {
        String message = userService.saveUser(userDTO);
        return new ResponseEntity<>(
                new StandardResponse(201, "Success", message),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/get-all")
    public ResponseEntity<StandardResponse> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers();
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", users),
                HttpStatus.OK
        );
    }
}