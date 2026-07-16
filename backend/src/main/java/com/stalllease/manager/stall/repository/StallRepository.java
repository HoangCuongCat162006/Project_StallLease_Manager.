package com.stalllease.manager.stall.repository;

import com.stalllease.manager.stall.entity.Stall;
import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.area.entity.Area;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.Optional;

public interface StallRepository extends JpaRepository<Stall, Long>, JpaSpecificationExecutor<Stall> {

    long countByStatus(StallStatus status);

    boolean existsByArea(Area area);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    Optional<Stall> findByCodeIgnoreCase(String code);
}
