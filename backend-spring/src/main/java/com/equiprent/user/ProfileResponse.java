package com.equiprent.user;

import java.time.Instant;

public record ProfileResponse(Long userId,String name,String email,String phone,UserRole role,
                              AccountStatus accountStatus,boolean emailVerified,boolean phoneVerified,
                              String profileImageUrl,String bio,String city,String locality,Instant joinedAt) {}
