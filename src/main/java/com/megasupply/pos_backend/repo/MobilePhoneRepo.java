package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.MobilePhone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MobilePhoneRepo extends JpaRepository<MobilePhone, Long> {


    List<MobilePhone> findByStockQuantityLessThanEqual(Integer threshold);

}