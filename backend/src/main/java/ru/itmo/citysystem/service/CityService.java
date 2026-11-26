package ru.itmo.citysystem.service;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.citysystem.domain.City;
import ru.itmo.citysystem.domain.Climate;
import ru.itmo.citysystem.domain.Coordinates;
import ru.itmo.citysystem.domain.Government;
import ru.itmo.citysystem.domain.Human;
import ru.itmo.citysystem.domain.StandardOfLiving;
import ru.itmo.citysystem.dto.CityRequest;
import ru.itmo.citysystem.dto.CityResponse;
import ru.itmo.citysystem.dto.CoordinateInput;
import ru.itmo.citysystem.dto.HumanInput;
import ru.itmo.citysystem.dto.PageResponse;
import ru.itmo.citysystem.error.ApiException;
import ru.itmo.citysystem.repository.CityRepository;
import ru.itmo.citysystem.repository.CoordinatesRepository;
import ru.itmo.citysystem.repository.HumanRepository;

@Service
public class CityService {
    private static final Set<String> ALLOWED_SORTS = Set.of(
            "id", "name", "creationDate", "area", "population", "establishmentDate",
            "capital", "metersAboveSeaLevel", "climate", "government", "standardOfLiving"
    );

    private final CityRepository cityRepository;
    private final CoordinatesRepository coordinatesRepository;
    private final HumanRepository humanRepository;
    private final CityMapper mapper;
    private final UniquenessService uniquenessService;

    public CityService(CityRepository cityRepository, CoordinatesRepository coordinatesRepository,
                       HumanRepository humanRepository, CityMapper mapper, UniquenessService uniquenessService) {
        this.cityRepository = cityRepository;
        this.coordinatesRepository = coordinatesRepository;
        this.humanRepository = humanRepository;
        this.mapper = mapper;
        this.uniquenessService = uniquenessService;
    }

    @Transactional(readOnly = true)
    public PageResponse<CityResponse> findAll(int page, int size, String sort, Sort.Direction direction,
                                               String name, Climate climate, Government government,
                                               StandardOfLiving standardOfLiving, String governorName) {
        if (page < 0) throw new ApiException(HttpStatus.BAD_REQUEST, "Page number cannot be negative.");
        if (size < 1 || size > 100) throw new ApiException(HttpStatus.BAD_REQUEST, "Page size must be between 1 and 100.");
        if (!ALLOWED_SORTS.contains(sort)) throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported sort field.");

        Specification<City> specification = (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (name != null && !name.isEmpty()) predicates.add(builder.equal(root.get("name"), name));
            if (climate != null) predicates.add(builder.equal(root.get("climate"), climate));
            if (government != null) predicates.add(builder.equal(root.get("government"), government));
            if (standardOfLiving != null) predicates.add(builder.equal(root.get("standardOfLiving"), standardOfLiving));
            if (governorName != null && !governorName.isEmpty()) {
                predicates.add(builder.equal(root.join("governor").get("name"), governorName));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };

        Page<City> result = cityRepository.findAll(
                specification,
                PageRequest.of(page, size, Sort.by(direction, sort).and(Sort.by("id")))
        );
        return new PageResponse<>(result.getContent().stream().map(mapper::toResponse).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public CityResponse findById(Integer id) {
        return mapper.toResponse(requireCity(id));
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public CityResponse create(CityRequest request) {
        City city = new City();
        Coordinates coordinates = resolveCoordinates(request, null);
        Human governor = resolveGovernor(request, null);
        uniquenessService.validateCity(request.name(), request.capital(), coordinates, null);
        apply(city, request, coordinates, governor);
        return mapper.toResponse(cityRepository.save(city));
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public CityResponse update(Integer id, CityRequest request) {
        City city = requireCity(id);
        if (request.version() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "City version is required for an update.");
        }
        if (!request.version().equals(city.getVersion())) {
            throw new ApiException(HttpStatus.CONFLICT, "City was modified by another user. Reload and try again.");
        }

        Coordinates oldCoordinates = city.getCoordinates();
        Human oldGovernor = city.getGovernor();
        Coordinates coordinates = resolveCoordinates(request, city);
        Human governor = resolveGovernor(request, city);
        uniquenessService.validateCity(request.name(), request.capital(), coordinates, city.getId());
        apply(city, request, coordinates, governor);
        CityResponse response = mapper.toResponse(cityRepository.saveAndFlush(city));

        if (!oldCoordinates.getId().equals(coordinates.getId())) {
            coordinatesRepository.delete(oldCoordinates);
        }
        if (oldGovernor != null && (governor == null || !oldGovernor.getId().equals(governor.getId()))) {
            humanRepository.delete(oldGovernor);
        }
        return response;
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void delete(Integer id) {
        City city = requireCity(id);
        cityRepository.delete(city);
        cityRepository.flush();
        coordinatesRepository.delete(city.getCoordinates());
        if (city.getGovernor() != null) {
            humanRepository.delete(city.getGovernor());
        }
    }

    private City requireCity(Integer id) {
        return cityRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "City " + id + " was not found."));
    }

    private Coordinates resolveCoordinates(CityRequest request, City current) {
        if ((request.coordinateId() == null) == (request.coordinates() == null)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Choose one existing coordinate object or provide one new coordinate object.");
        }
        if (request.coordinateId() != null) {
            Coordinates coordinates = coordinatesRepository.findById(request.coordinateId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Coordinates were not found."));
            cityRepository.findByCoordinatesId(coordinates.getId()).ifPresent(linked -> {
                if (current == null || !linked.getId().equals(current.getId())) {
                    throw new ApiException(HttpStatus.CONFLICT, "Those coordinates are already linked to another city.");
                }
            });
            return coordinates;
        }
        CoordinateInput input = request.coordinates();
        Coordinates existing = current == null ? null : current.getCoordinates();
        if (existing != null && existing.getX().equals(input.x()) && existing.getY() == input.y()) {
            return existing;
        }
        return coordinatesRepository.save(new Coordinates(input.x(), input.y()));
    }

    private Human resolveGovernor(CityRequest request, City current) {
        if (request.governorId() != null && request.governor() != null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Choose either an existing governor or provide a new governor, not both.");
        }
        if (request.governorId() != null) {
            Human governor = humanRepository.findById(request.governorId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Governor was not found."));
            cityRepository.findByGovernorId(governor.getId()).ifPresent(linked -> {
                if (current == null || !linked.getId().equals(current.getId())) {
                    throw new ApiException(HttpStatus.CONFLICT, "That governor is already linked to another city.");
                }
            });
            uniquenessService.validateGovernorName(governor.getName(), governor.getId());
            return governor;
        }
        if (request.governor() == null) {
            return null;
        }
        HumanInput input = request.governor();
        Human existing = current == null ? null : current.getGovernor();
        String name = input.name().trim();
        uniquenessService.validateGovernorName(name, existing == null ? null : existing.getId());
        if (existing != null && existing.getName().equals(name) && existing.getAge() == input.age()
                && Objects.equals(existing.getHeight(), input.height())) {
            return existing;
        }
        return humanRepository.save(new Human(name, input.age(), input.height()));
    }

    private void apply(City city, CityRequest request, Coordinates coordinates, Human governor) {
        city.setName(request.name().trim());
        city.setCoordinates(coordinates);
        city.setArea(request.area());
        city.setPopulation(request.population());
        city.setEstablishmentDate(request.establishmentDate());
        city.setCapital(request.capital());
        city.setMetersAboveSeaLevel(request.metersAboveSeaLevel());
        city.setClimate(request.climate());
        city.setGovernment(request.government());
        city.setStandardOfLiving(request.standardOfLiving());
        city.setGovernor(governor);
    }
}
