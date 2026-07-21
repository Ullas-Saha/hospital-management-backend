package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.DiscountInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.DiscountTypeInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.entities.Discounts;
import com.derpstack.hospital_management_system_backend.entities.TypeOfDiscount;
import com.derpstack.hospital_management_system_backend.models.requestmodels.DiscountCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.DiscountTypeCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.DiscountUpdateRequest;
import com.derpstack.hospital_management_system_backend.repositories.CompanyUserRepository;
import com.derpstack.hospital_management_system_backend.repositories.DiscountsRepository;
import com.derpstack.hospital_management_system_backend.repositories.TypeOfDiscountRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/discounts")
@RequiredArgsConstructor
@Tag(name = "Department related endpoints", description = "Endpoints used to manage departments")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DiscountsController {
    CompanyUserRepository companyUserRepository;
    TypeOfDiscountRepository typeOfDiscountRepository;
    DiscountsRepository discountsRepository;

    @PostMapping("/types")
    @Operation(description = "Create a new Discount Type under the Sub-master's company")
    public ResponseEntity<?> createDiscountType(Authentication authentication, @RequestBody DiscountTypeCreationRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        TypeOfDiscount typeOfDiscount = TypeOfDiscount.builder()
                .company(user.getCompany())
                .name(request.getName())
                .build();

        return ResponseEntity.ok(DiscountTypeInfoDTO.fromTypeOfDiscount(typeOfDiscountRepository.save(typeOfDiscount)));
    }

    @PostMapping("/{discountTypeId}")
    @Operation(description = "Create a new Discount under the Sub-master's company")
    public ResponseEntity<?> createDiscount(Authentication authentication, @RequestBody DiscountCreationRequest request, @PathVariable Integer discountTypeId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        TypeOfDiscount typeOfDiscount = typeOfDiscountRepository.findById(discountTypeId).orElseThrow();
        Discounts newDiscount = Discounts.builder()
                .company(user.getCompany())
                .discountType(typeOfDiscount)
                .name(request.getName())
                .percentage(request.getPercentage())
                .build();

        return ResponseEntity.ok(DiscountInfoDTO.fromDiscounts(discountsRepository.save(newDiscount)));
    }

    @GetMapping("/types")
    @Operation(description = "Get discount types under the Sub-master's company")
    public ResponseEntity<?> getDiscountTypes(Authentication authentication, @RequestParam(defaultValue = "0") Integer offset, @RequestParam(defaultValue = "10") Integer limit) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        return ResponseEntity.ok(typeOfDiscountRepository.findTypeOfDiscountByCompany(user.getCompany(), PageRequest.of(offset, limit)).getContent());
    }

    @GetMapping("/")
    @Operation(description = "Get discounts under the Sub-master's company")
    public ResponseEntity<?> getDiscounts(Authentication authentication, @RequestParam(defaultValue = "0") Integer offset, @RequestParam(defaultValue = "10") Integer limit, @RequestParam(value = "active", required = false) Boolean active) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        if (active == null) {
            return ResponseEntity.ok(discountsRepository.findDiscountsByCompany(user.getCompany(), PageRequest.of(offset, limit, Sort.by("id").ascending())).getContent());
        }
        if (active) {
            return ResponseEntity.ok(discountsRepository.findDiscountsByCompanyAndActive(user.getCompany(), true, PageRequest.of(offset, limit, Sort.by("id").ascending())).getContent());
        } else {
            return ResponseEntity.ok(discountsRepository.findDiscountsByCompanyAndActive(user.getCompany(), false, PageRequest.of(offset, limit, Sort.by("id").ascending())).getContent());
        }
    }

    @PostMapping("/{discountId}/enable")
    @Operation(description = "Enable a discount if the discount is under the company of the sub-master")
    public ResponseEntity<?> enableDiscount(Authentication authentication, @PathVariable Integer discountId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Discounts discount = discountsRepository.findById(discountId).orElseThrow();
        if (!discount.getCompany().equals(user.getCompany())) {
            return ResponseEntity.status(401).build();
        }
        discount.setActive(true);
        discountsRepository.save(discount);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{discountId}/disable")
    @Operation(description = "Disable a discount if the discount is under the company of the sub-master")
    public ResponseEntity<?> disableDiscount(Authentication authentication, @PathVariable Integer discountId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Discounts discount = discountsRepository.findById(discountId).orElseThrow();
        if (!discount.getCompany().equals(user.getCompany())) {
            return ResponseEntity.status(401).build();
        }
        discount.setActive(false);
        discountsRepository.save(discount);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{discountId}")
    @Operation(description = "Delete a discount if the discount is under the company of the sub-master")
    public ResponseEntity<?> deleteDiscount(Authentication authentication, @PathVariable Integer discountId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Discounts discount = discountsRepository.findById(discountId).orElseThrow();
        if (!discount.getCompany().equals(user.getCompany())) {
            return ResponseEntity.status(401).build();
        }
        discountsRepository.delete(discount);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{discountId}")
    @Operation(description = "Update a discount if the discount is under the company of the sub-master")
    public ResponseEntity<?> updateDiscount(Authentication authentication, @PathVariable Integer discountId, @RequestBody DiscountUpdateRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Discounts discount = discountsRepository.findById(discountId).orElseThrow();

        if (!discount.getCompany().equals(user.getCompany())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (request.getDiscountTypeId() != null) {
            TypeOfDiscount typeOfDiscount = typeOfDiscountRepository.findById(request.getDiscountTypeId()).orElseThrow();
            if (!typeOfDiscount.getCompany().equals(user.getCompany())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }
            discount.setDiscountType(typeOfDiscount);
        }

        if (request.getName() != null)discount.setName(request.getName());
        if (request.getPercentage() != null)discount.setPercentage(request.getPercentage());
        return ResponseEntity.ok(DiscountInfoDTO.fromDiscounts(discountsRepository.save(discount)));
    }

    @DeleteMapping("/types/{discountTypeId}")
    @Operation(description = "Delete a discount type if the discount type is under the company of the sub-master")
    public ResponseEntity<?> deleteDiscountType(Authentication authentication, @PathVariable Integer discountTypeId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        TypeOfDiscount discountType = typeOfDiscountRepository.findById(discountTypeId).orElseThrow();
        if (!discountType.getCompany().equals(user.getCompany())) {
            return ResponseEntity.status(401).build();
        }
        typeOfDiscountRepository.delete(discountType);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/types/{discountTypeId}")
    @Operation(description = "Update a discount type if the discount type is under the company of the sub-master")
    public ResponseEntity<?> updateDiscountType(Authentication authentication, @PathVariable Integer discountTypeId, @RequestBody DiscountTypeCreationRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        TypeOfDiscount discountType = typeOfDiscountRepository.findById(discountTypeId).orElseThrow();
        if (!discountType.getCompany().equals(user.getCompany())) {
            return ResponseEntity.status(401).build();
        }
        if (request.getName() != null) discountType.setName(request.getName());
        return ResponseEntity.ok(DiscountTypeInfoDTO.fromTypeOfDiscount(typeOfDiscountRepository.save(discountType)));
    }
}
