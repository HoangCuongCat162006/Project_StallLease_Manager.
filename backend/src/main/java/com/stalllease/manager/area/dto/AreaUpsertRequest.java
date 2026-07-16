package com.stalllease.manager.area.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AreaUpsertRequest(
        @NotBlank(message = "Mã khu không được để trống")
        @Size(max = 30, message = "Mã khu không được vượt quá 30 ký tự")
        String code,

        @NotBlank(message = "Tên khu không được để trống")
        @Size(max = 120, message = "Tên khu không được vượt quá 120 ký tự")
        String name,

        @Size(max = 2000, message = "Mô tả không được vượt quá 2000 ký tự")
        String description,

        @Size(max = 60, message = "Nhãn tầng không được vượt quá 60 ký tự")
        String floorLabel,

        @NotNull(message = "Thứ tự hiển thị không được để trống")
        @Min(value = 0, message = "Thứ tự hiển thị phải lớn hơn hoặc bằng 0")
        Integer displayOrder
) {
}
