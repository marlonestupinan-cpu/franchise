package com.example.franchise.infrastructure.adapters.mysqladapter;

import com.example.franchise.domain.model.Branch;
import com.example.franchise.infrastructure.adapters.mysqladapter.entity.BranchEntity; // Assuming this is your entity class
import com.example.franchise.infrastructure.adapters.mysqladapter.mappers.IBranchEntityMapper;
import com.example.franchise.infrastructure.adapters.mysqladapter.repository.IBranchRepository;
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
class MySQLBranchAdapterTest {

    @Mock
    private IBranchRepository branchRepository;
    @Mock
    private IBranchEntityMapper entityMapper;

    @InjectMocks
    private MySQLBranchAdapter mySQLBranchAdapter;

    @Test
    @DisplayName("saveBranch should map, save, map back, and return")
    void saveBranch_shouldMapSaveMapAndReturn() {
        Branch domainBranchInput = new Branch();
        domainBranchInput.setName("Test Branch");

        BranchEntity entityToSave = new BranchEntity();
        entityToSave.setName("Test Branch");

        BranchEntity savedEntity = new BranchEntity();
        savedEntity.setId(1L);
        savedEntity.setName("Test Branch");

        Branch domainBranchOutput = new Branch();
        domainBranchOutput.setId(1L);
        domainBranchOutput.setName("Test Branch");

        when(entityMapper.toEntity(any(Branch.class))).thenReturn(entityToSave);
        when(entityMapper.toBranch(any(BranchEntity.class))).thenReturn(domainBranchOutput);
        when(branchRepository.save(any(BranchEntity.class))).thenReturn(Mono.just(savedEntity));

        Mono<Branch> result = mySQLBranchAdapter.saveBranch(domainBranchInput);

        StepVerifier.create(result)
                .expectNext(domainBranchOutput)
                .verifyComplete();

        verify(entityMapper, times(1)).toEntity(domainBranchInput);
        verify(branchRepository, times(1)).save(entityToSave);
        verify(entityMapper, times(1)).toBranch(savedEntity);
    }

    @Test
    @DisplayName("getBranch should find, map, and return when found")
    void getBranch_shouldFindMapAndReturn_whenFound() {
        Long branchId = 1L;

        BranchEntity foundEntity = new BranchEntity();
        foundEntity.setId(branchId);
        foundEntity.setName("Found Branch");

        Branch domainBranchOutput = new Branch();
        domainBranchOutput.setId(branchId);
        domainBranchOutput.setName("Found Branch");

        when(branchRepository.findById(anyLong())).thenReturn(Mono.just(foundEntity));
        when(entityMapper.toBranch(any(BranchEntity.class))).thenReturn(domainBranchOutput);

        Mono<Branch> result = mySQLBranchAdapter.getBranch(branchId);

        StepVerifier.create(result)
                .expectNext(domainBranchOutput)
                .verifyComplete();

        verify(branchRepository, times(1)).findById(branchId);
        verify(entityMapper, times(1)).toBranch(foundEntity);
    }

    @Test
    @DisplayName("getBranch should return empty when repository finds nothing")
    void getBranch_shouldReturnEmpty_whenNotFound() {
        Long branchId = 99L;

        when(branchRepository.findById(anyLong())).thenReturn(Mono.empty());

        Mono<Branch> result = mySQLBranchAdapter.getBranch(branchId);

        StepVerifier.create(result)
                .expectNextCount(0)
                .verifyComplete();

        verify(branchRepository, times(1)).findById(branchId);
        verify(entityMapper, never()).toBranch(any());
    }
}