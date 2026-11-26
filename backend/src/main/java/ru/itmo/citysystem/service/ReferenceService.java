package ru.itmo.citysystem.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.citysystem.domain.Coordinates;
import ru.itmo.citysystem.domain.Human;
import ru.itmo.citysystem.dto.CoordinateInput;
import ru.itmo.citysystem.dto.CoordinateResponse;
import ru.itmo.citysystem.dto.HumanInput;
import ru.itmo.citysystem.dto.HumanResponse;
import ru.itmo.citysystem.error.ApiException;
import ru.itmo.citysystem.repository.CityRepository;
import ru.itmo.citysystem.repository.CoordinatesRepository;
import ru.itmo.citysystem.repository.HumanRepository;

@Service
public class ReferenceService {
    private final CoordinatesRepository coordinatesRepository;
    private final HumanRepository humanRepository;
    private final CityRepository cityRepository;
    private final CityMapper mapper;
    private final UniquenessService uniquenessService;

    public ReferenceService(CoordinatesRepository coordinatesRepository, HumanRepository humanRepository,
                            CityRepository cityRepository, CityMapper mapper, UniquenessService uniquenessService) {
        this.coordinatesRepository = coordinatesRepository;
        this.humanRepository = humanRepository;
        this.cityRepository = cityRepository;
        this.mapper = mapper;
        this.uniquenessService = uniquenessService;
    }

    @Transactional(readOnly = true)
    public List<CoordinateResponse> coordinates() {
        return coordinatesRepository.findAll().stream()
                .map(item -> mapper.toResponse(item, cityRepository.existsByCoordinatesId(item.getId())))
                .toList();
    }

    @Transactional
    public CoordinateResponse createCoordinates(CoordinateInput input) {
        return mapper.toResponse(coordinatesRepository.save(new Coordinates(input.x(), input.y())), false);
    }

    @Transactional
    public void deleteCoordinates(Integer id) {
        if (cityRepository.existsByCoordinatesId(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Delete the linked city instead; its coordinates will be deleted with it.");
        }
        if (!coordinatesRepository.existsById(id)) throw new ApiException(HttpStatus.NOT_FOUND, "Coordinates were not found.");
        coordinatesRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<HumanResponse> humans() {
        return humanRepository.findAll().stream()
                .map(item -> mapper.toResponse(item, cityRepository.existsByGovernorId(item.getId())))
                .toList();
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public HumanResponse createHuman(HumanInput input) {
        uniquenessService.validateGovernorName(input.name(), null);
        return mapper.toResponse(humanRepository.save(new Human(input.name().trim(), input.age(), input.height())), false);
    }

    @Transactional
    public void deleteHuman(Integer id) {
        if (cityRepository.existsByGovernorId(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Delete the linked city instead; its governor will be deleted with it.");
        }
        if (!humanRepository.existsById(id)) throw new ApiException(HttpStatus.NOT_FOUND, "Governor was not found.");
        humanRepository.deleteById(id);
    }
}

