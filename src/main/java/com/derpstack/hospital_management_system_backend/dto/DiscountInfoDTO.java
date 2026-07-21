package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Discounts;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DiscountInfoDTO {
    Integer id;
    DiscountTypeInfoDTO discountType;
    Double percentage;
    String name;

    public static DiscountInfoDTO fromDiscounts (Discounts discounts) {
        if (discounts == null) {
            return null;
        }
        return DiscountInfoDTO.builder()
                .id(discounts.getId())
                .discountType(DiscountTypeInfoDTO.fromTypeOfDiscount(discounts.getDiscountType()))
                .percentage(discounts.getPercentage())
                .name(discounts.getName())
                .build();
    }
}
