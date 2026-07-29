package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.dto.AccessoryDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Service Interface for Accessory Management.
 * Defines the enterprise contract for all accessory-related business operations,
 * establishing a clear boundary between the REST controllers and the data access layer.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
public interface AccessoryService {

    /**
     * Persists a newly created accessory record into the system database.
     * Automatically triggers smart barcode generation if the barcode payload is absent.
     *
     * @param accessoryDTO The data transfer object containing the accessory payload.
     * @return A standard success message confirming the database transaction.
     */
    String saveAccessory(AccessoryDTO accessoryDTO);

    /**
     * Retrieves the complete list of all accessories currently stored in the inventory.
     *
     * @return A comprehensive list of AccessoryDTOs representing the active inventory state.
     */
    List<AccessoryDTO> getAllAccessories();

    /**
     * Updates the data fields of an existing accessory record.
     * Ensures data integrity by validating the existence of both the accessory and its associated category.
     *
     * @param accessoryId The unique database identifier of the accessory targeted for update.
     * @param accessoryDTO The updated data transfer object payload.
     * @return A standard success message confirming the modification.
     */
    String updateAccessory(Long accessoryId, AccessoryDTO accessoryDTO);

    /**
     * Permanently removes an accessory record from the system based on its unique ID.
     *
     * @param accessoryId The unique database identifier of the accessory to be purged.
     * @return A standard success message confirming the deletion.
     */
    String deleteAccessory(Long accessoryId);

    /**
     * Processes a bulk import of accessory data from a provided CSV file.
     * Parses the comma-separated values line by line and sequentially persists them into the database,
     * significantly reducing manual data entry overhead.
     *
     * @param file The uploaded MultipartFile payload (CSV format) containing the bulk inventory data.
     * @return A summary string indicating the total number of successfully imported records.
     */
    String bulkImportAccessories(MultipartFile file);
}