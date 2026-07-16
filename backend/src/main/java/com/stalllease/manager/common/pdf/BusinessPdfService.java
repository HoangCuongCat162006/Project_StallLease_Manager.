package com.stalllease.manager.common.pdf;

import com.stalllease.manager.contract.entity.LeaseContract;
import com.stalllease.manager.payment.entity.PaymentTransaction;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class BusinessPdfService {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final NumberFormat VND_NUMBER = NumberFormat.getIntegerInstance(Locale.US);

    public byte[] contract(LeaseContract contract) {
        SimplePdfDocument document = new SimplePdfDocument();
        SimplePdfDocument.Page page = document.addPage();
        drawHeader(page, "LEASE CONTRACT", contract.getContractNumber());

        page.text(48, 722, 9, false, "CONTRACT STATUS", 0.40f, 0.42f, 0.44f)
                .text(48, 703, 13, true, contract.getStatus().name(), 0.08f, 0.45f, 0.34f)
                .text(320, 722, 9, false, "ACTIVATION DATE", 0.40f, 0.42f, 0.44f)
                .text(320, 703, 12, true, format(contract.getActivatedAt()));

        section(page, 665, "TENANT AND STALL INFORMATION");
        card(page, 48, 550, 238, 92);
        page.text(62, 622, 9, false, "TENANT", 0.40f, 0.42f, 0.44f)
                .text(62, 603, 12, true, contract.getTenantProfile().getDisplayName())
                .text(62, 583, 9, false, contract.getTenantProfile().getUser().getEmail())
                .text(62, 566, 9, false, value(contract.getTenantProfile().getPhone(), "Phone not provided"));
        card(page, 309, 550, 238, 92);
        page.text(323, 622, 9, false, "LEASED STALL", 0.40f, 0.42f, 0.44f)
                .text(323, 603, 12, true, contract.getStall().getCode() + " - " + contract.getStall().getName())
                .text(323, 583, 9, false, contract.getStall().getArea().getName())
                .text(323, 566, 9, false, "Business: " + contract.getLeaseApplication().getBusinessLine());

        section(page, 515, "LEASE SUMMARY");
        summaryItem(page, 48, 482, "START DATE", DATE.format(contract.getStartDate()));
        summaryItem(page, 220, 482, "END DATE", DATE.format(contract.getEndDate()));
        summaryItem(page, 392, 482, "MONTHLY RENT", money(contract.getMonthlyRent()));
        summaryItem(page, 48, 432, "DEPOSIT", money(contract.getDepositAmount()));
        summaryItem(page, 220, 432, "STALL SIZE", contract.getStall().getSizeM2().stripTrailingZeros().toPlainString() + " m2");
        summaryItem(page, 392, 432, "CREATED BY", contract.getCreatedBy().getFullName());

        float y = 383;
        section(page, y, "TERMS AND CONDITIONS");
        y -= 27;
        List<String> lines = SimplePdfDocument.wrap(value(contract.getTerms(), "No additional terms."), 92);
        int termIndex = 0;
        for (String line : lines) {
            if (y < 170) {
                footer(page, "StallLease Manager - Contract " + contract.getContractNumber());
                page = document.addPage();
                drawHeader(page, "LEASE CONTRACT - TERMS", contract.getContractNumber());
                y = 716;
            }
            page.text(55, y, 9.5f, false, line);
            y -= line.isBlank() ? 9 : 14;
            termIndex++;
        }

        if (termIndex == 0) {
            page.text(55, y, 9.5f, false, "No additional terms.");
            y -= 14;
        }
        if (y < 210) {
            footer(page, "StallLease Manager - Contract " + contract.getContractNumber());
            page = document.addPage();
            drawHeader(page, "LEASE CONTRACT - SIGNATURES", contract.getContractNumber());
            y = 690;
        }

        y -= 20;
        section(page, y, "SIGNATURES");
        float signatureTop = y - 32;
        page.line(70, signatureTop - 70, 265, signatureTop - 70, 0.45f, 0.46f, 0.47f)
                .line(330, signatureTop - 70, 525, signatureTop - 70, 0.45f, 0.46f, 0.47f)
                .text(113, signatureTop - 89, 9, true, "LESSOR REPRESENTATIVE")
                .text(383, signatureTop - 89, 9, true, "TENANT")
                .text(383, signatureTop - 105, 8.5f, false, contract.getTenantProfile().getDisplayName());

        footer(page, "StallLease Manager - Contract " + contract.getContractNumber());
        return document.build();
    }

    public byte[] invoice(PaymentTransaction invoice) {
        SimplePdfDocument document = new SimplePdfDocument();
        SimplePdfDocument.Page page = document.addPage();
        String invoiceNumber = "INV-" + String.format(Locale.ROOT, "%06d", invoice.getId());
        drawHeader(page, "RENT INVOICE", invoiceNumber);

        page.text(48, 722, 9, false, "BILLING PERIOD", 0.40f, 0.42f, 0.44f)
                .text(48, 702, 14, true, invoice.getBillingPeriod())
                .text(245, 722, 9, false, "DUE DATE", 0.40f, 0.42f, 0.44f)
                .text(245, 702, 12, true, format(invoice.getDueAt()))
                .text(430, 722, 9, false, "STATUS", 0.40f, 0.42f, 0.44f)
                .text(430, 702, 12, true, invoice.getStatus().name(), statusRed(invoice), statusGreen(invoice), 0.24f);

        section(page, 660, "BILL TO");
        card(page, 48, 548, 499, 89);
        page.text(64, 615, 12, true, invoice.getLeaseContract().getTenantProfile().getDisplayName())
                .text(64, 594, 9, false, invoice.getLeaseContract().getTenantProfile().getUser().getEmail())
                .text(64, 576, 9, false, value(invoice.getLeaseContract().getTenantProfile().getAddress(), "Address not provided"))
                .text(350, 615, 9, false, "CONTRACT", 0.40f, 0.42f, 0.44f)
                .text(350, 596, 10, true, invoice.getLeaseContract().getContractNumber())
                .text(350, 577, 9, false, invoice.getLeaseContract().getStall().getCode() + " - "
                        + invoice.getLeaseContract().getStall().getName());

        section(page, 514, "INVOICE DETAILS");
        page.fillRect(48, 470, 499, 28, 0.08f, 0.45f, 0.34f)
                .text(62, 480, 9, true, "DESCRIPTION", 1f, 1f, 1f)
                .text(438, 480, 9, true, "AMOUNT", 1f, 1f, 1f)
                .strokeRect(48, 403, 499, 67, 0.84f, 0.85f, 0.84f)
                .text(62, 444, 10, true, "Monthly stall rent - " + invoice.getBillingPeriod())
                .text(62, 424, 9, false, invoice.getLeaseContract().getStall().getCode() + " / "
                        + invoice.getLeaseContract().getStall().getArea().getName())
                .text(425, 434, 10, true, money(invoice.getAmount()));

        page.fillRect(325, 347, 222, 42, 0.95f, 0.96f, 0.94f)
                .text(340, 363, 10, true, "TOTAL DUE")
                .text(430, 363, 12, true, money(invoice.getAmount()), 0.08f, 0.45f, 0.34f);

        section(page, 310, "PAYMENT INFORMATION");
        card(page, 48, 191, 499, 94);
        page.text(64, 263, 9, false, "PAYMENT METHOD", 0.40f, 0.42f, 0.44f)
                .text(64, 244, 10, true, invoice.getPaymentMethod() == null ? "Not paid" : invoice.getPaymentMethod().name())
                .text(285, 263, 9, false, "TRANSACTION REFERENCE", 0.40f, 0.42f, 0.44f)
                .text(285, 244, 9, true, value(invoice.getTransactionCode(), "Not available"))
                .text(64, 216, 9, false, "PAID AT", 0.40f, 0.42f, 0.44f)
                .text(140, 216, 9, true, format(invoice.getPaidAt()))
                .text(285, 216, 9, false, "NOTE", 0.40f, 0.42f, 0.44f)
                .text(330, 216, 8.5f, false, firstLine(invoice.getNote(), 35));

        page.text(48, 145, 9, false, "This invoice is generated electronically by StallLease Manager.", 0.40f, 0.42f, 0.44f)
                .text(48, 128, 9, false, "Please retain this document with your lease records.", 0.40f, 0.42f, 0.44f);
        footer(page, "StallLease Manager - Invoice " + invoiceNumber);
        return document.build();
    }

    private void drawHeader(SimplePdfDocument.Page page, String title, String reference) {
        page.fillRect(0, 770, SimplePdfDocument.PAGE_WIDTH, 72, 0.06f, 0.35f, 0.27f)
                .text(48, 811, 12, true, "STALLLEASE MANAGER", 1f, 1f, 1f)
                .text(48, 789, 8.5f, false, "Stall leasing and operations", 0.82f, 0.93f, 0.88f)
                .text(343, 807, 18, true, title, 1f, 1f, 1f)
                .text(343, 786, 9, false, "Reference: " + reference, 0.82f, 0.93f, 0.88f);
    }

    private void section(SimplePdfDocument.Page page, float y, String title) {
        page.text(48, y, 10, true, title, 0.08f, 0.45f, 0.34f)
                .line(48, y - 8, 547, y - 8, 0.80f, 0.85f, 0.82f);
    }

    private void card(SimplePdfDocument.Page page, float x, float y, float width, float height) {
        page.fillRect(x, y, width, height, 0.98f, 0.98f, 0.96f)
                .strokeRect(x, y, width, height, 0.84f, 0.85f, 0.82f);
    }

    private void summaryItem(SimplePdfDocument.Page page, float x, float y, String label, String value) {
        page.text(x, y, 8.5f, false, label, 0.40f, 0.42f, 0.44f)
                .text(x, y - 18, 10, true, value);
    }

    private void footer(SimplePdfDocument.Page page, String text) {
        page.line(48, 54, 547, 54, 0.82f, 0.83f, 0.82f)
                .text(48, 35, 8, false, text, 0.43f, 0.45f, 0.46f)
                .text(455, 35, 8, false, "Generated " + DATE_TIME.format(LocalDateTime.now()), 0.43f, 0.45f, 0.46f);
    }

    private String money(BigDecimal value) {
        return VND_NUMBER.format(value) + " VND";
    }

    private String format(LocalDateTime value) {
        return value == null ? "Not available" : DATE_TIME.format(value);
    }

    private String value(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private String firstLine(String value, int limit) {
        String normalized = SimplePdfDocument.printable(this.value(value, "No note")).replace('\n', ' ').replace('\r', ' ');
        return normalized.length() <= limit ? normalized : normalized.substring(0, limit - 3) + "...";
    }

    private float statusRed(PaymentTransaction invoice) {
        return invoice.getStatus().name().equals("PAID") ? 0.08f : 0.72f;
    }

    private float statusGreen(PaymentTransaction invoice) {
        return invoice.getStatus().name().equals("PAID") ? 0.45f : 0.22f;
    }
}
