package org.example.cpro2221universityworkshopregistrationsystem.service;

import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateWorkshopRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.UpdateWorkshopRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.WorkshopResponse;
import org.example.cpro2221universityworkshopregistrationsystem.exception.ConflictException;
import org.example.cpro2221universityworkshopregistrationsystem.exception.ResourceNotFoundException;
import org.example.cpro2221universityworkshopregistrationsystem.mapper.WorkshopMapper;
import org.example.cpro2221universityworkshopregistrationsystem.model.Workshop;
import org.example.cpro2221universityworkshopregistrationsystem.repository.WorkshopRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkshopServiceImplTest {

    @Mock
    WorkshopRepository workshopRepository;
    @Mock
    WorkshopMapper workshopMapper;

    @InjectMocks
    WorkshopServiceImpl workshopService;

    @Test
    void getWorkshopById_throwsWhenMissing() {
        when(workshopRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workshopService.getWorkshopById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Workshop not found");
    }

    @Test
    void createWorkshop_setsActiveWhenStatusNull() {
        CreateWorkshopRequest request = new CreateWorkshopRequest();
        Workshop entity = new Workshop();
        entity.setStatus(null);
        Workshop saved = new Workshop();
        saved.setId(1L);
        saved.setStatus(Workshop.WorkshopStatus.ACTIVE);

        when(workshopMapper.createEntity(request)).thenReturn(entity);
        when(workshopRepository.save(entity)).thenReturn(saved);
        when(workshopMapper.toResponse(saved)).thenReturn(new WorkshopResponse());

        workshopService.createWorkshop(request);

        ArgumentCaptor<Workshop> captor = ArgumentCaptor.forClass(Workshop.class);
        verify(workshopRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(Workshop.WorkshopStatus.ACTIVE);
    }

    @Test
    void createWorkshop_doesNotOverrideExplicitStatus() {
        CreateWorkshopRequest request = new CreateWorkshopRequest();
        Workshop entity = new Workshop();
        entity.setStatus(Workshop.WorkshopStatus.CANCELLED);
        when(workshopMapper.createEntity(request)).thenReturn(entity);
        when(workshopRepository.save(entity)).thenReturn(entity);
        when(workshopMapper.toResponse(entity)).thenReturn(new WorkshopResponse());

        workshopService.createWorkshop(request);

        verify(workshopRepository).save(entity);
        assertThat(entity.getStatus()).isEqualTo(Workshop.WorkshopStatus.CANCELLED);
    }

    @Test
    void cancelWorkshop_throwsWhenNotActive() {
        Workshop w = new Workshop();
        w.setId(1L);
        w.setStatus(Workshop.WorkshopStatus.CANCELLED);
        when(workshopRepository.findById(1L)).thenReturn(Optional.of(w));

        assertThatThrownBy(() -> workshopService.cancelWorkshop(1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("not active");
        verify(workshopRepository, never()).save(any());
    }

    @Test
    void cancelWorkshop_setsCancelledWhenActive() {
        Workshop w = new Workshop();
        w.setId(2L);
        w.setStatus(Workshop.WorkshopStatus.ACTIVE);
        Workshop saved = new Workshop();
        saved.setId(2L);
        saved.setStatus(Workshop.WorkshopStatus.CANCELLED);
        when(workshopRepository.findById(2L)).thenReturn(Optional.of(w));
        when(workshopRepository.save(w)).thenReturn(saved);
        when(workshopMapper.toResponse(saved)).thenReturn(new WorkshopResponse());

        workshopService.cancelWorkshop(2L);

        assertThat(w.getStatus()).isEqualTo(Workshop.WorkshopStatus.CANCELLED);
        verify(workshopRepository).save(w);
    }

    @Test
    void cancelWorkshop_throwsWhenMissing() {
        when(workshopRepository.findById(3L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workshopService.cancelWorkshop(3L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteWorkshop_throwsWhenMissing() {
        when(workshopRepository.existsById(4L)).thenReturn(false);

        assertThatThrownBy(() -> workshopService.deleteWorkshop(4L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(workshopRepository, never()).deleteById(any());
    }

    @Test
    void deleteWorkshop_deletesWhenPresent() {
        when(workshopRepository.existsById(5L)).thenReturn(true);

        workshopService.deleteWorkshop(5L);

        verify(workshopRepository).deleteById(5L);
    }

    @Test
    void updateWorkshop_throwsWhenMissing() {
        when(workshopRepository.findById(6L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workshopService.updateWorkshop(6L, new UpdateWorkshopRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
