package com.derpstack.hospital_management_system_backend.models.requestmodels;

import com.derpstack.hospital_management_system_backend.enums.UserRight;

public class UserUpdateRequest {
    String username;
    String email;
    String password;
    UserRight role;
}
