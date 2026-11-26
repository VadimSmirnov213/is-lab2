package ru.itmo.citysystem.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ru.itmo.citysystem.domain.City;

public interface CityRepository extends JpaRepository<City, Integer>, JpaSpecificationExecutor<City> {
    boolean existsByCoordinatesId(Integer coordinateId);
    boolean existsByGovernorId(Integer governorId);
    Optional<City> findByCoordinatesId(Integer coordinateId);
    Optional<City> findByGovernorId(Integer governorId);
    Optional<City> findFirstByOrderByNameAscIdAsc();
    Optional<City> findFirstByOrderByAreaDescIdAsc();
    Optional<City> findFirstByOrderByPopulationDescIdAsc();
}

