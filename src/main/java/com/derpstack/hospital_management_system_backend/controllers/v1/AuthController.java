package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.UserInfoResponseDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.models.requestmodels.LoginRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ErrorResponse;
import com.derpstack.hospital_management_system_backend.models.responsemodels.LoginSuccessResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(
        name = "Authorization Endpoints",
        description = "Authorization related endpoints used my accounts to login"
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthController {
    JwtService jwtService;
    PasswordEncoder passwordEncoder;
    UserPassRepository userPassRepository;
    private final CompanyUserRepository companyUserRepository;

    @PostMapping("/login")
    @Operation(description = "Login in any user")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {
        Optional<UserPass> userOpt = userPassRepository.findByUsername(loginRequest.getUsername());

        if (userOpt.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        UserPass userPass = userOpt.get();

        Optional<CompanyUsers> companyUsers = companyUserRepository.findByUserPass(userPass);

        if (companyUsers.isPresent()) {
            if (!companyUsers.get().getActive()) {
                return ResponseEntity.badRequest().body(ErrorResponse.builder().error("ERR_USER_INACTIVE").description("User is inactive").build());
            }
        }

        if (passwordDoesntMatch(loginRequest.getPassword(), userPass.getPassword())) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

//        ResponseCookie cookie = ResponseCookie.from("authToken", jwtService.generateSessionToken(userPass))
//                .httpOnly(true)       // Prevents JavaScript access for added security
//                .secure(true)         // Ensures the cookie is only sent over HTTPS
//                .path("/")            // Sets the path to the root
//                .maxAge(60 * 60 * 24) // Sets the cookie to expire in one day
//                .sameSite("None")
//                .build();
//
//        response.addHeader("Set-Cookie", cookie.toString());

        return ResponseEntity.status(HttpStatus.OK).body(LoginSuccessResponse.builder().session(jwtService.generateSessionToken(userPass)).build());
    }

    @GetMapping("/me")
    public ResponseEntity<?> getUser(Authentication authentication) {
        Optional<UserPass> userOpt = userPassRepository.findByUsername(authentication.getName());

        if (userOpt.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        Optional<CompanyUsers> user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName());

        return user.map(companyUsers -> new ResponseEntity<>(UserInfoResponseDTO.fromUser(companyUsers), HttpStatus.OK)).orElseGet(() -> ResponseEntity.ok(UserInfoResponseDTO.fromUser(userOpt.get())));
    }

    boolean passwordDoesntMatch(String rawPassword, String encodedPassword) {
        return !passwordEncoder.matches(rawPassword, encodedPassword);
    }
}
