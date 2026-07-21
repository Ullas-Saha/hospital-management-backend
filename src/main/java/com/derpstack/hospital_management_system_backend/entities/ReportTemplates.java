package com.derpstack.hospital_management_system_backend.entities;

import com.derpstack.hospital_management_system_backend.enums.ReportTemplateType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "report_templates")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReportTemplates {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    @JoinColumn(name = "company", nullable = false)
    Companies company;

    @Column(name = "footerPath")
    String footerPath;

    @Column(name = "footerHeight")
    Double footerHeight;

    @Column(name = "footerWidth")
    Double footerWidth;

    @Column(name = "headerPath")
    String headerPath;

    @Column(name = "headerHeight")
    Double headerHeight;

    @Column(name = "headerWidth")
    Double headerWidth;

    @Column(name = "watermarkPath")
    String watermarkPath;

    @Column(name = "watermarkHeight")
    Double watermarkHeight;

    @Column(name = "watermarkWidth")
    Double watermarkWidth;

    @Enumerated(EnumType.STRING)
    @Column(name = "templateType")
    ReportTemplateType templateType;
}