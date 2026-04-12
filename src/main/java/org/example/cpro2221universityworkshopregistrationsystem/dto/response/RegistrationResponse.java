package org.example.cpro2221universityworkshopregistrationsystem.dto.response;

import org.example.cpro2221universityworkshopregistrationsystem.model.Registration;

import java.time.LocalDateTime;

public class RegistrationResponse {
    private Long id;
    private Long user_id;
    private Long workshop_id;
    private String user_email;
    private Registration.RegistrationStatus status;
    private LocalDateTime created_at;
    private LocalDateTime cancelled_at;
    /** Denormalized for lists / API consumers */
    private String workshop_title;
    private LocalDateTime workshop_start_datetime;

    public RegistrationResponse() {
    }

    public RegistrationResponse(Long id, Long user_id, Long workshop_id, String user_email, Registration.RegistrationStatus status, LocalDateTime created_at, LocalDateTime cancelled_at) {
        this.id = id;
        this.user_id = user_id;
        this.workshop_id = workshop_id;
        this.user_email = user_email;
        this.status = status;
        this.created_at = created_at;
        this.cancelled_at = cancelled_at;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUser_id() {
        return user_id;
    }

    public void setUser_id(Long user_id) {
        this.user_id = user_id;
    }

    public Long getWorkshop_id() {
        return workshop_id;
    }

    public void setWorkshop_id(Long workshop_id) {
        this.workshop_id = workshop_id;
    }

    public String getUser_email() {
        return user_email;
    }

    public void setUser_email(String user_email) {
        this.user_email = user_email;
    }

    public Registration.RegistrationStatus getStatus() {
        return status;
    }

    public void setStatus(Registration.RegistrationStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreated_at() {
        return created_at;
    }

    public void setCreated_at(LocalDateTime created_at) {
        this.created_at = created_at;
    }

    public LocalDateTime getCancelled_at() {
        return cancelled_at;
    }

    public void setCancelled_at(LocalDateTime cancelled_at) {
        this.cancelled_at = cancelled_at;
    }

    public String getWorkshop_title() {
        return workshop_title;
    }

    public void setWorkshop_title(String workshop_title) {
        this.workshop_title = workshop_title;
    }

    public LocalDateTime getWorkshop_start_datetime() {
        return workshop_start_datetime;
    }

    public void setWorkshop_start_datetime(LocalDateTime workshop_start_datetime) {
        this.workshop_start_datetime = workshop_start_datetime;
    }
}
