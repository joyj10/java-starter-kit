package com.example.starterkit.sample.dto;

import com.example.starterkit.sample.Sample;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SampleResponse(Long id, String name, BigDecimal amount, LocalDateTime createdAt) {

    public static SampleResponse from(Sample sample) {
        return new SampleResponse(sample.getId(), sample.getName(), sample.getAmount(), sample.getCreatedAt());
    }
}
