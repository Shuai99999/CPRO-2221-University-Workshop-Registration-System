package org.example.cpro2221universityworkshopregistrationsystem.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Workshop {
    public enum WorkshopStatus {
        ACTIVE,
        CANCELLED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String description;
    private String location;
    private LocalDateTime start_datetime;
    private Integer total_seats;
    private Integer seats_remaining;
    @Enumerated(EnumType.STRING)
    private WorkshopStatus status = WorkshopStatus.ACTIVE;

    public Workshop() {
    }

    public Workshop(Long id, String title, String description, String location, LocalDateTime start_datetime, Integer total_seats, Integer seats_remaining, WorkshopStatus status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.location = location;
        this.start_datetime = start_datetime;
        this.total_seats = total_seats;
        this.seats_remaining = seats_remaining;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDateTime getStart_datetime() {
        return start_datetime;
    }

    public void setStart_datetime(LocalDateTime start_datetime) {
        this.start_datetime = start_datetime;
    }

    public Integer getTotal_seats() {
        return total_seats;
    }

    public void setTotal_seats(Integer total_seats) {
        this.total_seats = total_seats;
    }

    public Integer getSeats_remaining() {
        return seats_remaining;
    }

    public void setSeats_remaining(Integer seats_remaining) {
        this.seats_remaining = seats_remaining;
    }

    public WorkshopStatus getStatus() {
        return status;
    }

    public void setStatus(WorkshopStatus status) {
        this.status = status;
    }
}
