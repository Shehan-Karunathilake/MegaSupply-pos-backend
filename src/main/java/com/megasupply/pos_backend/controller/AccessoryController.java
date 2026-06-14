package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.AccessoryDTO;
import com.megasupply.pos_backend.service.AccessoryService;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/accessory") // 💡 අලුත් පාර: අමතර කොටස් වලට
@CrossOrigin
public class AccessoryController {

    private final AccessoryService accessoryService;

    public AccessoryController(AccessoryService accessoryService) {
        this.accessoryService = accessoryService;
    }

    @PostMapping("/save")
    public ResponseEntity<StandardResponse> saveAccessory(@RequestBody AccessoryDTO accessoryDTO) {
        String message = accessoryService.saveAccessory(accessoryDTO);
        return new ResponseEntity<>(
                new StandardResponse(201, "Success", message),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/get-all")
    public ResponseEntity<StandardResponse> getAllAccessories() {
        List<AccessoryDTO> accessories = accessoryService.getAllAccessories();
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", accessories),
                HttpStatus.OK
        );
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<StandardResponse> updateAccessory(
            @PathVariable Long id,
            @RequestBody AccessoryDTO accessoryDTO) {

        String message = accessoryService.updateAccessory(id, accessoryDTO);
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<StandardResponse> deleteAccessory(@PathVariable Long id) {
        String message = accessoryService.deleteAccessory(id);
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }
}