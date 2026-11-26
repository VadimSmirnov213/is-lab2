package ru.itmo.citysystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.itmo.citysystem.domain.Coordinates;

public interface CoordinatesRepository extends JpaRepository<Coordinates, Integer> {
}

