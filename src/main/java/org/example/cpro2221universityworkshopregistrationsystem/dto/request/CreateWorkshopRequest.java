package org.example.cpro2221universityworkshopregistrationsystem.dto.request;

import jakarta.validation.constraints.*;
import org.example.cpro2221universityworkshopregistrationsystem.model.Workshop;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public class CreateWorkshopRequest {
    @NotBlank(message = "Title is required")
    @Size(min = 5, max = 80, message = "Title must be between 5 and 80 characters")
    private String title;
    private String description;
    @NotBlank(message = "Location is required")
    private String location;
    @NotNull(message = "Start datetime is required")
    @Future(message = "Start datetime must be in the future")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime start_datetime;
    @NotNull(message = "Total seats is required")
    @Min(value = 1, message = "Total seats must be greater than 0")
    private Integer total_seats;
    private Integer seats_remaining;
    private Workshop.WorkshopStatus status;

    public CreateWorkshopRequest() {
    }

    public CreateWorkshopRequest(String title, String description, String location, LocalDateTime start_datetime, Integer total_seats, Integer seats_remaining, Workshop.WorkshopStatus status) {
        this.title = title;
        this.description = description;
        this.location = location;
        this.start_datetime = start_datetime;
        this.total_seats = total_seats;
        this.seats_remaining = seats_remaining;
        this.status = status;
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

    public Workshop.WorkshopStatus getStatus() {
        return status;
    }

    public void setStatus(Workshop.WorkshopStatus status) {
        this.status = status;
    }
}
