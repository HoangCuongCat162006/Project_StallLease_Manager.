package com.stalllease.manager.billing.dto;

import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

public record RentInvoiceCreateRequest(
        @Pattern(regexp = "\\d{4}-\\d{2}", message = "Kỳ hóa đơn cần có dạng yyyy-MM")
        String billingPeriod,
        LocalDate dueDate,
        String note
) {
}
