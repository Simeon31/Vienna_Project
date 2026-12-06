package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.web;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in.GetOptimizationWavesUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.OptimizationWave;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.WaveStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GetOptimizationWavesUseCaseAdapterTest {

    private GetOptimizationWavesUseCase useCase;
    private GetOptimizationWavesUseCaseAdapter controller;

    @BeforeEach
    void setUp() {
        useCase = mock(GetOptimizationWavesUseCase.class);
        controller = new GetOptimizationWavesUseCaseAdapter(useCase);
    }

    private OptimizationWave createWave() {
        return new OptimizationWave(
                1L,
                WaveStatus.CREATED,
                LocalDateTime.now(),
                List.of(101L, 102L)
        );
    }

    @Test
    void returnsAllWaves() {
        when(useCase.getAllWaves())
                .thenReturn(List.of(createWave()));

        var response = controller.getAllWaves();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(1L, response.getBody().get(0).id());
        assertEquals(
                List.of(101L, 102L),
                response.getBody().get(0).orderIds()
        );
    }

    @Test
    void returnsEmptyListWhenNoWavesExist() {
        when(useCase.getAllWaves()).thenReturn(List.of());

        var response = controller.getAllWaves();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void returnsWaveById() {
        when(useCase.getWaveById(1L))
                .thenReturn(Optional.of(createWave()));

        var response = controller.getWaveById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().id());
        assertEquals(WaveStatus.CREATED, response.getBody().status());
    }

    @Test
    void returnsNotFoundWhenWaveDoesNotExist() {
        when(useCase.getWaveById(999L))
                .thenReturn(Optional.empty());

        var response = controller.getWaveById(999L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }
}