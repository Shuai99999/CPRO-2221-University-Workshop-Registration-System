package org.example.cpro2221universityworkshopregistrationsystem.service;

import org.example.cpro2221universityworkshopregistrationsystem.dto.request.CreateWorkshopRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.request.UpdateWorkshopRequest;
import org.example.cpro2221universityworkshopregistrationsystem.dto.response.WorkshopResponse;
import org.example.cpro2221universityworkshopregistrationsystem.exception.ConflictException;
import org.example.cpro2221universityworkshopregistrationsystem.exception.ResourceNotFoundException;
import org.example.cpro2221universityworkshopregistrationsystem.mapper.WorkshopMapper;
import org.example.cpro2221universityworkshopregistrationsystem.model.Workshop;
import org.example.cpro2221universityworkshopregistrationsystem.repository.WorkshopRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkshopServiceImpl implements WorkshopService {
    private final WorkshopRepository workshopRepository;
    private final WorkshopMapper workshopMapper;

    public WorkshopServiceImpl(WorkshopMapper workshopMapper, WorkshopRepository workshopRepository) {
        this.workshopMapper = workshopMapper;
        this.workshopRepository = workshopRepository;
    }

    @Override
    public List<WorkshopResponse> getAllWorkshops() {
        return workshopRepository.findAll().stream().map(workshopMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<WorkshopResponse> getUpcomingWorkshops() {
        LocalDateTime now = LocalDateTime.now();
        return workshopRepository
                .findActiveUpcoming(
                        Workshop.WorkshopStatus.ACTIVE,
                        now,
                        Sort.by(Sort.Direction.ASC, "start_datetime"))
                .stream()
                .map(workshopMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Page<WorkshopResponse> getUpcomingWorkshops(Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();
        return workshopRepository
                .findActiveUpcomingPage(Workshop.WorkshopStatus.ACTIVE, now, pageable)
                .map(workshopMapper::toResponse);
    }

    @Override
    public WorkshopResponse getWorkshopById(Long id) {
        return workshopRepository.findById(id).map(workshopMapper::toResponse).orElseThrow(() -> new ResourceNotFoundException("Workshop not found with id " + id));
    }

    @Override
    @Transactional
    public WorkshopResponse createWorkshop(CreateWorkshopRequest request) {
        Workshop workshop = workshopMapper.createEntity(request);
        if (workshop.getStatus() == null) {
            workshop.setStatus(Workshop.WorkshopStatus.ACTIVE);
        }
        Workshop savedWorkshop = workshopRepository.save(workshop);
        return workshopMapper.toResponse(savedWorkshop);
    }

    @Override
    @Transactional
    public WorkshopResponse updateWorkshop(Long id, UpdateWorkshopRequest request) {
        return workshopRepository.findById(id).map(workshop -> {
            workshopMapper.updateEntity(workshop, request);
            Workshop updatedWorkshop = workshopRepository.save(workshop);
            return workshopMapper.toResponse(updatedWorkshop);
        }).orElseThrow(() -> new ResourceNotFoundException("Workshop not found with id " + id));
    }

    @Override
    @Transactional
    public WorkshopResponse cancelWorkshop(Long id) {
        return workshopRepository.findById(id).map(workshop -> {
            if (workshop.getStatus() != Workshop.WorkshopStatus.ACTIVE) {
                throw new ConflictException("Workshop is not active.");
            }
            workshop.setStatus(Workshop.WorkshopStatus.CANCELLED);
            Workshop updatedWorkshop = workshopRepository.save(workshop);
            return workshopMapper.toResponse(updatedWorkshop);
        }).orElseThrow(() -> new ResourceNotFoundException("Workshop not found with id " + id));
    }

    @Override
    @Transactional
    public void deleteWorkshop(Long id) {
        if (workshopRepository.existsById(id)) {
            workshopRepository.deleteById(id);
        } else {
            throw new ResourceNotFoundException("Workshop not found with id " + id);
        }
    }
}
