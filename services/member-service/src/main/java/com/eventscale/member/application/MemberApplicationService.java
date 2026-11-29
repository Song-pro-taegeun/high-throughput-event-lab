package com.eventscale.member.application;

import com.eventscale.common.event.EventTopics;
import com.eventscale.common.event.MemberRegisteredEvent;
import com.eventscale.common.web.ConflictException;
import com.eventscale.common.web.ResourceNotFoundException;
import com.eventscale.member.dto.MemberCreateRequest;
import com.eventscale.member.dto.MemberResponse;
import com.eventscale.member.entity.Member;
import com.eventscale.member.outbox.OutboxService;
import com.eventscale.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberApplicationService {
    private final MemberRepository memberRepository;
    private final OutboxService outboxService;

    @Transactional
    public MemberResponse register(MemberCreateRequest request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new ConflictException("이미 가입된 이메일입니다: " + request.email());
        }

        Member member = memberRepository.save(new Member(request.email(), request.name()));
        outboxService.append(
                EventTopics.MEMBER_REGISTERED,
                member.getId().toString(),
                MemberRegisteredEvent.class.getSimpleName(),
                new MemberRegisteredEvent(member.getId(), member.getEmail(), member.getName())
        );
        return MemberResponse.from(member);
    }

    @Transactional(readOnly = true)
    public MemberResponse get(Long id) {
        return memberRepository.findById(id)
                .map(MemberResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("회원을 찾을 수 없습니다: " + id));
    }
}
