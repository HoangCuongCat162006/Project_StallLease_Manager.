package com.stalllease.manager;

import static org.assertj.core.api.Assertions.assertThat;

import com.stalllease.manager.contract.entity.ContractStatus;
import com.stalllease.manager.contract.repository.LeaseContractRepository;
import com.stalllease.manager.payment.entity.PaymentStatus;
import com.stalllease.manager.payment.entity.PaymentType;
import com.stalllease.manager.payment.repository.PaymentTransactionRepository;
import com.stalllease.manager.tenant.entity.TenantVerificationStatus;
import com.stalllease.manager.tenant.repository.TenantProfileRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:stalllease_seed_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "app.seed.demo-business-data.enabled=true"
})
@ActiveProfiles("test")
class DemoSeedDataTests {

    @Autowired
    private TenantProfileRepository tenantProfileRepository;

    @Autowired
    private LeaseContractRepository leaseContractRepository;

    @Autowired
    private PaymentTransactionRepository paymentTransactionRepository;

    @Test
    void demoProfileCreatesTenantsContractsAndInvoicesForPresentation() {
        var demoContracts = leaseContractRepository.findAll().stream()
                .filter(contract -> contract.getContractNumber().startsWith("HD-DEMO-"))
                .toList();
        var monthlyInvoices = paymentTransactionRepository
                .findByTypeOrderByDueAtDescCreatedAtDesc(PaymentType.MONTHLY_RENT);

        assertThat(tenantProfileRepository.count()).isEqualTo(8);
        assertThat(tenantProfileRepository.findAll())
                .allMatch(profile -> profile.getVerificationStatus() == TenantVerificationStatus.VERIFIED);
        assertThat(demoContracts).hasSize(10);
        assertThat(demoContracts).filteredOn(contract -> contract.getStatus() == ContractStatus.ACTIVE).hasSize(8);
        assertThat(demoContracts).filteredOn(contract -> contract.getStatus() == ContractStatus.EXPIRED).hasSize(1);
        assertThat(demoContracts).filteredOn(contract -> contract.getStatus() == ContractStatus.TERMINATED).hasSize(1);
        assertThat(monthlyInvoices).hasSize(30);
        assertThat(monthlyInvoices).anyMatch(invoice -> invoice.getStatus() == PaymentStatus.PAID);
        assertThat(monthlyInvoices).anyMatch(invoice -> invoice.getStatus() == PaymentStatus.OVERDUE);
        assertThat(monthlyInvoices).anyMatch(invoice -> invoice.getStatus() == PaymentStatus.UNPAID);
        assertThat(monthlyInvoices).anyMatch(invoice -> invoice.getStatus() == PaymentStatus.CANCELLED);
    }
}
