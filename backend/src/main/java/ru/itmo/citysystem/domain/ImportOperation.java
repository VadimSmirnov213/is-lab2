package ru.itmo.citysystem.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.ZonedDateTime;

@Entity
@Table(name = "import_operations")
public class ImportOperation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ImportStatus status;

    @Column(nullable = false, length = 64)
    private String username;

    @Column(name = "added_count")
    private Integer addedCount;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    protected ImportOperation() {
    }

    public static ImportOperation success(String username, int addedCount) {
        ImportOperation operation = new ImportOperation();
        operation.status = ImportStatus.SUCCESS;
        operation.username = username;
        operation.addedCount = addedCount;
        return operation;
    }

    public static ImportOperation failed(String username, String errorMessage) {
        ImportOperation operation = new ImportOperation();
        operation.status = ImportStatus.FAILED;
        operation.username = username;
        operation.errorMessage = truncate(errorMessage);
        return operation;
    }

    @PrePersist
    void assignCreatedAt() {
        if (createdAt == null) {
            createdAt = ZonedDateTime.now();
        }
    }

    private static String truncate(String value) {
        if (value == null) {
            return null;
        }
        return value.length() <= 1000 ? value : value.substring(0, 1000);
    }

    public Long getId() {
        return id;
    }

    public ImportStatus getStatus() {
        return status;
    }

    public String getUsername() {
        return username;
    }

    public Integer getAddedCount() {
        return addedCount;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }
}
