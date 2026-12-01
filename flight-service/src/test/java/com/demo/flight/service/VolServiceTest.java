package com.demo.flight.service;

import com.demo.flight.dto.VolRequest;
import com.demo.flight.dto.VolResponse;
import com.demo.flight.entity.Vol;
import com.demo.flight.exception.DuplicateResourceException;
import com.demo.flight.exception.ResourceNotFoundException;
import com.demo.flight.repository.VolRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires du service Vols : repository mocké, sans base de données.
 */
@ExtendWith(MockitoExtension.class)
class VolServiceTest {

    @Mock
    private VolRepository repository;

    @InjectMocks
    private VolService service;

    @Test
    void create_shouldSaveAndReturnResponse() {
        VolRequest request = new VolRequest("AF-1234", 150);
        when(repository.existsByNumero("AF-1234")).thenReturn(false);
        when(repository.save(any(Vol.class))).thenAnswer(invocation -> {
            Vol toSave = invocation.getArgument(0);
            toSave.setId(1L);
            return toSave;
        });

        VolResponse response = service.create(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getNumero()).isEqualTo("AF-1234");
        assertThat(response.getNombreSiegesDisponibles()).isEqualTo(150);
        verify(repository).save(any(Vol.class));
    }

    @Test
    void create_shouldThrow_whenNumeroAlreadyExists() {
        when(repository.existsByNumero("AF-1234")).thenReturn(true);
        VolRequest request = new VolRequest("AF-1234", 150);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("AF-1234");
        verify(repository, never()).save(any(Vol.class));
    }

    @Test
    void findAll_shouldMapAllEntities() {
        when(repository.findAll()).thenReturn(List.of(
                new Vol(1L, "AF-1234", 150),
                new Vol(2L, "AF-5678", 200)
        ));

        List<VolResponse> result = service.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(VolResponse::getNumero)
                .containsExactly("AF-1234", "AF-5678");
    }

    @Test
    void findById_shouldReturnResponse_whenExists() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Vol(1L, "AF-1234", 150)));

        VolResponse response = service.findById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getNumero()).isEqualTo("AF-1234");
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
        Vol existing = new Vol(1L, "AF-1234", 150);
        VolRequest request = new VolRequest("AF-9999", 80);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByNumeroAndIdNot("AF-9999", 1L)).thenReturn(false);
        when(repository.save(any(Vol.class))).thenAnswer(invocation -> invocation.getArgument(0));

        VolResponse response = service.update(1L, request);

        assertThat(response.getNumero()).isEqualTo("AF-9999");
        assertThat(response.getNombreSiegesDisponibles()).isEqualTo(80);
    }

    @Test
    void update_shouldThrow_whenNumeroTakenByAnother() {
        Vol existing = new Vol(1L, "AF-1234", 150);
        VolRequest request = new VolRequest("AF-0000", 10);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByNumeroAndIdNot("AF-0000", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(1L, request))
                .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any(Vol.class));
    }

    @Test
    void update_shouldThrow_whenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        VolRequest request = new VolRequest("AF-1234", 150);

        assertThatThrownBy(() -> service.update(99L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_shouldRemove_whenExists() {
        Vol existing = new Vol(1L, "AF-1234", 150);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        service.delete(1L);

        verify(repository).delete(existing);
    }

    @Test
    void delete_shouldThrow_whenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).delete(any(Vol.class));
    }
}
