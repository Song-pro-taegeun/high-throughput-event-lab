package com.eventscale.member.controller;

import com.eventscale.member.application.MemberApplicationService;
import com.eventscale.member.dto.MemberCreateRequest;
import com.eventscale.member.dto.MemberResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
public class MemberController {
    private final MemberApplicationService memberApplicationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "회원 가입")
    MemberResponse register(@Valid @RequestBody MemberCreateRequest request) {
        return memberApplicationService.register(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "회원 단건 조회")
    MemberResponse get(@PathVariable Long id) {
        return memberApplicationService.get(id);
    }
}
