package com.demo.payment.service;

import com.demo.payment.dto.CompteRequest;
import com.demo.payment.dto.CompteResponse;
import com.demo.payment.entity.Compte;
import com.demo.payment.exception.DuplicateResourceException;
import com.demo.payment.exception.ResourceNotFoundException;
import com.demo.payment.repository.CompteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires du service : le repository est mocké (aucune base de données).
 */
@ExtendWith(MockitoExtension.class)
class CompteServiceTest {

    @Mock
    private CompteRepository repository;

    @InjectMocks
    private CompteService service;

    @Test
    void create_shouldSaveAndReturnResponse() {
        CompteRequest request = new CompteRequest("ACC-001", new BigDecimal("100.00"));
        when(repository.existsByNumero("ACC-001")).thenReturn(false);
        when(repository.save(any(Compte.class))).thenAnswer(invocation -> {
            Compte toSave = invocation.getArgument(0);
            toSave.setId(1L);
            return toSave;
        });

        CompteResponse response = service.create(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getNumero()).isEqualTo("ACC-001");
        assertThat(response.getSolde()).isEqualByComparingTo("100.00");
        verify(repository).save(any(Compte.class));
    }

    @Test
    void create_shouldThrow_whenNumeroAlreadyExists() {
        when(repository.existsByNumero("ACC-001")).thenReturn(true);
        CompteRequest request = new CompteRequest("ACC-001", new BigDecimal("100.00"));

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("ACC-001");
        verify(repository, never()).save(any(Compte.class));
    }

    @Test
    void findAll_shouldMapAllEntities() {
        when(repository.findAll()).thenReturn(List.of(
                new Compte(1L, "ACC-001", new BigDecimal("10.00")),
                new Compte(2L, "ACC-002", new BigDecimal("20.00"))
        ));

        List<CompteResponse> result = service.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(CompteResponse::getNumero)
                .containsExactly("ACC-001", "ACC-002");
    }

    @Test
    void findById_shouldReturnResponse_whenExists() {
        when(repository.findById(1L)).thenReturn(Optional.of(
                new Compte(1L, "ACC-001", new BigDecimal("10.00"))));

        CompteResponse response = service.findById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getNumero()).isEqualTo("ACC-001");
    }

    @Test
    void findById_shouldThrow_whenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void update_shouldModifyAndReturn_whenValid() {
        Compte existing = new Compte(1L, "ACC-001", new BigDecimal("10.00"));
        CompteRequest request = new CompteRequest("ACC-002", new BigDecimal("250.00"));
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByNumeroAndIdNot("ACC-002", 1L)).thenReturn(false);
        when(repository.save(any(Compte.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CompteResponse response = service.update(1L, request);

        assertThat(response.getNumero()).isEqualTo("ACC-002");
        assertThat(response.getSolde()).isEqualByComparingTo("250.00");
    }

    @Test
    void update_shouldThrow_whenNumeroTakenByAnother() {
        Compte existing = new Compte(1L, "ACC-001", new BigDecimal("10.00"));
        CompteRequest request = new CompteRequest("ACC-999", new BigDecimal("5.00"));
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByNumeroAndIdNot("ACC-999", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(1L, request))
                .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any(Compte.class));
    }

    @Test
    void update_shouldThrow_whenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        CompteRequest request = new CompteRequest("ACC-001", new BigDecimal("10.00"));

        assertThatThrownBy(() -> service.update(99L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_shouldRemove_whenExists() {
        Compte existing = new Compte(1L, "ACC-001", new BigDecimal("10.00"));
        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        service.delete(1L);

        verify(repository).delete(existing);
    }

    @Test
    void delete_shouldThrow_whenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).delete(any(Compte.class));
    }
}
