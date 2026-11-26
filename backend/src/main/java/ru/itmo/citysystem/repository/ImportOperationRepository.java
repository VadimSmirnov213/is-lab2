package ru.itmo.citysystem.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.itmo.citysystem.domain.ImportOperation;

public interface ImportOperationRepository extends JpaRepository<ImportOperation, Long> {
    Page<ImportOperation> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);
    Page<ImportOperation> findByUsernameIgnoreCaseOrderByCreatedAtDescIdDesc(String username, Pageable pageable);
}
