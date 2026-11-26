package ru.itmo.citysystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.itmo.citysystem.domain.Human;

public interface HumanRepository extends JpaRepository<Human, Integer> {
}
