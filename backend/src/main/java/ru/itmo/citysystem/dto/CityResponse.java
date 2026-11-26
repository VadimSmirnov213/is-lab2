package ru.itmo.citysystem.dto;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import ru.itmo.citysystem.domain.Climate;
import ru.itmo.citysystem.domain.Government;
import ru.itmo.citysystem.domain.StandardOfLiving;

public record CityResponse(
        Integer id,
        String name,
        CoordinateResponse coordinates,
        ZonedDateTime creationDate,
        int area,
        int population,
        LocalDate establishmentDate,
        boolean capital,
        Integer metersAboveSeaLevel,
        Climate climate,
        Government government,
        StandardOfLiving standardOfLiving,
        HumanResponse governor,
        Long version
) {
}

