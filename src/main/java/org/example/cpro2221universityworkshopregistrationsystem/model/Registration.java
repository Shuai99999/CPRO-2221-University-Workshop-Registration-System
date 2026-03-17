package org.example.cpro2221universityworkshopregistrationsystem.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "registration",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "workshop_id"})
)
public class Registration {
    public enum RegistrationStatus {
        ACTIVE,
        CANCELLED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "workshop_id")
    private Workshop workshop;

    @Enumerated(EnumType.STRING)
    private RegistrationStatus status = RegistrationStatus.ACTIVE;
    private LocalDateTime created_at;
    private LocalDateTime cancelled_at;

    public Registration() {
    }

    public Registration(User user, Workshop workshop, RegistrationStatus status, LocalDateTime created_at, LocalDateTime cancelled_at) {
        this.user = user;
        this.workshop = workshop;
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Workshop getWorkshop() {
        return workshop;
    }

    public void setWorkshop(Workshop workshop) {
        this.workshop = workshop;
    }

    public RegistrationStatus getStatus() {
        return status;
    }

    public void setStatus(RegistrationStatus status) {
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
}
