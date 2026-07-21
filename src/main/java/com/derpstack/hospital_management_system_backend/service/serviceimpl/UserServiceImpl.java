package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.entities.UserPass;
import com.derpstack.hospital_management_system_backend.repositories.UserPassRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class UserServiceImpl implements UserDetailsService {
    UserPassRepository userPassRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
            Optional<UserPass> admin = userPassRepository.findByUsername(username);
            if (admin.isEmpty()) {
                throw new UsernameNotFoundException(username);
            }
            return admin.get();
    }
}
