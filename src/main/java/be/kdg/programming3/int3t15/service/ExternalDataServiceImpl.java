package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.ExternalData;
import be.kdg.programming3.int3t15.repository.ExternalDataRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ExternalDataServiceImpl implements ExternalDataService {

    private final ExternalDataRepository externalDataRepository;

    public ExternalDataServiceImpl(ExternalDataRepository externalDataRepository) {
        this.externalDataRepository = externalDataRepository;
    }

    @Override
    public Optional<ExternalData> findLatestByLocationId(Long locationId) {
        return externalDataRepository.findLatestByLocationId(locationId);
    }

    @Override
    public Optional<ExternalData> findLatest() {
        return externalDataRepository.findLatest();
    }
}

