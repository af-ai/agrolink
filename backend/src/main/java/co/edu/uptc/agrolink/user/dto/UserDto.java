package com.agrolink.user.dto;

import java.util.Set;

public record UserDto(
        Long id,
        String fullName,
        String email,
        String phone,
        String businessName,
        boolean active,
        Set<String> roles
) {}
