package com.eventscale.member.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "members")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member {
    /** 회원 테이블의 내부 식별자입니다. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 회원 가입 및 중복 판정에 사용하는 고유 이메일 주소입니다. */
    @Column(nullable = false, unique = true)
    private String email;

    /** 화면 표시와 알림 메시지에 사용하는 회원 이름입니다. */
    @Column(nullable = false, length = 100)
    private String name;

    /** 회원 가입이 완료된 시각입니다. */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Member(String email, String name) {
        this.email = email;
        this.name = name;
        this.createdAt = LocalDateTime.now();
    }

}
