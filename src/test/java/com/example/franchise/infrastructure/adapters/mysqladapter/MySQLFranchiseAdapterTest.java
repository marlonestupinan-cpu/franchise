package com.example.franchise.infrastructure.adapters.mysqladapter;

import com.example.franchise.domain.model.Franchise;
import com.example.franchise.infrastructure.adapters.mysqladapter.entity.FranchiseEntity; // Assuming this is your entity class
import com.example.franchise.infrastructure.adapters.mysqladapter.mappers.IFranchiseEntityMapper;
import com.example.franchise.infrastructure.adapters.mysqladapter.repository.IFranchiseRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MySQLFranchiseAdapterTest {

    @Mock
    private IFranchiseRepository franchiseRepository;

    @Mock
    private IFranchiseEntityMapper entityMapper;

    @InjectMocks
    private MySQLFranchiseAdapter mySQLFranchiseAdapter;

    @Test
    @DisplayName("saveFranchise should map to entity, save via repository, map back to domain, and return")
    void saveFranchise_shouldMapSaveMapAndReturn() {
        // Arrange
        Franchise domainFranchiseInput = new Franchise();
        domainFranchiseInput.setName("Test Franchise");

        FranchiseEntity entityToSave = new FranchiseEntity();
        entityToSave.setName("Test Franchise");

        FranchiseEntity savedEntity = new FranchiseEntity();
        savedEntity.setId(1L);
        savedEntity.setName("Test Franchise");

        Franchise domainFranchiseOutput = new Franchise();
        domainFranchiseOutput.setId(1L);
        domainFranchiseOutput.setName("Test Franchise");

        when(entityMapper.toEntity(any(Franchise.class))).thenReturn(entityToSave);
        when(entityMapper.toFranchise(any(FranchiseEntity.class))).thenReturn(domainFranchiseOutput);
        when(franchiseRepository.save(any(FranchiseEntity.class))).thenReturn(Mono.just(savedEntity));

        Mono<Franchise> result = mySQLFranchiseAdapter.saveFranchise(domainFranchiseInput);

        StepVerifier.create(result)
                .expectNext(domainFranchiseOutput)
                .verifyComplete();

        verify(entityMapper, times(1)).toEntity(domainFranchiseInput);
        verify(franchiseRepository, times(1)).save(entityToSave);
        verify(entityMapper, times(1)).toFranchise(savedEntity);
    }

    @Test
    @DisplayName("getFranchise should find by id via repository, map to domain, and return")
    void getFranchise_shouldFindMapAndReturn_whenFound() {
        // Arrange
        Long franchiseId = 1L;

        FranchiseEntity foundEntity = new FranchiseEntity();
        foundEntity.setId(franchiseId);
        foundEntity.setName("Found Franchise");

        Franchise domainFranchiseOutput = new Franchise();
        domainFranchiseOutput.setId(franchiseId);
        domainFranchiseOutput.setName("Found Franchise");

        when(franchiseRepository.findById(anyLong())).thenReturn(Mono.just(foundEntity));
        when(entityMapper.toFranchise(any(FranchiseEntity.class))).thenReturn(domainFranchiseOutput);

        Mono<Franchise> result = mySQLFranchiseAdapter.getFranchise(franchiseId);

        StepVerifier.create(result)
                .expectNext(domainFranchiseOutput)
                .verifyComplete();

        verify(franchiseRepository, times(1)).findById(franchiseId);
        verify(entityMapper, times(1)).toFranchise(foundEntity);
    }

    @Test
    @DisplayName("getFranchise should return empty mono when repository finds nothing")
    void getFranchise_shouldReturnEmpty_whenNotFound() {
        Long franchiseId = 99L;

        when(franchiseRepository.findById(anyLong())).thenReturn(Mono.empty());

        Mono<Franchise> result = mySQLFranchiseAdapter.getFranchise(franchiseId);

        StepVerifier.create(result)
                .expectNextCount(0) // Expect no result
                .verifyComplete();

        verify(franchiseRepository, times(1)).findById(franchiseId);
        verify(entityMapper, never()).toFranchise(any());
    }
}