package com.derpstack.hospital_management_system_backend.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import lombok.experimental.FieldDefaults;

import jakarta.persistence.*;

@Entity
@Table(name = "discounts")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Discounts {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    @JoinColumn(name = "company", nullable = false)
            @JsonIgnore
    Companies company;

    @ManyToOne
    @JoinColumn(name = "discount_type", nullable = false)
    TypeOfDiscount discountType;

    String name;

    @Column(name = "percentage")
    Double percentage;

    @Column(name = "active", nullable = false)
    @Builder.Default
    Boolean active = true;
}