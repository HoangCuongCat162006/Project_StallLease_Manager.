package com.stalllease.manager.publicsite.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record PublicLeaseInquiryRequest(
        Long stallId,

        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 120, message = "Họ tên không được vượt quá 120 ký tự")
        String fullName,

        @NotBlank(message = "Email không được để trống")
        @Email(message = "Email không hợp lệ")
        String email,

        @NotBlank(message = "Số điện thoại không được để trống")
        @Size(max = 30, message = "Số điện thoại không được vượt quá 30 ký tự")
        String phone,

        @NotBlank(message = "Ngành hàng không được để trống")
        @Size(max = 160, message = "Ngành hàng không được vượt quá 160 ký tự")
        String businessLine,

        @FutureOrPresent(message = "Ngày dự kiến bắt đầu không được ở quá khứ")
        LocalDate desiredStartDate,

        @Size(max = 2000, message = "Nội dung trao đổi không được vượt quá 2000 ký tự")
        String message
) {
}
