package ru.itmo.citysystem.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import ru.itmo.citysystem.domain.Coordinates;
import ru.itmo.citysystem.error.ApiException;
import ru.itmo.citysystem.repository.CityRepository;
import ru.itmo.citysystem.repository.HumanRepository;

@Service
public class UniquenessService {
    private final CityRepository cityRepository;
    private final HumanRepository humanRepository;

    public UniquenessService(CityRepository cityRepository, HumanRepository humanRepository) {
        this.cityRepository = cityRepository;
        this.humanRepository = humanRepository;
    }

    public void validateCity(String rawName, boolean capital, Coordinates coordinates, Integer excludeCityId) {
        String name = rawName.trim();
        if (cityRepository.existsByNameIgnoreCase(name, excludeCityId)) {
            throw new ApiException(HttpStatus.CONFLICT, "City name must be unique: " + name);
        }
        if (cityRepository.existsByCoordinatesPair(coordinates.getX(), coordinates.getY(), excludeCityId)) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Coordinates must be unique: (" + coordinates.getX() + ", " + coordinates.getY() + ")");
        }
        if (capital && cityRepository.existsCapital(excludeCityId)) {
            throw new ApiException(HttpStatus.CONFLICT, "Only one capital city is allowed.");
        }
    }

    public void validateGovernorName(String rawName, Integer excludeHumanId) {
        String name = rawName.trim();
        if (humanRepository.existsByNameIgnoreCase(name, excludeHumanId)) {
            throw new ApiException(HttpStatus.CONFLICT, "Governor name must be unique: " + name);
        }
    }
}
