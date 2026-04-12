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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RegistrationServiceImpl implements RegistrationService {
    private final RegistrationRepository registrationRepository;
    private final RegistrationMapper registrationMapper;
    private final UserRepository userRepository;
    private final WorkshopRepository workshopRepository;

    public RegistrationServiceImpl(RegistrationMapper registrationMapper, RegistrationRepository registrationRepository, UserRepository userRepository, WorkshopRepository workshopRepository) {
        this.registrationMapper = registrationMapper;
        this.registrationRepository = registrationRepository;
        this.userRepository = userRepository;
        this.workshopRepository = workshopRepository;
    }

//    @Override
//    public List<RegistrationResponse> getAllRegistrations() {
//        return registrationRepository.findAll().stream().map(registrationMapper::toResponse).collect(Collectors.toList());
//    }

    @Override
    public List<RegistrationResponse> getRegistrationsByWorkshop(Long workshopId) {
        if (!workshopRepository.existsById(workshopId)) {
            throw new ResourceNotFoundException("Workshop not found with id " + workshopId);
        }
        return registrationRepository.findByWorkshop_Id(workshopId).stream().map(registrationMapper::toResponse).collect(Collectors.toList());
    }

//    @Override
//    public RegistrationResponse getRegistrationById(Long id) {
//        return registrationRepository.findById(id)
//                .map(registrationMapper::toResponse)
//                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id " + id));
//    }

    @Override
    public Optional<Long> findActiveRegistrationId(Long userId, Long workshopId) {
        return registrationRepository.findByUser_IdAndWorkshop_Id(userId, workshopId)
                .filter(reg -> reg.getStatus() == Registration.RegistrationStatus.ACTIVE)
                .map(Registration::getId);
    }

    @Override
    @Transactional
    public RegistrationResponse registerUserToWorkshop(Long workshopId, Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));
        Workshop workshop = workshopRepository.findById(workshopId).orElseThrow(() -> new ResourceNotFoundException("Workshop not found with id " + workshopId));

        if (workshop.getStatus() != Workshop.WorkshopStatus.ACTIVE) {
            throw new ConflictException("This workshop has been cancelled. Registration is not allowed.");
        }

        if (workshop.getSeats_remaining() <= 0) {
            throw new ConflictException("No seats remaining for this workshop.");
        }

        if (!workshop.getStart_datetime().isAfter(LocalDateTime.now())) {
            throw new ConflictException("Workshop has already started.");
        }

        Optional<Registration> existing = registrationRepository.findByUser_IdAndWorkshop_Id(userId, workshopId);
        if (existing.isPresent() && existing.get().getStatus() == Registration.RegistrationStatus.ACTIVE) {
            throw new ConflictException("User is already registered for this workshop.");
        }

        Registration registration;
        if (existing.isPresent() && existing.get().getStatus() == Registration.RegistrationStatus.CANCELLED) {
            registration = existing.get();
            registration.setStatus(Registration.RegistrationStatus.ACTIVE);
            registration.setCancelled_at(null);
            registration.setCreated_at(LocalDateTime.now());
        } else {
            CreateRegistrationRequest stub = new CreateRegistrationRequest();
            registration = registrationMapper.createEntity(stub);
            registration.setUser(user);
            registration.setWorkshop(workshop);
            registration.setCreated_at(LocalDateTime.now());
            registration.setCancelled_at(null);
        }

        workshop.setSeats_remaining(workshop.getSeats_remaining() - 1);
        Registration savedRegistration = registrationRepository.save(registration);
        workshopRepository.save(workshop);
        return registrationMapper.toResponse(savedRegistration);
    }

    @Override
    public List<RegistrationResponse> getMyRegistrations(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id " + userId);
        }
        return registrationRepository.findByUser_Id(userId).stream()
                .map(registrationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public RegistrationResponse cancelRegistration(Long registrationId, Long currentUserId, boolean isAdmin) {

        Registration registration = registrationRepository.findById(registrationId).orElseThrow(() -> new ResourceNotFoundException("Registration not found with id " + registrationId));

        if (!isAdmin && !registration.getUser().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You can only cancel your own registration.");
        }

        if (registration.getStatus() != Registration.RegistrationStatus.ACTIVE) {
            throw new ConflictException("Registration is already cancelled or inactive.");
        }

        if (!registration.getWorkshop().getStart_datetime().isAfter(LocalDateTime.now())) {
            throw new ConflictException("You can not cancel a registration for a workshop that has already started.");
        }

        Workshop workshop = registration.getWorkshop();

        registration.setStatus(Registration.RegistrationStatus.CANCELLED);
        registration.setCancelled_at(LocalDateTime.now());

        workshop.setSeats_remaining(workshop.getSeats_remaining() + 1);

        Registration updatedRegistration = registrationRepository.save(registration);
        workshopRepository.save(workshop);

        return registrationMapper.toResponse(updatedRegistration);
    }

//    @Override
//    @Transactional
//    public void deleteRegistration(Long id) {
//        if (registrationRepository.existsById(id)) {
//            registrationRepository.deleteById(id);
//        } else {
//            throw new ConflictException("Registration not found.");
//        }
//    }
}


