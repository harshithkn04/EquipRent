package com.equiprent.auth.dto;

import com.equiprent.user.AccountStatus;
import com.equiprent.user.UserRole;

public record RegisterResponse(

        Long userId,

        String name,

        String email,

        UserRole role,

        AccountStatus accountStatus,

        boolean emailVerified,

        boolean phoneVerified

) {}