package ru.itmo.citysystem.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import ru.itmo.citysystem.domain.Climate;
import ru.itmo.citysystem.domain.Government;
import ru.itmo.citysystem.domain.StandardOfLiving;

public record CityImportRecord(
        @NotBlank(message = "City name is required") @Size(max = 255) String name,
        @NotNull @Valid CoordinateInput coordinates,
        @Positive(message = "Area must be greater than 0") int area,
        @Positive(message = "Population must be greater than 0") int population,
        LocalDate establishmentDate,
        boolean capital,
        Integer metersAboveSeaLevel,
        Climate climate,
        Government government,
        StandardOfLiving standardOfLiving,
        @Valid HumanInput governor
) {
}
