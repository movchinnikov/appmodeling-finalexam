package com.hospital.iam.service;

import com.hospital.iam.domain.User;
import com.hospital.iam.dto.UserResponse;
import lombok.experimental.UtilityClass;

@UtilityClass
public class UserMapper {

    public UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .roleId(user.getRole().getId())
                .roleTitle(user.getRole().getTitle())
                .dateOfBirth(user.getDateOfBirth())
                .address(user.getAddress())
                .build();
    }
}
