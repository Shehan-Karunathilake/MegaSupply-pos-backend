package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.dto.AccessoryDTO;
import org.springframework.web.multipart.MultipartFile; // 💡 NEW: Imported to handle file uploads

import java.util.List;

/**
 * Interface for the Accessory Service.
 * Defines the contract for all accessory-related business logic and operations,
 * including individual management and bulk data imports.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
public interface AccessoryService {

    /**
     * Persists a newly created accessory record into the system database.
     * Automatically triggers smart barcode generation if the barcode field is empty.
     *
     * @param accessoryDTO The data transfer object containing accessory details.
     * @return A success message confirming the operation.
     */
    String saveAccessory(AccessoryDTO accessoryDTO);

    /**
     * Retrieves the complete list of all accessories currently stored in the inventory.
     *
     * @return A list of AccessoryDTOs representing the inventory.
     */
    List<AccessoryDTO> getAllAccessories();

    /**
     * Updates the data fields of an existing accessory record.
     *
     * @param accessoryId The unique database identifier of the accessory to update.
     * @param accessoryDTO The updated data object.
     * @return A success message confirming the update.
     */
    String updateAccessory(Long accessoryId, AccessoryDTO accessoryDTO);

    /**
     * Permanently removes an accessory record from the system based on its ID.
     *
     * @param accessoryId The unique database identifier of the accessory to delete.
     * @return A success message confirming the deletion.
     */
    String deleteAccessory(Long accessoryId);

    /**
     * 💡 NEW: Processes a bulk import of accessory data from a provided CSV file.
     * Parses the comma-separated values line by line and sequentially persists them.
     *
     * @param file The uploaded MultipartFile (CSV format) containing the bulk data.
     * @return A summary string indicating the total number of successfully imported records.
     */
    String bulkImportAccessories(MultipartFile file);
}