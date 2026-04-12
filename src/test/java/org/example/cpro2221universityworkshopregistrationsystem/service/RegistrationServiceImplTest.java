package org.example.cpro2221universityworkshopregistrationsystem.service;

import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateRegistrationRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.RegistrationResponse;
import org.example.cpro2221universityworkshopregistrationsystem.exception.ConflictException;
import org.example.cpro2221universityworkshopregistrationsystem.exception.ResourceNotFoundException;
import org.example.cpro2221universityworkshopregistrationsystem.mapper.RegistrationMapper;
import org.example.cpro2221universityworkshopregistrationsystem.model.Registration;
import org.example.cpro2221universityworkshopregistrationsystem.model.User;
import org.example.cpro2221universityworkshopregistrationsystem.model.Workshop;
import org.example.cpro2221universityworkshopregistrationsystem.repository.RegistrationRepository;
import org.example.cpro2221universityworkshopregistrationsystem.repository.UserRepository;
import org.example.cpro2221universityworkshopregistrationsystem.repository.WorkshopRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceImplTest {

    @Mock
    RegistrationRepository registrationRepository;
    @Mock
    RegistrationMapper registrationMapper;
    @Mock
    UserRepository userRepository;
    @Mock
    WorkshopRepository workshopRepository;

    @InjectMocks
    RegistrationServiceImpl registrationService;

    @Test
    void registerUserToWorkshop_throwsWhenSoldOut() {
        Long userId = 1L;
        Long workshopId = 10L;
        User user = user(userId);
        Workshop workshop = workshop(workshopId, LocalDateTime.now().plusDays(1), 0, Workshop.WorkshopStatus.ACTIVE);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(workshopRepository.findById(workshopId)).thenReturn(Optional.of(workshop));

        assertThatThrownBy(() -> registrationService.registerUserToWorkshop(workshopId, userId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("No seats remaining");
    }

    @Test
    void registerUserToWorkshop_throwsWhenWorkshopInPast() {
        Long userId = 1L;
        Long workshopId = 10L;
        User user = user(userId);
        Workshop workshop = workshop(workshopId, LocalDateTime.now().minusHours(1), 5, Workshop.WorkshopStatus.ACTIVE);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(workshopRepository.findById(workshopId)).thenReturn(Optional.of(workshop));

        assertThatThrownBy(() -> registrationService.registerUserToWorkshop(workshopId, userId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already started");
    }

    @Test
    void registerUserToWorkshop_throwsWhenAlreadyActive() {
        Long userId = 1L;
        Long workshopId = 10L;
        User user = user(userId);
        Workshop workshop = workshop(workshopId, LocalDateTime.now().plusDays(1), 5, Workshop.WorkshopStatus.ACTIVE);
        Registration existing = new Registration();
        existing.setStatus(Registration.RegistrationStatus.ACTIVE);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(workshopRepository.findById(workshopId)).thenReturn(Optional.of(workshop));
        when(registrationRepository.findByUser_IdAndWorkshop_Id(userId, workshopId)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> registrationService.registerUserToWorkshop(workshopId, userId))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already registered");
    }

    @Test
    void registerUserToWorkshop_reactivatesCancelledRow() {
        Long userId = 1L;
        Long workshopId = 10L;
        User user = user(userId);
        Workshop workshop = workshop(workshopId, LocalDateTime.now().plusDays(1), 3, Workshop.WorkshopStatus.ACTIVE);

        Registration cancelled = new Registration();
        cancelled.setId(99L);
        cancelled.setUser(user);
        cancelled.setWorkshop(workshop);
        cancelled.setStatus(Registration.RegistrationStatus.CANCELLED);
        cancelled.setCancelled_at(LocalDateTime.now().minusDays(1));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(workshopRepository.findById(workshopId)).thenReturn(Optional.of(workshop));
        when(registrationRepository.findByUser_IdAndWorkshop_Id(userId, workshopId)).thenReturn(Optional.of(cancelled));
        when(registrationRepository.save(any(Registration.class))).thenAnswer(inv -> inv.getArgument(0));
        when(registrationMapper.toResponse(any(Registration.class))).thenReturn(new RegistrationResponse());

        registrationService.registerUserToWorkshop(workshopId, userId);

        ArgumentCaptor<Registration> captor = ArgumentCaptor.forClass(Registration.class);
        verify(registrationRepository).save(captor.capture());
        Registration saved = captor.getValue();
        assertThat(saved.getStatus()).isEqualTo(Registration.RegistrationStatus.ACTIVE);
        assertThat(saved.getCancelled_at()).isNull();
        assertThat(workshop.getSeats_remaining()).isEqualTo(2);
    }

    @Test
    void registerUserToWorkshop_createsNewWhenNoRow() {
        Long userId = 1L;
        Long workshopId = 10L;
        User user = user(userId);
        Workshop workshop = workshop(workshopId, LocalDateTime.now().plusDays(1), 4, Workshop.WorkshopStatus.ACTIVE);

        Registration fresh = new Registration();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(workshopRepository.findById(workshopId)).thenReturn(Optional.of(workshop));
        when(registrationRepository.findByUser_IdAndWorkshop_Id(userId, workshopId)).thenReturn(Optional.empty());
        when(registrationMapper.createEntity(any(CreateRegistrationRequest.class))).thenReturn(fresh);
        when(registrationRepository.save(any(Registration.class))).thenAnswer(inv -> inv.getArgument(0));
        when(registrationMapper.toResponse(any(Registration.class))).thenReturn(new RegistrationResponse());

        registrationService.registerUserToWorkshop(workshopId, userId);

        verify(registrationRepository).save(fresh);
        assertThat(fresh.getUser()).isEqualTo(user);
        assertThat(fresh.getWorkshop()).isEqualTo(workshop);
        assertThat(workshop.getSeats_remaining()).isEqualTo(3);
    }

    @Test
    void cancelRegistration_throwsWhenNotOwner() {
        User owner = user(2L);
        Registration reg = registration(1L, owner, workshop(10L, LocalDateTime.now().plusDays(1), 5, Workshop.WorkshopStatus.ACTIVE));
        when(registrationRepository.findById(1L)).thenReturn(Optional.of(reg));

        assertThatThrownBy(() -> registrationService.cancelRegistration(1L, 99L, false))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void cancelRegistration_throwsWhenWorkshopStarted() {
        User owner = user(2L);
        Workshop w = workshop(10L, LocalDateTime.now().minusMinutes(1), 5, Workshop.WorkshopStatus.ACTIVE);
        Registration reg = registration(1L, owner, w);
        when(registrationRepository.findById(1L)).thenReturn(Optional.of(reg));

        assertThatThrownBy(() -> registrationService.cancelRegistration(1L, 2L, false))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already started");
    }

    @Test
    void findActiveRegistrationId_returnsEmptyWhenNone() {
        when(registrationRepository.findByUser_IdAndWorkshop_Id(1L, 2L)).thenReturn(Optional.empty());
        assertThat(registrationService.findActiveRegistrationId(1L, 2L)).isEmpty();
    }

    @Test
    void findActiveRegistrationId_ignoresCancelled() {
        Registration r = new Registration();
        r.setStatus(Registration.RegistrationStatus.CANCELLED);
        when(registrationRepository.findByUser_IdAndWorkshop_Id(1L, 2L)).thenReturn(Optional.of(r));
        assertThat(registrationService.findActiveRegistrationId(1L, 2L)).isEmpty();
    }

    @Test
    void getMyRegistrations_throwsWhenUserMissing() {
        when(userRepository.existsById(5L)).thenReturn(false);
        assertThatThrownBy(() -> registrationService.getMyRegistrations(5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private static User user(Long id) {
        User u = new User();
        u.setId(id);
        u.setEmail("u" + id + "@test.local");
        return u;
    }

    private static Workshop workshop(Long id, LocalDateTime start, int seatsRemaining, Workshop.WorkshopStatus status) {
        Workshop w = new Workshop();
        w.setId(id);
        w.setTitle("Test workshop");
        w.setStart_datetime(start);
        w.setSeats_remaining(seatsRemaining);
        w.setStatus(status);
        return w;
    }

    private static Registration registration(Long id, User user, Workshop workshop) {
        Registration r = new Registration();
        r.setId(id);
        r.setUser(user);
        r.setWorkshop(workshop);
        r.setStatus(Registration.RegistrationStatus.ACTIVE);
        return r;
    }
}
