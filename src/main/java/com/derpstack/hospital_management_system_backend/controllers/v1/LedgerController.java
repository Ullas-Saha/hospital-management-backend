package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.LedgerGroupDTO;
import com.derpstack.hospital_management_system_backend.dto.LedgerInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.LedgerTransactionDTO;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.entities.Ledger;
import com.derpstack.hospital_management_system_backend.entities.LedgerGroup;
import com.derpstack.hospital_management_system_backend.entities.LedgerTransactions;
import com.derpstack.hospital_management_system_backend.enums.LedgerType;
import com.derpstack.hospital_management_system_backend.models.requestmodels.LedgerCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.LedgerGroupCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.LedgerTransactionCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ErrorResponse;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import com.derpstack.hospital_management_system_backend.repositories.CompanyUserRepository;
import com.derpstack.hospital_management_system_backend.repositories.LedgerGroupRepository;
import com.derpstack.hospital_management_system_backend.repositories.LedgerRepository;
import com.derpstack.hospital_management_system_backend.repositories.LedgerTransactionRepository;
import com.derpstack.hospital_management_system_backend.specifications.LedgerSpecification;
import com.derpstack.hospital_management_system_backend.specifications.LedgerTransactionSpecification;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.Instant;

@RestController
@RequestMapping("/api/v1/ledger")
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Tag(
        name = "Ledger Related Endpoints",
        description = "Endpoint used manage ledgers, ledger groups, and ledger transactions."
)
public class LedgerController {
    LedgerRepository ledgerRepository;
    LedgerGroupRepository ledgerGroupRepository;
    LedgerTransactionRepository ledgerTransactionRepository;
    CompanyUserRepository companyUserRepository;

    @PostMapping("/group")
    public ResponseEntity<?> createLedgerGroup(@RequestBody LedgerGroupCreationRequest request, Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        LedgerGroup ledgerGroup = LedgerGroup.builder()
                .name(request.name())
                .company(user.getCompany())
                .build();

        return ResponseEntity.ok(LedgerGroupDTO.from(ledgerGroupRepository.save(ledgerGroup)));
    }

    @GetMapping("/group/{id}")
    public ResponseEntity<LedgerGroupDTO> getLedgerGroupById(@PathVariable Integer id) {
        LedgerGroup ledgerGroup = ledgerGroupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ledger group not found with id: " + id));
        return ResponseEntity.ok(LedgerGroupDTO.from(ledgerGroup));
    }

    @GetMapping("/group")
    public ResponseEntity<?> getAllLedgerGroups(
            Authentication authentication,
            @RequestParam(required = false, defaultValue = "10") Integer limit,
            @RequestParam(required = false, defaultValue = "0") Integer offset
    ) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Page<LedgerGroup> ledgerGroups = ledgerGroupRepository.findAllByCompany(user.getCompany(), PageRequest.of(offset, limit, Sort.by("name").ascending()));
        return ResponseEntity.ok(
                new PaginatedResponse<>(
                        ledgerGroups.getTotalPages(),
                        ledgerGroups.getTotalElements(),
                        ledgerGroups.getNumber(),
                        ledgerGroups.getSize(),
                        ledgerGroups.getContent().stream().map(LedgerGroupDTO::from).toList()
                )
        );
    }

    @PutMapping("/group/{id}")
    public ResponseEntity<?> updateLedgerGroup(
            @PathVariable Integer id,
            @RequestBody LedgerGroupCreationRequest request,
            Authentication authentication
    ) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        LedgerGroup ledgerGroup = ledgerGroupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ledger group not found with id: " + id));

        if (!ledgerGroup.getCompany().equals(user.getCompany())) {
            throw new RuntimeException("Unauthorized to update this ledger group");
        }

        ledgerGroup.setName(request.name());
        return ResponseEntity.ok(LedgerGroupDTO.from(ledgerGroupRepository.save(ledgerGroup)));
    }

    @DeleteMapping("/group/{id}")
    public ResponseEntity<?> deleteLedgerGroup(@PathVariable Integer id, Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        LedgerGroup ledgerGroup = ledgerGroupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ledger group not found with id: " + id));

        if (!ledgerGroup.getCompany().equals(user.getCompany())) {
            throw new RuntimeException("Unauthorized to delete this ledger group");
        }

        ledgerGroupRepository.delete(ledgerGroup);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/ledger")
    public ResponseEntity<?> createLedger(@RequestBody LedgerCreationRequest request, Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        if (request.groupId() == null) {
            return ResponseEntity.badRequest().body(
                    ErrorResponse.builder()
                            .error("LEDGER_GROUP_NOT_FOUND")
                            .description("Ledger group ID is required to create a ledger.").build()
            );
        }
        LedgerGroup ledgerGroup = ledgerGroupRepository.findById(request.groupId())
                .orElseThrow(() -> new RuntimeException("Ledger group not found with id: " + request.groupId()));

        Ledger ledger = Ledger.builder()
                .name(request.name())
                .type(request.type())
                .ledgerGroup(ledgerGroup)
                .company(user.getCompany())
                .build();

        return ResponseEntity.ok(LedgerInfoDTO.from(ledgerRepository.save(ledger)));
    }

    @GetMapping("/ledger/{id}")
    public ResponseEntity<LedgerInfoDTO> getLedgerById(@PathVariable Integer id) {
        Ledger ledger = ledgerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ledger not found with id: " + id));
        return ResponseEntity.ok(LedgerInfoDTO.from(ledger));
    }

    @GetMapping("/ledger")
    public ResponseEntity<?> getAllLedgers(
            Authentication authentication,
            @RequestParam(required = false, defaultValue = "10") Integer limit,
            @RequestParam(required = false, defaultValue = "0") Integer offset,
            @RequestParam(required = false) LedgerType ledgerType,
            @RequestParam(required = false) Integer groupId,
            @RequestParam(required = false) String name
    ) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Specification<Ledger> spec = LedgerSpecification.filterByCriteria(
                name,
                groupId != null ? ledgerGroupRepository.findById(groupId).orElseThrow(() -> new RuntimeException("Ledger group not found with id: " + groupId)) : null,
                ledgerType,
                user.getCompany()
        );
        Page<Ledger> ledgers = ledgerRepository.findAll(spec, PageRequest.of(offset, limit, Sort.by("name").ascending()));
        return ResponseEntity.ok(
                new PaginatedResponse<>(
                        ledgers.getTotalPages(),
                        ledgers.getTotalElements(),
                        ledgers.getNumber(),
                        ledgers.getSize(),
                        ledgers.getContent().stream().map(LedgerInfoDTO::from).toList()
                )
        );
    }

    @PutMapping("/ledger/{id}")
    public ResponseEntity<?> updateLedger(
            @PathVariable Integer id,
            @RequestBody LedgerCreationRequest request,
            Authentication authentication
    ) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Ledger ledger = ledgerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ledger not found with id: " + id));

        if (!ledger.getCompany().equals(user.getCompany())) {
            throw new RuntimeException("Unauthorized to update this ledger");
        }

        LedgerGroup ledgerGroup = ledgerGroupRepository.findById(request.groupId()).orElseThrow();

        ledger.setName(request.name());
        ledger.setType(request.type());
        ledger.setLedgerGroup(ledgerGroup);
        return ResponseEntity.ok(LedgerInfoDTO.from(ledgerRepository.save(ledger)));
    }

    @DeleteMapping("/ledger/{id}")
    public ResponseEntity<?> deleteLedger(@PathVariable Integer id, Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Ledger ledger = ledgerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ledger not found with id: " + id));

        if (!ledger.getCompany().equals(user.getCompany())) {
            throw new RuntimeException("Unauthorized to delete this ledger");
        }

        ledgerRepository.delete(ledger);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/ledger/transactions")
    public ResponseEntity<?> createLedgerTransaction(@RequestBody LedgerTransactionCreationRequest request, Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Ledger ledger = ledgerRepository.findById(request.ledgerId())
                .orElseThrow(() -> new RuntimeException("Ledger not found with id: " + request.ledgerId()));
        if (!ledger.getCompany().equals(user.getCompany())) {
            throw new RuntimeException("Unauthorized to create transaction for this ledger");
        }
        LedgerGroup ledgerGroup = ledgerGroupRepository.findById(request.groupId())
                .orElseThrow(() -> new RuntimeException("Ledger group not found with id: " + request.groupId()));
        if (!ledgerGroup.getCompany().equals(user.getCompany())) {
            throw new RuntimeException("Unauthorized to create transaction for this ledger group");
        }

        LedgerTransactions transaction = LedgerTransactions.builder()
                .ledgerGroup(ledgerGroup)
                .ledger(ledger)
                .amount(request.amount())
                .reason(request.reason())
                .paidBy(user)
                .paymentMode(request.paymentMode())
                .createdAt(Timestamp.from(Instant.now()))
                .company(user.getCompany())
                .transactionID(request.transactionId())
                .build();
        return ResponseEntity.ok(LedgerTransactionDTO.from(ledgerTransactionRepository.save(transaction)));
    }

    @GetMapping("/ledger/transactions/{id}")
    public ResponseEntity<LedgerTransactionDTO> getLedgerTransactionById(@PathVariable Integer id) {
        LedgerTransactions transaction = ledgerTransactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ledger transaction not found with id: " + id));
        return ResponseEntity.ok(LedgerTransactionDTO.from(transaction));
    }

    @GetMapping("/ledger/transactions")
    public ResponseEntity<?> getAllLedgerTransactions(
            Authentication authentication,
            @RequestParam(required = false, defaultValue = "10") Integer limit,
            @RequestParam(required = false, defaultValue = "0") Integer offset,
            @RequestParam(required = false) Integer ledgerId,
            @RequestParam(required = false) Integer groupId,
            @RequestParam(required = false) LedgerType ledgerType) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Specification<LedgerTransactions> spec = LedgerTransactionSpecification.filterByCriteria(
                ledgerId != null ? ledgerRepository.findById(ledgerId).orElseThrow(() -> new RuntimeException("Ledger not found with id: " + ledgerId)) : null,
                groupId != null ? ledgerGroupRepository.findById(groupId).orElseThrow(() -> new RuntimeException("Ledger group not found with id: " + groupId)) : null,
                user.getCompany(),
                ledgerType
        );
        Page<LedgerTransactions> transactions = ledgerTransactionRepository.findAll(spec, PageRequest.of(offset, limit, Sort.by(Sort.Order.desc("createdAt").nullsLast())));
        return ResponseEntity.ok(
                new PaginatedResponse<>(
                        transactions.getTotalPages(),
                        transactions.getTotalElements(),
                        transactions.getNumber(),
                        transactions.getSize(),
                        transactions.getContent().stream().map(LedgerTransactionDTO::from).toList()
                )
        );
    }

    @PutMapping("/ledger/transactions/{id}")
    public ResponseEntity<?> updateLedgerTransaction(
            @PathVariable Integer id,
            @RequestBody LedgerTransactionCreationRequest request,
            Authentication authentication
    ) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        LedgerTransactions transaction = ledgerTransactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ledger transaction not found with id: " + id));

        if (!transaction.getLedger().getCompany().equals(user.getCompany())) {
            throw new RuntimeException("Unauthorized to update this transaction");
        }

        if (request.amount() != null )transaction.setAmount(request.amount());
        if (request.reason() != null) transaction.setReason(request.reason());
        if (request.paymentMode() != null) transaction.setPaymentMode(request.paymentMode());
        if (request.transactionId() != null) transaction.setTransactionID(request.transactionId());
        return ResponseEntity.ok(LedgerTransactionDTO.from(ledgerTransactionRepository.save(transaction)));
    }

    @DeleteMapping("/ledger/transactions/{id}")
    public ResponseEntity<?> deleteLedgerTransaction(@PathVariable Integer id, Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        LedgerTransactions transaction = ledgerTransactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ledger transaction not found with id: " + id));

        if (!transaction.getLedger().getCompany().equals(user.getCompany())) {
            throw new RuntimeException("Unauthorized to delete this transaction");
        }

        ledgerTransactionRepository.delete(transaction);
        return ResponseEntity.noContent().build();
    }
}
