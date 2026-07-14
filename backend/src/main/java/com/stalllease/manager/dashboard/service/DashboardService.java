package com.stalllease.manager.dashboard.service;

import com.stalllease.manager.dashboard.dto.DashboardSummaryResponse;
import com.stalllease.manager.contract.entity.ContractStatus;
import com.stalllease.manager.contract.repository.LeaseContractRepository;
import com.stalllease.manager.lease.entity.LeaseApplicationStatus;
import com.stalllease.manager.lease.repository.LeaseApplicationRepository;
import com.stalllease.manager.payment.entity.PaymentStatus;
import com.stalllease.manager.payment.entity.PaymentTransaction;
import com.stalllease.manager.payment.entity.PaymentType;
import com.stalllease.manager.payment.repository.PaymentTransactionRepository;
import com.stalllease.manager.stall.entity.Stall;
import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.stall.repository.StallRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final StallRepository stallRepository;
    private final LeaseApplicationRepository leaseApplicationRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final LeaseContractRepository leaseContractRepository;

    public DashboardService(
            StallRepository stallRepository,
            LeaseApplicationRepository leaseApplicationRepository,
            PaymentTransactionRepository paymentTransactionRepository,
            LeaseContractRepository leaseContractRepository
    ) {
        this.stallRepository = stallRepository;
        this.leaseApplicationRepository = leaseApplicationRepository;
        this.paymentTransactionRepository = paymentTransactionRepository;
        this.leaseContractRepository = leaseContractRepository;
    }

    @Transactional
    public DashboardSummaryResponse summary() {
        markOverdueRentInvoices();
        BigDecimal monthlyPotentialRevenue = stallRepository.findAll().stream()
                .filter(stall -> stall.getStatus() == StallStatus.OCCUPIED || stall.getStatus() == StallStatus.RESERVED)
                .map(Stall::getMonthlyPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal depositPendingAmount = sumDepositAmount(PaymentStatus.UNPAID);
        BigDecimal depositPaidAmount = sumDepositAmount(PaymentStatus.PAID);
        BigDecimal rentUnpaidAmount = sumPaymentAmount(PaymentType.MONTHLY_RENT, PaymentStatus.UNPAID);
        BigDecimal rentOverdueAmount = sumPaymentAmount(PaymentType.MONTHLY_RENT, PaymentStatus.OVERDUE);
        BigDecimal rentPaidAmount = sumPaymentAmount(PaymentType.MONTHLY_RENT, PaymentStatus.PAID);
        LocalDate today = LocalDate.now();

        return new DashboardSummaryResponse(
                stallRepository.count(),
                stallRepository.countByStatus(StallStatus.AVAILABLE),
                stallRepository.countByStatus(StallStatus.RESERVED),
                stallRepository.countByStatus(StallStatus.OCCUPIED),
                stallRepository.countByStatus(StallStatus.MAINTENANCE),
                monthlyPotentialRevenue,
                leaseApplicationRepository.countByStatus(LeaseApplicationStatus.PENDING),
                leaseApplicationRepository.countByStatus(LeaseApplicationStatus.DEPOSIT_PENDING),
                leaseApplicationRepository.countByStatus(LeaseApplicationStatus.DEPOSIT_PAID),
                depositPendingAmount,
                depositPaidAmount,
                paymentTransactionRepository.countByTypeAndStatus(PaymentType.MONTHLY_RENT, PaymentStatus.UNPAID),
                paymentTransactionRepository.countByTypeAndStatus(PaymentType.MONTHLY_RENT, PaymentStatus.OVERDUE),
                rentUnpaidAmount,
                rentOverdueAmount,
                rentPaidAmount,
                leaseContractRepository.countByStatusAndEndDateBetween(
                        ContractStatus.ACTIVE,
                        today,
                        today.plusDays(30)
                ),
                leaseContractRepository.countByStatus(ContractStatus.EXPIRED)
                        + leaseContractRepository.countByStatusAndEndDateBefore(ContractStatus.ACTIVE, today)
        );
    }

    private BigDecimal sumDepositAmount(PaymentStatus status) {
        return sumPaymentAmount(PaymentType.DEPOSIT, status);
    }

    private BigDecimal sumPaymentAmount(PaymentType type, PaymentStatus status) {
        return paymentTransactionRepository.findAll().stream()
                .filter(payment -> payment.getType() == type)
                .filter(payment -> payment.getStatus() == status)
                .map(PaymentTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void markOverdueRentInvoices() {
        paymentTransactionRepository.findByTypeAndStatusAndDueAtBefore(
                PaymentType.MONTHLY_RENT,
                PaymentStatus.UNPAID,
                LocalDateTime.now()
        ).forEach(payment -> payment.setStatus(PaymentStatus.OVERDUE));
    }
}
