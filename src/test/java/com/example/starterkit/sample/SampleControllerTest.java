package com.example.starterkit.sample;

import com.example.starterkit.sample.dto.SampleResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

/**
 * 웹 계층만 올려 응답 포맷(ApiResponse 래퍼)과 검증 실패 처리를 확인한다.
 */
@WebMvcTest(SampleController.class)
class SampleControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private SampleService sampleService;

    @Test
    @DisplayName("목록 응답은 success/data 래퍼로 감싸진다")
    void findAll() {
        given(sampleService.findAll()).willReturn(List.of(
                new SampleResponse(1L, "커피", new BigDecimal("4500.00"), LocalDateTime.now())));

        assertThat(mvc.get().uri("/api/samples"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.success").isEqualTo(true);
    }

    @Test
    @DisplayName("검증에 실패하면 400과 함께 어느 필드가 틀렸는지 내려준다")
    void createWithInvalidBody() {
        assertThat(mvc.post().uri("/api/samples")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "", "amount": -100}
                        """))
                .hasStatus(400)
                .bodyJson()
                .extractingPath("$.error.code").isEqualTo("VALIDATION_FAILED");
    }
}
