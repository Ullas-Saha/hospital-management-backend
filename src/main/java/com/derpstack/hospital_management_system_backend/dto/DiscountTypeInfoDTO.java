package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.TypeOfDiscount;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DiscountTypeInfoDTO {
    Integer id;
    String name;

    public static DiscountTypeInfoDTO fromTypeOfDiscount(TypeOfDiscount typeOfDiscount) {
        return DiscountTypeInfoDTO.builder()
                .id(typeOfDiscount.getId())
                .name(typeOfDiscount.getName())
                .build();
    }
}
