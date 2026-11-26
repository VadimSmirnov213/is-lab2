package ru.itmo.citysystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itmo.citysystem.domain.Human;

public interface HumanRepository extends JpaRepository<Human, Integer> {
    @Query("""
            select case when count(h) > 0 then true else false end
            from Human h
            where lower(h.name) = lower(:name)
              and (:excludeId is null or h.id <> :excludeId)
            """)
    boolean existsByNameIgnoreCase(@Param("name") String name, @Param("excludeId") Integer excludeId);
}
