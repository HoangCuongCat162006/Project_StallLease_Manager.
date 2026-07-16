package com.stalllease.manager.publicsite.repository;

import com.stalllease.manager.publicsite.entity.PublicInquiryStatus;
import com.stalllease.manager.publicsite.entity.PublicLeaseInquiry;
import com.stalllease.manager.stall.entity.Stall;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PublicLeaseInquiryRepository extends JpaRepository<PublicLeaseInquiry, Long> {

    List<PublicLeaseInquiry> findAllByOrderByCreatedAtDesc();

    List<PublicLeaseInquiry> findByStatusOrderByCreatedAtDesc(PublicInquiryStatus status);

    boolean existsByStall(Stall stall);
}
