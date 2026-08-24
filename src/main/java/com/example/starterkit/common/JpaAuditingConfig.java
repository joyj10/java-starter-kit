package com.example.starterkit.common;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * 메인 클래스에 @EnableJpaAuditing을 직접 붙이면 @WebMvcTest 같은 슬라이스 테스트에서도
 * 감사(auditing) 설정이 딸려 올라온다. 별도 설정 클래스로 분리해 둔다.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
