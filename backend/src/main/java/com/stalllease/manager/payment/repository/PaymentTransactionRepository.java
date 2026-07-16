package com.stalllease.manager.payment.repository;

import com.stalllease.manager.contract.entity.LeaseContract;
import com.stalllease.manager.lease.entity.LeaseApplication;
import com.stalllease.manager.payment.entity.PaymentStatus;
import com.stalllease.manager.payment.entity.PaymentTransaction;
import com.stalllease.manager.payment.entity.PaymentType;
import com.stalllease.manager.tenant.entity.TenantProfile;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {

    Optional<PaymentTransaction> findFirstByLeaseApplicationAndTypeOrderByCreatedAtDesc(
            LeaseApplication leaseApplication,
            PaymentType type
    );

    List<PaymentTransaction> findByLeaseApplicationOrderByCreatedAtDesc(LeaseApplication leaseApplication);

    List<PaymentTransaction> findByTypeOrderByDueAtDescCreatedAtDesc(PaymentType type);

    List<PaymentTransaction> findByLeaseContractAndTypeOrderByDueAtDescCreatedAtDesc(
            LeaseContract leaseContract,
            PaymentType type
    );

    List<PaymentTransaction> findByTypeAndStatusAndDueAtBefore(
            PaymentType type,
            PaymentStatus status,
            LocalDateTime dueAt
    );

    List<PaymentTransaction> findByLeaseContractTenantProfileAndTypeOrderByDueAtDescCreatedAtDesc(
            TenantProfile tenantProfile,
            PaymentType type
    );

    Optional<PaymentTransaction> findByIdAndLeaseContractTenantProfile(Long id, TenantProfile tenantProfile);

    Optional<PaymentTransaction> findByTransactionCode(String transactionCode);

    boolean existsByLeaseContractAndTypeAndBillingPeriod(
            LeaseContract leaseContract,
            PaymentType type,
            String billingPeriod
    );

    long countByTypeAndStatus(PaymentType type, PaymentStatus status);
}
