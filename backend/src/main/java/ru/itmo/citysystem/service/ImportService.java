package ru.itmo.citysystem.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import ru.itmo.citysystem.domain.ImportOperation;
import ru.itmo.citysystem.dto.CityImportRecord;
import ru.itmo.citysystem.dto.CityRequest;
import ru.itmo.citysystem.dto.ImportOperationResponse;
import ru.itmo.citysystem.dto.PageResponse;
import ru.itmo.citysystem.error.ApiException;
import ru.itmo.citysystem.repository.ImportOperationRepository;
import ru.itmo.citysystem.security.UserPrincipal;

@Service
public class ImportService {
    private final ImportOperationRepository importOperationRepository;
    private final CityService cityService;
    private final ObjectReader importReader;
    private final Validator validator;
    private final TransactionTemplate importTransaction;

    public ImportService(ImportOperationRepository importOperationRepository, CityService cityService,
                         ObjectMapper objectMapper, Validator validator,
                         PlatformTransactionManager transactionManager) {
        this.importOperationRepository = importOperationRepository;
        this.cityService = cityService;
        this.importReader = objectMapper.readerFor(new TypeReference<List<CityImportRecord>>() {})
                .with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS, DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        this.validator = validator;
        this.importTransaction = new TransactionTemplate(transactionManager);
        this.importTransaction.setIsolationLevel(TransactionDefinition.ISOLATION_SERIALIZABLE);
        this.importTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public ImportOperationResponse importCities(MultipartFile file, UserPrincipal principal) {
        String username = principal.getUsername();
        try {
            List<CityImportRecord> records = parseFile(file);
            validateBatch(records);
            ImportOperation operation = importTransaction.execute(status -> persistAll(username, records));
            return toResponse(operation);
        } catch (RuntimeException exception) {
            String message = exception instanceof ApiException ? exception.getMessage() : "Could not complete the import.";
            try {
                importOperationRepository.save(ImportOperation.failed(username, message));
            } catch (RuntimeException historyException) {
                exception.addSuppressed(historyException);
            }
            throw exception;
        }
    }

    private ImportOperation persistAll(String username, List<CityImportRecord> records) {
        for (int index = 0; index < records.size(); index++) {
            try {
                cityService.create(toRequest(records.get(index)));
            } catch (ApiException exception) {
                throw new ApiException(exception.getStatus(), "Row " + (index + 1) + ": " + exception.getMessage());
            }
        }
        try {
            return importOperationRepository.save(ImportOperation.success(username, records.size()));
        } catch (DataIntegrityViolationException exception) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the import result.", exception);
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<ImportOperationResponse> history(UserPrincipal principal, int page, int size) {
        if (page < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Page number cannot be negative.");
        }
        if (size < 1 || size > 100) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Page size must be between 1 and 100.");
        }
        PageRequest pageable = PageRequest.of(page, size);
        Page<ImportOperation> result = principal.isAdmin()
                ? importOperationRepository.findAllByOrderByCreatedAtDescIdDesc(pageable)
                : importOperationRepository.findByUsernameIgnoreCaseOrderByCreatedAtDescIdDesc(
                        principal.getUsername(), pageable);
        return new PageResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    private List<CityImportRecord> parseFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Import file is empty.");
        }
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!filename.endsWith(".json")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only JSON import files are supported.");
        }
        List<CityImportRecord> records;
        try (var input = file.getInputStream()) {
            records = importReader.readValue(input);
        } catch (JsonMappingException exception) {
            List<JsonMappingException.Reference> path = exception.getPath();
            if (!path.isEmpty() && path.get(0).getIndex() >= 0) {
                String field = path.stream().map(JsonMappingException.Reference::getFieldName)
                        .filter(Objects::nonNull).collect(Collectors.joining("."));
                String detail = field.isEmpty() ? "invalid city object." : "invalid value for " + field + ".";
                throw new ApiException(HttpStatus.BAD_REQUEST, "Row " + (path.get(0).getIndex() + 1) + ": " + detail);
            }
            throw new ApiException(HttpStatus.BAD_REQUEST, "Import file is not a valid JSON array of cities.");
        } catch (IOException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Import file is not a valid JSON array of cities.");
        }
        if (records == null || records.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Import file must contain at least one city.");
        }
        return records;
    }

    private void validateBatch(List<CityImportRecord> records) {
        for (int index = 0; index < records.size(); index++) {
            CityImportRecord record = records.get(index);
            String row = "Row " + (index + 1) + ": ";
            if (record == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, row + "a city object is required.");
            }
            Set<ConstraintViolation<CityImportRecord>> violations = validator.validate(record);
            if (!violations.isEmpty()) {
                ConstraintViolation<CityImportRecord> first = violations.iterator().next();
                throw new ApiException(HttpStatus.BAD_REQUEST, row + first.getPropertyPath() + " " + first.getMessage());
            }
        }
    }

    private CityRequest toRequest(CityImportRecord record) {
        return new CityRequest(
                record.name(),
                null,
                record.coordinates(),
                record.area(),
                record.population(),
                record.establishmentDate(),
                record.capital(),
                record.metersAboveSeaLevel(),
                record.climate(),
                record.government(),
                record.standardOfLiving(),
                null,
                record.governor(),
                null
        );
    }

    private ImportOperationResponse toResponse(ImportOperation operation) {
        return new ImportOperationResponse(
                operation.getId(),
                operation.getStatus(),
                operation.getUsername(),
                operation.getAddedCount(),
                operation.getErrorMessage(),
                operation.getCreatedAt()
        );
    }
}
