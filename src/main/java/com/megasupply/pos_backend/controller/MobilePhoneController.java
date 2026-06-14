package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.MobilePhoneDTO;
import com.megasupply.pos_backend.service.MobilePhoneService;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Mobile Phone operations.
 * This is the specific "Front Desk" for handling mobile phone inventory.
 */
@RestController
@RequestMapping("api/v1/mobile-phone") // 💡 අලුත් පාර: ෆෝන් වලට එන්න ඕනේ මේ පාරෙන්
@CrossOrigin
public class MobilePhoneController {

    // මේ දොරටුවේ ඉන්න පිළිගැනීමේ නිලධාරියා, ෆෝන් අංශයේ කළමනාකරුව (Service) අඳුරගන්න ඕනේ
    private final MobilePhoneService mobilePhoneService;

    public MobilePhoneController(MobilePhoneService mobilePhoneService) {
        this.mobilePhoneService = mobilePhoneService;
    }

    /**
     * Endpoint to save a new mobile phone.
     */
    @PostMapping("/save")
    public ResponseEntity<StandardResponse> saveMobilePhone(@RequestBody MobilePhoneDTO mobilePhoneDTO) {

        // කළමනාකරුට ෆෝන් පෙට්ටිය (DTO) දීලා සේව් කරගන්නවා
        String message = mobilePhoneService.saveMobilePhone(mobilePhoneDTO);

        // අපේ සම්මත බන්දේසියේ තියලා උත්තරය යවනවා
        return new ResponseEntity<>(
                new StandardResponse(201, "Success", message),
                HttpStatus.CREATED
        );
    }

    /**
     * Endpoint to retrieve all mobile phones.
     */
    @GetMapping("/get-all")
    public ResponseEntity<StandardResponse> getAllMobilePhones() {

        // කළමනාකරුගෙන් ෆෝන් ලැයිස්තුව ඉල්ලනවා
        List<MobilePhoneDTO> mobilePhones = mobilePhoneService.getAllMobilePhones();

        // බන්දේසියේ තියලා යවනවා
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", mobilePhones),
                HttpStatus.OK
        );
    }

    /**
     * Endpoint to update an existing mobile phone.
     */
    @PutMapping("/update/{id}")
    public ResponseEntity<StandardResponse> updateMobilePhone(
            @PathVariable Long id,
            @RequestBody MobilePhoneDTO mobilePhoneDTO) {

        String message = mobilePhoneService.updateMobilePhone(id, mobilePhoneDTO);
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }

    /**
     * Endpoint to delete a mobile phone.
     */
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<StandardResponse> deleteMobilePhone(@PathVariable Long id) {
        String message = mobilePhoneService.deleteMobilePhone(id);
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", message),
                HttpStatus.OK
        );
    }
}