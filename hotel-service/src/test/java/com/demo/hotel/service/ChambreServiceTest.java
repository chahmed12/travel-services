package com.demo.hotel.service;

import com.demo.hotel.dto.ChambreRequest;
import com.demo.hotel.dto.ChambreResponse;
import com.demo.hotel.entity.Chambre;
import com.demo.hotel.exception.ResourceNotFoundException;
import com.demo.hotel.repository.ChambreRepository;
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
 * Tests unitaires du service Hôtel : repository mocké, sans base de données.
 */
@ExtendWith(MockitoExtension.class)
class ChambreServiceTest {

    @Mock
    private ChambreRepository repository;

    @InjectMocks
    private ChambreService service;

    @Test
    void create_shouldSaveAndReturnResponse() {
        ChambreRequest request = new ChambreRequest("Double", 2, 5);
        when(repository.save(any(Chambre.class))).thenAnswer(invocation -> {
            Chambre toSave = invocation.getArgument(0);
            toSave.setId(1L);
            return toSave;
        });

        ChambreResponse response = service.create(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getType()).isEqualTo("Double");
        assertThat(response.getCapacite()).isEqualTo(2);
        assertThat(response.getNombreDisponible()).isEqualTo(5);
        verify(repository).save(any(Chambre.class));
    }

    @Test
    void findAll_shouldMapAllEntities() {
        when(repository.findAll()).thenReturn(List.of(
                new Chambre(1L, "Simple", 1, 3),
                new Chambre(2L, "Double", 2, 4)
        ));

        List<ChambreResponse> result = service.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(ChambreResponse::getType)
                .containsExactly("Simple", "Double");
    }

    @Test
    void findById_shouldReturnResponse_whenExists() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Chambre(1L, "Double", 2, 5)));

        ChambreResponse response = service.findById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getType()).isEqualTo("Double");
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
        Chambre existing = new Chambre(1L, "Simple", 1, 3);
        ChambreRequest request = new ChambreRequest("Suite", 4, 2);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Chambre.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ChambreResponse response = service.update(1L, request);

        assertThat(response.getType()).isEqualTo("Suite");
        assertThat(response.getCapacite()).isEqualTo(4);
        assertThat(response.getNombreDisponible()).isEqualTo(2);
    }

    @Test
    void update_shouldThrow_whenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        ChambreRequest request = new ChambreRequest("Double", 2, 5);

        assertThatThrownBy(() -> service.update(99L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_shouldRemove_whenExists() {
        Chambre existing = new Chambre(1L, "Double", 2, 5);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        service.delete(1L);

        verify(repository).delete(existing);
    }

    @Test
    void delete_shouldThrow_whenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).delete(any(Chambre.class));
    }
}
