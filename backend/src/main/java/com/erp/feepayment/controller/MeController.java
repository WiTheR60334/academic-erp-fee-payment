package com.erp.feepayment.controller;

import com.erp.feepayment.dto.UserResponse;
import com.erp.feepayment.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MeController {

    @GetMapping("/api/me")
    public UserResponse me(@AuthenticationPrincipal User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .rollNumber(user.getRollNumber())
                .build();
    }
}
