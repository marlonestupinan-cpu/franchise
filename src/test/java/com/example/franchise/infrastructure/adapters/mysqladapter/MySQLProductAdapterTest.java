package com.example.franchise.infrastructure.adapters.mysqladapter;

import com.example.franchise.domain.model.Product;
import com.example.franchise.infrastructure.adapters.mysqladapter.entity.ProductEntity; // Assuming this is your entity class
import com.example.franchise.infrastructure.adapters.mysqladapter.mappers.IProductEntityMapper;
import com.example.franchise.infrastructure.adapters.mysqladapter.repository.IProductRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MySQLProductAdapterTest {

    @Mock
    private IProductRepository productRepository;

    @Mock
    private IProductEntityMapper entityMapper;

    @InjectMocks
    private MySQLProductAdapter mySQLProductAdapter;

    @Test
    @DisplayName("saveProduct should map, save, map back, and return")
    void saveProduct_shouldMapSaveMapAndReturn() {
        Product domainProductInput = new Product();
        domainProductInput.setName("Test Product");

        ProductEntity entityToSave = new ProductEntity();
        entityToSave.setName("Test Product");

        ProductEntity savedEntity = new ProductEntity();
        savedEntity.setId(1L);
        savedEntity.setName("Test Product");

        Product domainProductOutput = new Product();
        domainProductOutput.setId(1L);
        domainProductOutput.setName("Test Product");

        when(entityMapper.toEntity(any(Product.class))).thenReturn(entityToSave);
        when(entityMapper.toProduct(any(ProductEntity.class))).thenReturn(domainProductOutput);
        when(productRepository.save(any(ProductEntity.class))).thenReturn(Mono.just(savedEntity));

        Mono<Product> result = mySQLProductAdapter.saveProduct(domainProductInput);

        StepVerifier.create(result)
                .expectNext(domainProductOutput)
                .verifyComplete();

        verify(entityMapper, times(1)).toEntity(domainProductInput);
        verify(productRepository, times(1)).save(entityToSave);
        verify(entityMapper, times(1)).toProduct(savedEntity);
    }

    @Test
    @DisplayName("deleteProduct should call repository deleteById")
    void deleteProduct_shouldCallRepositoryDelete() {
        Long productId = 1L;
        when(productRepository.deleteById(anyLong())).thenReturn(Mono.empty()); // deleteById returns Mono<Void>

        Mono<Void> result = mySQLProductAdapter.deleteProduct(productId);

        StepVerifier.create(result)
                .verifyComplete();

        verify(productRepository, times(1)).deleteById(productId);
    }

    @Test
    @DisplayName("getProduct should find, map, and return when found")
    void getProduct_shouldFindMapAndReturn_whenFound() {
        Long productId = 1L;

        ProductEntity foundEntity = new ProductEntity();
        foundEntity.setId(productId);
        foundEntity.setName("Found Product");

        Product domainProductOutput = new Product();
        domainProductOutput.setId(productId);
        domainProductOutput.setName("Found Product");

        when(productRepository.findById(anyLong())).thenReturn(Mono.just(foundEntity));
        when(entityMapper.toProduct(any(ProductEntity.class))).thenReturn(domainProductOutput);

        Mono<Product> result = mySQLProductAdapter.getProduct(productId);

        StepVerifier.create(result)
                .expectNext(domainProductOutput)
                .verifyComplete();

        verify(productRepository, times(1)).findById(productId);
        verify(entityMapper, times(1)).toProduct(foundEntity);
    }

    @Test
    @DisplayName("getProduct should return empty when repository finds nothing")
    void getProduct_shouldReturnEmpty_whenNotFound() {
        Long productId = 99L;

        when(productRepository.findById(anyLong())).thenReturn(Mono.empty());

        Mono<Product> result = mySQLProductAdapter.getProduct(productId);

        StepVerifier.create(result)
                .expectNextCount(0)
                .verifyComplete();

        verify(productRepository, times(1)).findById(productId);
        verify(entityMapper, never()).toProduct(any());
    }

    @Test
    @DisplayName("getBestProductFromFranchise should query repository and map results")
    void getBestProductFromFranchise_shouldQueryAndMap() {
        Long franchiseId = 1L;

        ProductEntity entity1 = new ProductEntity();
        entity1.setId(10L);
        ProductEntity entity2 = new ProductEntity();
        entity2.setId(11L);

        Product domainProduct1 = new Product();
        domainProduct1.setId(10L);
        Product domainProduct2 = new Product();
        domainProduct2.setId(11L);

        when(productRepository.getBestProductsFromFranchise(anyLong())).thenReturn(Flux.just(entity1, entity2));
        when(entityMapper.toProduct(entity1)).thenReturn(domainProduct1);
        when(entityMapper.toProduct(entity2)).thenReturn(domainProduct2);

        Flux<Product> result = mySQLProductAdapter.getBestProductFromFranchise(franchiseId);

        StepVerifier.create(result)
                .expectNext(domainProduct1)
                .expectNext(domainProduct2)
                .verifyComplete();

        verify(productRepository, times(1)).getBestProductsFromFranchise(franchiseId);
        verify(entityMapper, times(1)).toProduct(entity1);
        verify(entityMapper, times(1)).toProduct(entity2);
    }
}