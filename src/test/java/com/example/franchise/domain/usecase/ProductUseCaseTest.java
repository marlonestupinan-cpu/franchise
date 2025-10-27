package com.example.franchise.domain.usecase;

import com.example.franchise.domain.api.IBranchServicePort;
import com.example.franchise.domain.enums.TechnicalMessage;
import com.example.franchise.domain.exceptions.BusinessException;
import com.example.franchise.domain.model.Branch;
import com.example.franchise.domain.model.Product;
import com.example.franchise.domain.spi.IProductPersistencePort;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductUseCaseTest {

    @Mock
    private IProductPersistencePort productPersistencePort;

    @Mock
    private IBranchServicePort branchServicePort;

    @InjectMocks
    private ProductUseCase productUseCase;

    @Test
    @DisplayName("addProduct should save product when branch exists")
    void addProduct_shouldSaveProduct_whenBranchExists() {
        Branch existingBranch = new Branch();
        existingBranch.setId(1L);

        Product productToSave = new Product();
        productToSave.setBranch(existingBranch);
        productToSave.setName("Product A");

        Product savedProduct = new Product();
        savedProduct.setId(10L);
        savedProduct.setBranch(existingBranch);
        savedProduct.setName("Product A");

        when(branchServicePort.getBranch(1L)).thenReturn(Mono.just(existingBranch));
        when(productPersistencePort.saveProduct(any(Product.class))).thenReturn(Mono.just(savedProduct));

        Mono<Product> result = productUseCase.addProduct(productToSave);

        StepVerifier.create(result)
                .expectNext(savedProduct)
                .verifyComplete();
    }

    @Test
    @DisplayName("addProduct should return error when branch does not exist")
    void addProduct_shouldReturnError_whenBranchDoesNotExist() {
        Branch nonExistentBranch = new Branch();
        nonExistentBranch.setId(99L);
        Product productToSave = new Product();
        productToSave.setBranch(nonExistentBranch);

        when(branchServicePort.getBranch(99L)).thenReturn(Mono.error(new BusinessException(TechnicalMessage.BRANCH_NOT_FOUND)));

        Mono<Product> result = productUseCase.addProduct(productToSave);

        StepVerifier.create(result)
                .expectError(BusinessException.class)
                .verify();

        verify(productPersistencePort, never()).saveProduct(any(Product.class));
    }

    @Test
    @DisplayName("deleteProduct should complete successfully")
    void deleteProduct_shouldComplete() {
        when(productPersistencePort.deleteProduct(1L)).thenReturn(Mono.empty());

        Mono<Void> result = productUseCase.deleteProduct(1L);

        StepVerifier.create(result)
                .verifyComplete();
    }

    @Test
    @DisplayName("updateStock should update and save when product exists")
    void updateStock_shouldUpdateAndSave_whenProductExists() {
        Long productId = 1L;
        Integer newStock = 50;

        Product existingProduct = new Product();
        existingProduct.setId(productId);
        existingProduct.setStock(20);

        Product updatedProduct = new Product();
        updatedProduct.setId(productId);
        updatedProduct.setStock(newStock);

        when(productPersistencePort.getProduct(productId)).thenReturn(Mono.just(existingProduct));
        when(productPersistencePort.saveProduct(any(Product.class))).thenReturn(Mono.just(updatedProduct));

        Mono<Product> result = productUseCase.updateStock(productId, newStock);

        StepVerifier.create(result)
                .expectNextMatches(product -> product.getStock().equals(newStock))
                .verifyComplete();
    }

    @Test
    @DisplayName("getProduct should return product when found")
    void getProduct_shouldReturnProduct_whenFound() {
        Product foundProduct = new Product();
        foundProduct.setId(1L);

        when(productPersistencePort.getProduct(1L)).thenReturn(Mono.just(foundProduct));

        Mono<Product> result = productUseCase.getProduct(1L);

        StepVerifier.create(result)
                .expectNext(foundProduct)
                .verifyComplete();
    }

    @Test
    @DisplayName("getProduct should return error when not found")
    void getProduct_shouldReturnError_whenNotFound() {
        when(productPersistencePort.getProduct(anyLong())).thenReturn(Mono.empty());

        Mono<Product> result = productUseCase.getProduct(99L);

        StepVerifier.create(result)
                .expectError(BusinessException.class)
                .verify();
    }


    @Test
    @DisplayName("updateName should update name and save when product exists")
    void updateName_shouldUpdateAndSave_whenProductExists() {
        Long productId = 1L;
        String newName = "New name";

        Product existingProduct = new Product();
        existingProduct.setId(productId);
        existingProduct.setName("Old Name");

        Product updatedProduct = new Product();
        updatedProduct.setId(productId);
        updatedProduct.setName(newName);

        when(productPersistencePort.getProduct(productId)).thenReturn(Mono.just(existingProduct));
        when(productPersistencePort.saveProduct(any(Product.class))).thenReturn(Mono.just(updatedProduct));

        Mono<Product> result = productUseCase.updateName(productId, newName);

        StepVerifier.create(result)
                .expectNextMatches(product -> product.getName().equals(newName))
                .verifyComplete();
    }

    @Test
    @DisplayName("getBestByFranchise should return enriched products when branches are found")
    void getBestByFranchise_shouldReturnEnrichedProducts_whenBranchesFound() {
        // Arrange
        Long franchiseId = 1L;
        Long branchId1 = 10L;
        Long branchId2 = 11L;

        Branch branch1 = new Branch(branchId1, "Branch A", null);
        Branch branch2 = new Branch(branchId2, "Branch B", null);

        Product product1 = new Product();
        product1.setId(100L);
        Branch tempBranch1 = new Branch();
        tempBranch1.setId(branchId1);
        product1.setBranch(tempBranch1);

        Product product2 = new Product();
        product2.setId(101L);
        Branch tempBranch2 = new Branch();
        tempBranch2.setId(branchId2);
        product2.setBranch(tempBranch2);

        when(productPersistencePort.getBestProductFromFranchise(franchiseId))
                .thenReturn(Flux.just(product1, product2));
        when(branchServicePort.getBranch(branchId1)).thenReturn(Mono.just(branch1));
        when(branchServicePort.getBranch(branchId2)).thenReturn(Mono.just(branch2));

        Flux<Product> result = productUseCase.getBestByFranchise(franchiseId);

        StepVerifier.create(result)
                .expectNextMatches(p -> p.getId().equals(100L) && p.getBranch() != null && "Branch A".equals(p.getBranch().getName()))
                .expectNextMatches(p -> p.getId().equals(101L) && p.getBranch() != null && "Branch B".equals(p.getBranch().getName()))
                .verifyComplete();

        verify(branchServicePort, times(1)).getBranch(branchId1);
        verify(branchServicePort, times(1)).getBranch(branchId2);
    }

    @Test
    @DisplayName("getBestByFranchise should return empty flux when persistence returns empty")
    void getBestByFranchise_shouldReturnEmpty_whenPersistenceReturnsEmpty() {
        // Arrange
        Long franchiseId = 1L;
        when(productPersistencePort.getBestProductFromFranchise(franchiseId)).thenReturn(Flux.empty());

        // Act
        Flux<Product> result = productUseCase.getBestByFranchise(franchiseId);

        // Assert
        StepVerifier.create(result)
                .expectNextCount(0) // Expect no elements
                .verifyComplete();

        // Verify branch service was never called
        verify(branchServicePort, never()).getBranch(anyLong());
    }

    @Test
    @DisplayName("getBestByFranchise should return error if branch service fails")
    void getBestByFranchise_shouldReturnError_whenBranchServiceFails() {
        // Arrange
        Long franchiseId = 1L;
        Long branchId = 10L;

        Product product1 = new Product();
        product1.setId(100L);
        Branch branch1 = new Branch();
        branch1.setId(branchId);
        product1.setBranch(branch1);

        when(productPersistencePort.getBestProductFromFranchise(franchiseId))
                .thenReturn(Flux.just(product1));
        when(branchServicePort.getBranch(branchId)).thenReturn(Mono.error(new BusinessException(TechnicalMessage.BRANCH_NOT_FOUND, branchId.toString())));

        Flux<Product> result = productUseCase.getBestByFranchise(franchiseId);

        StepVerifier.create(result)
                .expectError(BusinessException.class)
                .verify();

        verify(branchServicePort, times(1)).getBranch(branchId);
    }
}