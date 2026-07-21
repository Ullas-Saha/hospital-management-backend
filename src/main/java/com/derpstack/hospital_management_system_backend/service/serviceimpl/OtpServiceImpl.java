package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.service.OptService;

import java.security.SecureRandom;

public class OtpServiceImpl implements OptService {
    public Integer generateOTP(int length) {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10)); // Generates a random digit (0-9)
        }
        return Integer.parseInt(sb.toString());
    }
}
