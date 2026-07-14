package com.stalllease.manager.stall.repository;

import com.stalllease.manager.stall.entity.Stall;
import com.stalllease.manager.stall.entity.StallStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StallRepository extends JpaRepository<Stall, Long>, JpaSpecificationExecutor<Stall> {

    long countByStatus(StallStatus status);
}
