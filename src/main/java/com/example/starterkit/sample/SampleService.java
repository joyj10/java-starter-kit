package com.example.starterkit.sample;

import com.example.starterkit.common.BusinessException;
import com.example.starterkit.sample.dto.SampleRequest;
import com.example.starterkit.sample.dto.SampleResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SampleService {

    private final SampleRepository sampleRepository;

    public SampleService(SampleRepository sampleRepository) {
        this.sampleRepository = sampleRepository;
    }

    public List<SampleResponse> findAll() {
        return sampleRepository.findAllByOrderByIdDesc().stream()
                .map(SampleResponse::from)
                .toList();
    }

    public SampleResponse findById(Long id) {
        return SampleResponse.from(getOrThrow(id));
    }

    @Transactional
    public SampleResponse create(SampleRequest request) {
        Sample sample = sampleRepository.save(new Sample(request.name(), request.amount()));
        return SampleResponse.from(sample);
    }

    @Transactional
    public SampleResponse update(Long id, SampleRequest request) {
        Sample sample = getOrThrow(id);
        sample.update(request.name(), request.amount());
        return SampleResponse.from(sample);
    }

    @Transactional
    public void delete(Long id) {
        sampleRepository.delete(getOrThrow(id));
    }

    private Sample getOrThrow(Long id) {
        return sampleRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("샘플", id));
    }
}
