package com.example.starterkit.sample;

import com.example.starterkit.common.ApiResponse;
import com.example.starterkit.sample.dto.SampleRequest;
import com.example.starterkit.sample.dto.SampleResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 컨트롤러는 얇게 유지한다 — 요청 검증(@Valid)과 위임만.
 * 예외 처리는 GlobalExceptionHandler가 담당하므로 try-catch를 두지 않는다.
 */
@RestController
@RequestMapping("/api/samples")
public class SampleController {

    private final SampleService sampleService;

    public SampleController(SampleService sampleService) {
        this.sampleService = sampleService;
    }

    @GetMapping
    public ApiResponse<List<SampleResponse>> findAll() {
        return ApiResponse.ok(sampleService.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<SampleResponse> findById(@PathVariable Long id) {
        return ApiResponse.ok(sampleService.findById(id));
    }

    @PostMapping
    public ApiResponse<SampleResponse> create(@Valid @RequestBody SampleRequest request) {
        return ApiResponse.ok(sampleService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<SampleResponse> update(@PathVariable Long id, @Valid @RequestBody SampleRequest request) {
        return ApiResponse.ok(sampleService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        sampleService.delete(id);
        return ApiResponse.ok();
    }
}
