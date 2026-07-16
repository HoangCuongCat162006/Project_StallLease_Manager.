package com.stalllease.manager.publicsite.entity;

import com.stalllease.manager.common.model.AuditableEntity;
import com.stalllease.manager.stall.entity.Stall;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "public_lease_inquiries")
public class PublicLeaseInquiry extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stall_id")
    private Stall stall;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, length = 160)
    private String email;

    @Column(nullable = false, length = 30)
    private String phone;

    @Column(nullable = false, length = 160)
    private String businessLine;

    private LocalDate desiredStartDate;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PublicInquiryStatus status = PublicInquiryStatus.NEW;

    @Column(columnDefinition = "TEXT")
    private String staffNote;

    protected PublicLeaseInquiry() {
    }

    public PublicLeaseInquiry(
            Stall stall,
            String fullName,
            String email,
            String phone,
            String businessLine,
            LocalDate desiredStartDate,
            String message
    ) {
        this.stall = stall;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.businessLine = businessLine;
        this.desiredStartDate = desiredStartDate;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public Stall getStall() {
        return stall;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getBusinessLine() {
        return businessLine;
    }

    public LocalDate getDesiredStartDate() {
        return desiredStartDate;
    }

    public String getMessage() {
        return message;
    }

    public PublicInquiryStatus getStatus() {
        return status;
    }

    public void setStatus(PublicInquiryStatus status) {
        this.status = status;
    }

    public String getStaffNote() {
        return staffNote;
    }

    public void setStaffNote(String staffNote) {
        this.staffNote = staffNote;
    }
}
