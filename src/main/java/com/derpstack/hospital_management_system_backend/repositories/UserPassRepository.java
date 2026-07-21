package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.UserPass;
import com.derpstack.hospital_management_system_backend.enums.UserRight;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserPassRepository extends JpaRepository<UserPass, Integer> {
    Optional<UserPass> findByUsername(String username);
    Boolean existsByUsername(String username);
    Boolean existsByEmail(String email);
}
