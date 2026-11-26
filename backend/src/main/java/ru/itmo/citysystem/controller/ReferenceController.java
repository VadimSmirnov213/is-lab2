package ru.itmo.citysystem.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.citysystem.dto.CoordinateInput;
import ru.itmo.citysystem.dto.CoordinateResponse;
import ru.itmo.citysystem.dto.HumanInput;
import ru.itmo.citysystem.dto.HumanResponse;
import ru.itmo.citysystem.service.ReferenceService;

@RestController
@RequestMapping("/api/references")
public class ReferenceController {
    private final ReferenceService service;

    public ReferenceController(ReferenceService service) {
        this.service = service;
    }

    @GetMapping("/coordinates")
    public List<CoordinateResponse> coordinates() {
        return service.coordinates();
    }

    @PostMapping("/coordinates")
    @ResponseStatus(HttpStatus.CREATED)
    public CoordinateResponse createCoordinates(@Valid @RequestBody CoordinateInput input) {
        return service.createCoordinates(input);
    }

    @DeleteMapping("/coordinates/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCoordinates(@PathVariable Integer id) {
        service.deleteCoordinates(id);
    }

    @GetMapping("/humans")
    public List<HumanResponse> humans() {
        return service.humans();
    }

    @PostMapping("/humans")
    @ResponseStatus(HttpStatus.CREATED)
    public HumanResponse createHuman(@Valid @RequestBody HumanInput input) {
        return service.createHuman(input);
    }

    @DeleteMapping("/humans/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHuman(@PathVariable Integer id) {
        service.deleteHuman(id);
    }
}

