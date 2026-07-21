package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.*;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.MarketExecType;
import com.derpstack.hospital_management_system_backend.enums.Modules;
import com.derpstack.hospital_management_system_backend.enums.ReferralType;
import com.derpstack.hospital_management_system_backend.enums.UserRight;
import com.derpstack.hospital_management_system_backend.models.requestmodels.*;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.ReferralManagementService;
import com.derpstack.hospital_management_system_backend.service.StorageService;
import com.derpstack.hospital_management_system_backend.specifications.GlobalReferralsSpecification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/doctors")
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
public class DoctorsController {

    PasswordEncoder passwordEncoder;
    UserPassRepository userPassRepository;
    CompanyUserRepository companyUserRepository;
    DoctorsRepository doctorsRepository;
    SchedulesRepository schedulesRepository;
    ScheduleEntriesRepository scheduleEntriesRepository;
    StorageService storageService;
    ReferralsRepository referralsRepository;
    MarketExecRepository marketExecRepository;
    GlobalReferralsRepository globalReferralsRepository;
    ReferralManagementService referralManagementService;
    AssociatesRepository associatesRepository;
    ScheduleAssociateFeeRepository scheduleAssociateFeeRepository;

    @PostMapping("/")
    @Transactional(rollbackOn = Exception.class)
    public ResponseEntity<?> createDoctor(@RequestBody DoctorReferralCreationRequest request, Authentication authentication) {
        UserPass userPass = UserPass.builder()
                .username(request.getDoctor().getUsername())
                .email(request.getDoctor().getEmail())
                .password(passwordEncoder.encode(request.getDoctor().getPassword()))
                .rights(List.of(UserRight.DOCTOR))
                .modules(List.of(Modules.DOCTOR_CONSULTATION))
                .build();
        UserPass savedUser = userPassRepository.save(userPass);

        CompanyUsers authenticatedUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        CompanyUsers companyUser = CompanyUsers.builder()
                .company(authenticatedUser.getCompany())
                .code(request.getDoctor().getCode())
                .name(request.getDoctor().getName())
                .gender(request.getDoctor().getGender())
                .address(request.getDoctor().getAddress())
                .phone(request.getDoctor().getPhone())
                .active(true)
                .userPass(savedUser)
                .build();
        CompanyUsers savedCompanyUser = companyUserRepository.save(companyUser);

        Doctors doctor = Doctors.builder()
                .id(savedCompanyUser.getId())
                .speciality(request.getDoctor().getSpeciality())
                .altName(request.getDoctor().getAltName())
                .altName2(request.getDoctor().getAltName2())
                .regNo(request.getDoctor().getRegNo())
                .religion(request.getDoctor().getReligion())
                .gender(request.getDoctor().getGender())
                .identifier(request.getDoctor().getIdentifier())
                .address(request.getDoctor().getAddress())
                .pinCode(request.getDoctor().getPinCode())
                .dob(request.getDoctor().getDob())
                .position(request.getDoctor().getPosition())
                .appointDate(request.getDoctor().getAppointDate())
                .whatsappNo(request.getDoctor().getWhatsappNo())
                .degree(request.getDoctor().getDegree())
                .married(request.getDoctor().getMarried())
                .anniversary(request.getDoctor().getAnniversary())
                .spouseDoctor(request.getDoctor().getSpouseDoctor())
                .spouseName(request.getDoctor().getSpouseName())
                .noOfChildren(request.getDoctor().getNoOfChildren())
                .drinks(request.getDoctor().getDrinks())
                .typeOfDrink(request.getDoctor().getTypeOfDrink())
                .movies(request.getDoctor().getMovies())
                .movieLang(request.getDoctor().getMovieLang())
                .cricket(request.getDoctor().getCricket())
                .phone(request.getDoctor().getPhone())
                .football(request.getDoctor().getFootball())
                .music(request.getDoctor().getMusic())
                .musicLang(request.getDoctor().getMusicLang())
                .mktExecName(request.getDoctor().getMktExecName())
                .type(request.getDoctor().getType())
                .companyUser(savedCompanyUser)
                .active(true)
                .build();

        Doctors savedDoctor = doctorsRepository.save(doctor);
        MarketExec marketExec = request.getReferral().getMarketingExecId() == null ? null : marketExecRepository.findById(request.getReferral().getMarketingExecId()).orElse(null);
        Referrals referral = Referrals.builder()
                .doctor(savedDoctor)
                .marketExec(marketExec)
                .company(companyUser.getCompany())
                .referral(request.getReferral().getReferral())
                .refMode(request.getReferral().getRefMode())
                .nameInCheque(request.getReferral().getNameInCheque())
                .panNo(request.getReferral().getPanNo())
                .tdsField(request.getReferral().getTdsField())
                .tds(request.getReferral().getTds())
                .ipType(request.getReferral().getIpType())
                .build();

        Referrals savedReferral = referralsRepository.save(referral);

        List<GlobalReferrals> globalReferrals = globalReferralsRepository.findAll(
                GlobalReferralsSpecification.filterByCriteria(
                        savedReferral.getMarketExec() == null ? MarketExecType.UNCOVER : MarketExecType.COVER,
                        ReferralType.DOCTOR,
                        savedReferral.getCompany()
                )
        );

        referralManagementService.setGlobalReferralsForReferral(savedReferral.getId(), Set.copyOf(globalReferrals.stream().map(GlobalReferrals::getId).toList()));


        return ResponseEntity.ok().build();
    }

    @PostMapping("/only/doctor")
    @Transactional(rollbackOn = Exception.class)
    ResponseEntity<?> createDoctorOnly(@RequestBody DoctorCreationRequest request, Authentication authentication) {
        UserPass userPass = UserPass.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .rights(List.of(UserRight.DOCTOR))
                .modules(List.of(Modules.DOCTOR_CONSULTATION))
                .build();

        UserPass savedUser = userPassRepository.save(userPass);

        CompanyUsers authenticatedUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        CompanyUsers companyUser = CompanyUsers.builder()
                .company(authenticatedUser.getCompany())
                .code(request.getCode())
                .name(request.getName())
                .gender(request.getGender())
                .address(request.getAddress())
                .phone(request.getPhone())
                .active(true)
                .userPass(savedUser)
                .build();
        CompanyUsers savedCompanyUser = companyUserRepository.save(companyUser);

        Doctors doctor = Doctors.builder()
                .id(savedCompanyUser.getId())
                .speciality(request.getSpeciality())
                .altName(request.getAltName())
                .altName2(request.getAltName2())
                .regNo(request.getRegNo())
                .religion(request.getReligion())
                .gender(request.getGender())
                .identifier(request.getIdentifier())
                .address(request.getAddress())
                .pinCode(request.getPinCode())
                .dob(request.getDob())
                .appointDate(request.getAppointDate())
                .whatsappNo(request.getWhatsappNo())
                .position(request.getPosition())
                .degree(request.getDegree())
                .married(request.getMarried())
                .anniversary(request.getAnniversary())
                .spouseDoctor(request.getSpouseDoctor())
                .spouseName(request.getSpouseName())
                .noOfChildren(request.getNoOfChildren())
                .drinks(request.getDrinks())
                .typeOfDrink(request.getTypeOfDrink())
                .movies(request.getMovies())
                .movieLang(request.getMovieLang())
                .cricket(request.getCricket())
                .phone(request.getPhone())
                .football(request.getFootball())
                .music(request.getMusic())
                .musicLang(request.getMusicLang())
                .mktExecName(request.getMktExecName())
                .type(request.getType())
                .companyUser(savedCompanyUser)
                .active(true)
                .build();

        Doctors savedDoctor = doctorsRepository.save(doctor);
        List<Referrals> doctorReferrals = referralsRepository.findReferralsByDoctor(savedDoctor);

        return ResponseEntity.ok(DoctorInfoDTO.fromEntity(savedDoctor, doctorReferrals));
    }

    @PutMapping("/{doctorId}")
    ResponseEntity<?> updateDoctor(@PathVariable Integer doctorId, @RequestBody DoctorReferralCreationRequest request) {
        DoctorCreationRequest doctorRequest = request.getDoctor();
        Doctors doctor = doctorsRepository.findById(doctorId).orElseThrow();
        if (doctorRequest != null){
            if (doctorRequest.getEmail() != null && userPassRepository.existsByEmail(doctorRequest.getEmail()) && !doctor.getCompanyUser().getUserPass().getEmail().equals(doctorRequest.getEmail())) {
                return ResponseEntity.badRequest().body("Email already exists");
            }
            if (doctorRequest.getAltName() != null) doctor.setAltName(doctorRequest.getAltName());
            if (doctorRequest.getAltName2() != null) doctor.setAltName2(doctorRequest.getAltName2());
            if (doctorRequest.getRegNo() != null) doctor.setRegNo(doctorRequest.getRegNo());
            if (doctorRequest.getReligion() != null) doctor.setReligion(doctorRequest.getReligion());
            if (doctorRequest.getGender() != null) doctor.setGender(doctorRequest.getGender());
            if (doctorRequest.getIdentifier() != null) doctor.setIdentifier(doctorRequest.getIdentifier());
            if (doctorRequest.getAddress() != null) doctor.setAddress(doctorRequest.getAddress());
            if (doctorRequest.getPinCode() != null) doctor.setPinCode(doctorRequest.getPinCode());
            if (doctorRequest.getDob() != null) doctor.setDob(doctorRequest.getDob());
            if (doctorRequest.getPosition() != null) doctor.setPosition(doctorRequest.getPosition());
            if (doctorRequest.getAppointDate() != null) doctor.setAppointDate(doctorRequest.getAppointDate());
            if (doctorRequest.getWhatsappNo() != null) doctor.setWhatsappNo(doctorRequest.getWhatsappNo());
            if (doctorRequest.getDegree() != null) doctor.setDegree(doctorRequest.getDegree());
            if (doctorRequest.getMarried()!= null) doctor.setMarried(doctorRequest.getMarried());
            if (doctorRequest.getAnniversary() != null) doctor.setAnniversary(doctorRequest.getAnniversary());
            if (doctorRequest.getSpouseDoctor() != null) doctor.setSpouseDoctor(doctorRequest.getSpouseDoctor());
            if (doctorRequest.getSpouseName() != null) doctor.setSpouseName(doctorRequest.getSpouseName());
            if (doctorRequest.getDrinks() != null) doctor.setDrinks(doctorRequest.getDrinks());
            if (doctorRequest.getCricket() != null) doctor.setCricket(doctorRequest.getCricket());
            if (doctorRequest.getFootball() != null) doctor.setFootball(doctorRequest.getFootball());
            if (doctorRequest.getMusic() != null) doctor.setMusic(doctorRequest.getMusic());
            if (doctorRequest.getMovies() != null) doctor.setMovies(true);
            if (doctorRequest.getTypeOfDrink() != null) doctor.setTypeOfDrink(doctorRequest.getTypeOfDrink());
            if (doctorRequest.getMovieLang() != null) doctor.setMovieLang(doctorRequest.getMovieLang());
            if (doctorRequest.getMusicLang() != null) doctor.setMusicLang(doctorRequest.getMusicLang());
            if (doctorRequest.getNoOfChildren() != null) doctor.setNoOfChildren(doctorRequest.getNoOfChildren());
            if (doctorRequest.getPhone() != null) doctor.setPhone(doctorRequest.getPhone());
            if (doctorRequest.getMktExecName() != null) doctor.setMktExecName(doctorRequest.getMktExecName());
            if (doctorRequest.getType() != null) doctor.setType(doctorRequest.getType());
            if (doctorRequest.getSpeciality() != null) doctor.setSpeciality(doctorRequest.getSpeciality());
            if (doctorRequest.getActive() != null) doctor.setActive(doctorRequest.getActive());
            doctorsRepository.save(doctor);

            CompanyUsers doctorUser = doctor.getCompanyUser();

            if (doctorRequest.getCode() != null) doctorUser.setCode(doctorRequest.getCode());
            if (doctorRequest.getName() != null) doctorUser.setName(doctorRequest.getName());
            if (doctorRequest.getGender() != null) doctorUser.setGender(doctorRequest.getGender());
            if (doctorRequest.getAddress() != null) doctorUser.setAddress(doctorRequest.getAddress());
            if (doctorRequest.getPhone() != null) doctorUser.setPhone(doctorRequest.getPhone());

            companyUserRepository.save(doctorUser);

            if (doctorRequest.getEmail() != null) {
                UserPass userPass = doctorUser.getUserPass();
                userPass.setEmail(doctorRequest.getEmail());
                userPassRepository.save(userPass);
            }
        }

        ReferralCreationRequest referralRequest = request.getReferral();
        if (referralRequest != null) {
            List<Referrals> referrals = referralsRepository.findReferralsByDoctor(doctor);
            referralsRepository.saveAll(referrals.stream().peek(x-> {
                if (referralRequest.getReferral() != null) x.setReferral(referralRequest.getReferral());
                if (referralRequest.getRefMode() != null) x.setRefMode(referralRequest.getRefMode());
                if (referralRequest.getNameInCheque() != null) x.setNameInCheque(referralRequest.getNameInCheque());
                if (referralRequest.getPanNo() != null) x.setPanNo(referralRequest.getPanNo());
                if (referralRequest.getTdsField() != null) x.setTdsField(referralRequest.getTdsField());
                if (referralRequest.getTds() != null) x.setTds(referralRequest.getTds());
                if (referralRequest.getIpType() != null) x.setIpType(referralRequest.getIpType());
                if (referralRequest.getCalculationType() != null) x.setCalculationType(referralRequest.getCalculationType());
                if (referralRequest.getMarketingExecId() != null) {
                    MarketExec marketExec = marketExecRepository.findById(referralRequest.getMarketingExecId()).orElse(null);
                    x.setMarketExec(marketExec);
                }
                Referrals savedReferral =  referralsRepository.save(x);

                List<GlobalReferrals> globalReferrals = globalReferralsRepository.findAll(
                        GlobalReferralsSpecification.filterByCriteria(
                                savedReferral.getMarketExec() == null ? MarketExecType.UNCOVER : MarketExecType.COVER,
                                ReferralType.DOCTOR,
                                savedReferral.getCompany()
                        )
                );
                referralManagementService.setGlobalReferralsForReferral(savedReferral.getId(), Set.copyOf(globalReferrals.stream().map(GlobalReferrals::getId).toList()));
            }).toList());
        }
        return ResponseEntity.ok().build();
    }

    @PostMapping("/signature/upload/{doctorId}")
    public ResponseEntity<?> uploadSignature(Authentication authentication, @RequestParam("file") MultipartFile file, @PathVariable Integer doctorId) {
        Doctors doctor = doctorsRepository.findById(doctorId).orElseThrow();
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        String signaturePath = storageService.storeDoctorSignature(user.getCompany().getId(), doctorId, file);
        doctor.setSignaturePath(signaturePath);
        doctorsRepository.save(doctor);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/signature/{doctorId}")
    public ResponseEntity<?> getSignature(@PathVariable Integer doctorId) throws IOException {
        Doctors doctor = doctorsRepository.findById(doctorId).orElseThrow();
        Path path = Paths.get("images" + "/" + "signatures" + "/" + doctor.getSignaturePath());
        byte[] imageBytes = Files.readAllBytes(path);
        String base64Image = Base64.getEncoder().encodeToString(imageBytes);
        return ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN).body(base64Image);
    }

    @PostMapping("/schedule/{doctorId}")
    @Transactional(rollbackOn = Exception.class)
    public ResponseEntity<?> createSchedule(@RequestBody ScheduleCreationRequest request, @PathVariable Integer doctorId) {
        Doctors doctor = doctorsRepository.findById(doctorId).orElseThrow();
        Companies company = doctor.getCompanyUser().getCompany();

        if (schedulesRepository.existsByDoctor(doctor)) {
            return ResponseEntity.badRequest().body("Doctor already has a schedule. Please update the existing schedule instead.");
        }

        Schedules schedule = Schedules.builder()
                .doctor(doctor)
                .company(company)
                .docOnCall(request.getDocOnCall())
                .deactiveSchedule(request.getDeactiveSchedule())
                .paymentMode(request.getPaymentMode())
                .paymentFrequency(request.getPaymentFrequency())
                .appointmentMode(request.getAppointmentMode())
                .webActivity(request.getWebActivity())
                .build();

        Schedules savedSchedule = schedulesRepository.save(schedule);

        List<ScheduleEntries> scheduleEntries = request.getEntries().stream()
                .map(x -> ScheduleEntries.builder()
                        .schedule(savedSchedule)
                        .day(x.getDay())
                        .startTime(x.getStartTime())
                        .endTime(x.getEndTime())
                        .maxPatients(x.getMaxPatients())
                        .build())
                .toList();

        scheduleEntriesRepository.saveAll(scheduleEntries);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/schedule/{scheduleId}/entry")
    @Transactional(rollbackOn = Exception.class)
    ResponseEntity<?> createScheduleEntry(@RequestBody ScheduleEntryCreationRequest request, @PathVariable Integer scheduleId) {
        Schedules schedule = schedulesRepository.findById(scheduleId).orElseThrow();

        ScheduleEntries entry = ScheduleEntries.builder()
                .schedule(schedule)
                .day(request.getDay())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .maxPatients(request.getMaxPatients())
                .build();

        scheduleEntriesRepository.save(entry);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/schedule/{doctorId}/fees")
    @Transactional(rollbackOn = Exception.class)
    ResponseEntity<?> addScheduleFees(@RequestBody ScheduleFeesCreationRequest request, @PathVariable Integer doctorId) {
        Doctors doctor = doctorsRepository.findById(doctorId).orElseThrow();
        Associates associates = associatesRepository.findById(request.associateId()).orElseThrow();

        ScheduleAssociateFeeId id = ScheduleAssociateFeeId.builder()
                .doctors(doctor)
                .associates(associates)
                .build();

        Optional<ScheduleAssociateFee> fee = scheduleAssociateFeeRepository.findById(id);

        if (fee.isPresent()) {
            ScheduleAssociateFee existingFee = fee.get();
            if (request.branch() != null) existingFee.setBranch(request.branch());
            if (request.slots() != null) existingFee.setSlots(request.slots());
            if (request.fees() != null) existingFee.setFees(request.fees());
            if (request.checkUpInterval() != null) existingFee.setCheckUpInterval(request.checkUpInterval());
            if (request.labProcPercentage() != null) existingFee.setLabProcPercentage(request.labProcPercentage());
            if (request.labProcAmt() != null) existingFee.setLabProcAmt(request.labProcAmt());
            scheduleAssociateFeeRepository.save(existingFee);
        } else {
            ScheduleAssociateFee newFee = ScheduleAssociateFee.builder()
                    .doctors(doctor)
                    .associates(associates)
                    .fees(request.fees())
                    .slots(request.slots())
                    .branch(request.branch())
                    .checkUpInterval(request.checkUpInterval())
                    .labProcAmt(request.labProcAmt())
                    .labProcPercentage(request.labProcPercentage())
                    .build();
            scheduleAssociateFeeRepository.save(newFee);
        }

        return ResponseEntity.ok().build();
    }

    @GetMapping("/schedule/{doctorId}/fees/{associateId}")
    ResponseEntity<?> getScheduleFees(@PathVariable Integer doctorId, @PathVariable Integer associateId) {
        ScheduleAssociateFeeId id = ScheduleAssociateFeeId.builder()
                .doctors(doctorsRepository.findById(doctorId).orElseThrow())
                .associates(associatesRepository.findById(associateId).orElseThrow())
                .build();
        ScheduleAssociateFee fee = scheduleAssociateFeeRepository.findById(id).orElseThrow();
        return ResponseEntity.ok(ScheduleAssociateFeesDTO.from(fee));
    }

    @GetMapping("/")
    public ResponseEntity<?> getDoctors(
            Authentication authentication,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(required = false) Boolean active) {
        CompanyUsers authenticatedUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Companies company = authenticatedUser.getCompany();

        Pageable pageable = PageRequest.of(offset, limit, Sort.by("id").ascending());
        Page<Doctors> doctorsPage;

        if (active != null) {
            doctorsPage = doctorsRepository.findDoctorsByCompanyUser_CompanyAndActive(company, active, pageable);
        } else {
            doctorsPage = doctorsRepository.findDoctorsByCompanyUser_Company(company, pageable);
        }

        return ResponseEntity.ok(doctorsPage.getContent().stream().map(x -> {
            List<Referrals> doctorReferrals = referralsRepository.findReferralsByDoctor(x);
            return DoctorInfoDTO.fromEntity(x, doctorReferrals);
        }).toList());
    }

    @GetMapping("/{doctorId}")
    public ResponseEntity<?> getDoctor(@PathVariable Integer doctorId) {
        Doctors doctor = doctorsRepository.findById(doctorId).orElseThrow();
        List<Referrals> referrals = referralsRepository.findReferralsByDoctor(doctor);
        return ResponseEntity.ok(DoctorWithReferralInfoDTO.from(doctor, referrals));
    }

    @GetMapping("/schedule/{doctorId}")
    public ResponseEntity<?> getDoctorSchedule(@PathVariable Integer doctorId) {
        Doctors doctor = doctorsRepository.findById(doctorId).orElseThrow();
        Schedules schedule = schedulesRepository.findByDoctor(doctor).orElseThrow();
        return ResponseEntity.ok(ScheduleDTO.fromEntity(schedule));
    }
}