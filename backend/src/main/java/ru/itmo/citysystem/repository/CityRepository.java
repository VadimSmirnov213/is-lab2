package ru.itmo.citysystem.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itmo.citysystem.domain.City;

public interface CityRepository extends JpaRepository<City, Integer>, JpaSpecificationExecutor<City> {
    boolean existsByCoordinatesId(Integer coordinateId);
    boolean existsByGovernorId(Integer governorId);
    Optional<City> findByCoordinatesId(Integer coordinateId);
    Optional<City> findByGovernorId(Integer governorId);

    @Query("""
            select case when count(c) > 0 then true else false end
            from City c
            where lower(c.name) = lower(:name)
              and (:excludeId is null or c.id <> :excludeId)
            """)
    boolean existsByNameIgnoreCase(@Param("name") String name, @Param("excludeId") Integer excludeId);

    @Query("""
            select case when count(c) > 0 then true else false end
            from City c
            where c.coordinates.x = :x and c.coordinates.y = :y
              and (:excludeId is null or c.id <> :excludeId)
            """)
    boolean existsByCoordinatesPair(@Param("x") Integer x, @Param("y") int y, @Param("excludeId") Integer excludeId);

    @Query("""
            select case when count(c) > 0 then true else false end
            from City c
            where c.capital = true
              and (:excludeId is null or c.id <> :excludeId)
            """)
    boolean existsCapital(@Param("excludeId") Integer excludeId);
}
