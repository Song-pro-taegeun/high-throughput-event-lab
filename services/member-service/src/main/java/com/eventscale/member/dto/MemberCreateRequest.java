package com.eventscale.member.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MemberCreateRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(max = 100) String name
) {
}
