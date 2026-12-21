package com.equiprent.user;

import java.time.Instant;

public record PublicProfileResponse(Long userId,String name,String profileImageUrl,String bio,
                                    String city,String locality,boolean emailVerified,
                                    boolean phoneVerified,Instant joinedAt) {}
