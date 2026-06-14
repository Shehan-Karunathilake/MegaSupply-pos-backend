package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.dto.MobilePhoneDTO;
import java.util.List;

/**
 * Interface defining the operations for Mobile Phones.
 */
public interface MobilePhoneService {

    String saveMobilePhone(MobilePhoneDTO mobilePhoneDTO);

    List<MobilePhoneDTO> getAllMobilePhones();

    String updateMobilePhone(Long phoneId, MobilePhoneDTO mobilePhoneDTO);

    String deleteMobilePhone(Long phoneId);


}