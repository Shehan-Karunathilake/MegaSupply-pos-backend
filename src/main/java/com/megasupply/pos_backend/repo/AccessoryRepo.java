package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.Accessory;
import com.megasupply.pos_backend.entity.MobilePhone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccessoryRepo extends JpaRepository<Accessory, Long> {


    List<Accessory> findByStockQuantityLessThanEqual(Integer threshold);

}