package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.dto.AccessoryDTO;
import java.util.List;

public interface AccessoryService {

    String saveAccessory(AccessoryDTO accessoryDTO);

    List<AccessoryDTO> getAllAccessories();

    String updateAccessory(Long accessoryId, AccessoryDTO accessoryDTO);

    String deleteAccessory(Long accessoryId);
}