package com.derpstack.hospital_management_system_backend.models.responsemodels;

import com.derpstack.hospital_management_system_backend.dto.CompanyUserInfoDTO;
import org.springframework.data.domain.Page;

public record PaginatedResponse<T>(
        Integer totalPages,
        Long totalElements,
        Integer pageNumber,
        Integer pageSize,
        Iterable<T> data
) {
    public static PaginatedResponse<CompanyUserInfoDTO> from(
            Page<CompanyUserInfoDTO> page
    ) {
        return new PaginatedResponse<>(page.getTotalPages(),
                page.getTotalElements(),
                page.getNumber(),
                page.getSize(),
                page.getContent());

    }
}
