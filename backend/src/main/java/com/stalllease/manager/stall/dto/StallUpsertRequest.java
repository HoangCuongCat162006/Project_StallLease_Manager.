package com.stalllease.manager.stall.dto;

import com.stalllease.manager.stall.entity.StallStatus;
import com.stalllease.manager.stall.entity.StallType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record StallUpsertRequest(
        @NotNull(message = "Khu vực không được để trống")
        Long areaId,

        @NotBlank(message = "Mã gian không được để trống")
        @Size(max = 40, message = "Mã gian không được vượt quá 40 ký tự")
        String code,

        @NotBlank(message = "Tên gian không được để trống")
        @Size(max = 120, message = "Tên gian không được vượt quá 120 ký tự")
        String name,

        @NotNull(message = "Loại gian không được để trống")
        StallType type,

        @NotNull(message = "Diện tích không được để trống")
        @DecimalMin(value = "0.01", message = "Diện tích phải lớn hơn 0")
        BigDecimal sizeM2,

        @NotNull(message = "Giá thuê không được để trống")
        @DecimalMin(value = "0.00", message = "Giá thuê không được âm")
        BigDecimal monthlyPrice,

        @NotNull(message = "Tiền cọc không được để trống")
        @DecimalMin(value = "0.00", message = "Tiền cọc không được âm")
        BigDecimal depositAmount,

        @NotNull(message = "Trạng thái không được để trống")
        StallStatus status,

        @Size(max = 3000, message = "Mô tả không được vượt quá 3000 ký tự")
        String description,

        @Size(max = 255, message = "URL ảnh không được vượt quá 255 ký tự")
        String imageUrl,

        @NotNull(message = "Hàng trên sơ đồ không được để trống")
        @Min(value = 1, message = "Hàng trên sơ đồ phải từ 1")
        Integer gridRow,

        @NotNull(message = "Cột trên sơ đồ không được để trống")
        @Min(value = 1, message = "Cột trên sơ đồ phải từ 1")
        Integer gridCol
) {
}
