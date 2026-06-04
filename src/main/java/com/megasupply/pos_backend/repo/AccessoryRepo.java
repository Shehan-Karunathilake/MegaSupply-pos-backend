package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.Accessory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccessoryRepo extends JpaRepository<Accessory, Long> {
}