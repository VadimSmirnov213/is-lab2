package ru.itmo.citysystem.service;

import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.citysystem.domain.City;
import ru.itmo.citysystem.domain.Government;
import ru.itmo.citysystem.domain.StandardOfLiving;
import ru.itmo.citysystem.dto.CityResponse;
import ru.itmo.citysystem.dto.DistanceResponse;
import ru.itmo.citysystem.error.ApiException;
import ru.itmo.citysystem.repository.CityRepository;

@Service
public class SpecialOperationService {
    private final CityRepository cityRepository;
    private final CityMapper mapper;

    public SpecialOperationService(CityRepository cityRepository, CityMapper mapper) {
        this.cityRepository = cityRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public CityResponse cityWithMinimumName() {
        City city = all().stream().min(Comparator.comparing(City::getName).thenComparing(City::getId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "There are no cities."));
        return mapper.toResponse(city);
    }

    @Transactional(readOnly = true)
    public long countGovernmentGreaterThan(Government value) {
        return all().stream()
                .filter(city -> city.getGovernment() != null && city.getGovernment().compareTo(value) > 0)
                .count();
    }

    @Transactional(readOnly = true)
    public List<CityResponse> standardOfLivingGreaterThan(StandardOfLiving value) {
        return all().stream()
                .filter(city -> city.getStandardOfLiving() != null && city.getStandardOfLiving().compareTo(value) > 0)
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DistanceResponse distanceToLargestArea() {
        City city = all().stream().max(Comparator.comparingInt(City::getArea).thenComparing(City::getId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "There are no cities."));
        return distance(city);
    }

    @Transactional(readOnly = true)
    public DistanceResponse distanceToMaximumPopulation() {
        City city = all().stream().max(Comparator.comparingInt(City::getPopulation).thenComparing(City::getId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "There are no cities."));
        return distance(city);
    }

    private List<City> all() {
        return cityRepository.findAll();
    }

    private DistanceResponse distance(City city) {
        double value = Math.hypot(city.getCoordinates().getX(), city.getCoordinates().getY());
        return new DistanceResponse(city.getId(), city.getName(), value);
    }
}
