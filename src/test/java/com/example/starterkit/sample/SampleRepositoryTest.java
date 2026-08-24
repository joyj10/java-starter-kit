package com.example.starterkit.sample;

import com.example.starterkit.TestcontainersConfiguration;
import com.example.starterkit.common.JpaAuditingConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 실제 PostgreSQL(Testcontainers)에 붙어 매핑과 마이그레이션이 맞는지 검증한다.
 * @DataJpaTest는 @Configuration을 자동으로 올리지 않으므로 감사 설정을 명시적으로 import 한다.
 */
@DataJpaTest
@Import({TestcontainersConfiguration.class, JpaAuditingConfig.class})
class SampleRepositoryTest {

    @Autowired
    private SampleRepository sampleRepository;

    @Test
    @DisplayName("저장하면 id와 감사 필드가 채워진다")
    void save() {
        Sample saved = sampleRepository.save(new Sample("커피", new BigDecimal("4500.00")));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getAmount()).isEqualByComparingTo("4500.00");
    }

    @Test
    @DisplayName("id 역순으로 조회한다")
    void findAllByOrderByIdDesc() {
        sampleRepository.save(new Sample("첫번째", BigDecimal.ONE));
        sampleRepository.save(new Sample("두번째", BigDecimal.TEN));

        assertThat(sampleRepository.findAllByOrderByIdDesc())
                .extracting(Sample::getName)
                .containsExactly("두번째", "첫번째");
    }
}
