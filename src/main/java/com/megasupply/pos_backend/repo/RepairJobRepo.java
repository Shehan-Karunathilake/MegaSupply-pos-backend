package com.megasupply.pos_backend.repo;

import com.megasupply.pos_backend.entity.RepairJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RepairJobRepo extends JpaRepository<RepairJob, Long> {
}