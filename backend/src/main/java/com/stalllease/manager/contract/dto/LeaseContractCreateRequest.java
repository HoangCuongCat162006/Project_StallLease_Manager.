package com.stalllease.manager.contract.dto;

import jakarta.validation.constraints.Size;

public record LeaseContractCreateRequest(
        @Size(max = 4000, message = "Điều khoản hợp đồng tối đa 4000 ký tự")
        String terms
) {
}
