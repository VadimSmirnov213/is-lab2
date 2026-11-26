package ru.itmo.citysystem.service;

import org.springframework.stereotype.Component;
import ru.itmo.citysystem.domain.City;
import ru.itmo.citysystem.domain.Coordinates;
import ru.itmo.citysystem.domain.Human;
import ru.itmo.citysystem.dto.CityResponse;
import ru.itmo.citysystem.dto.CoordinateResponse;
import ru.itmo.citysystem.dto.HumanResponse;

@Component
public class CityMapper {
    public CityResponse toResponse(City city) {
        return new CityResponse(
                city.getId(),
                city.getName(),
                toResponse(city.getCoordinates(), true),
                city.getCreationDate(),
                city.getArea(),
                city.getPopulation(),
                city.getEstablishmentDate(),
                city.isCapital(),
                city.getMetersAboveSeaLevel(),
                city.getClimate(),
                city.getGovernment(),
                city.getStandardOfLiving(),
                city.getGovernor() == null ? null : toResponse(city.getGovernor(), true),
                city.getVersion()
        );
    }

    public CoordinateResponse toResponse(Coordinates coordinates, boolean linked) {
        return new CoordinateResponse(coordinates.getId(), coordinates.getX(), coordinates.getY(), linked);
    }

    public HumanResponse toResponse(Human human, boolean linked) {
        return new HumanResponse(human.getId(), human.getName(), human.getAge(), human.getHeight(), linked);
    }
}

