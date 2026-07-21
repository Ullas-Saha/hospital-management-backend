package com.derpstack.hospital_management_system_backend.controllers.v1;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@Tag(
        name = "Health Endpoint",
        description = "Simple endpoint used to check if the server can be contacted"
)
public class HealthController {
    @GetMapping("/ping")
    @Operation(description = "Simple endpoint to check if the server is responding to a request")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("pong!");
    }
}
