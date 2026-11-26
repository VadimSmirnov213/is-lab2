package ru.itmo.citysystem.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.citysystem.domain.Government;
import ru.itmo.citysystem.domain.StandardOfLiving;
import ru.itmo.citysystem.dto.CityResponse;
import ru.itmo.citysystem.dto.CountResponse;
import ru.itmo.citysystem.dto.DistanceResponse;
import ru.itmo.citysystem.service.SpecialOperationService;

@RestController
@RequestMapping("/api/operations")
public class SpecialOperationController {
    private final SpecialOperationService service;

    public SpecialOperationController(SpecialOperationService service) {
        this.service = service;
    }

    @GetMapping("/minimum-name")
    public CityResponse minimumName() {
        return service.cityWithMinimumName();
    }

    @GetMapping("/government-greater/count")
    public CountResponse governmentGreater(@RequestParam Government value) {
        return new CountResponse(service.countGovernmentGreaterThan(value));
    }

    @GetMapping("/standard-of-living-greater")
    public List<CityResponse> standardOfLivingGreater(@RequestParam StandardOfLiving value) {
        return service.standardOfLivingGreaterThan(value);
    }

    @GetMapping("/distance/largest-area")
    public DistanceResponse distanceLargestArea() {
        return service.distanceToLargestArea();
    }

    @GetMapping("/distance/maximum-population")
    public DistanceResponse distanceMaximumPopulation() {
        return service.distanceToMaximumPopulation();
    }
}

