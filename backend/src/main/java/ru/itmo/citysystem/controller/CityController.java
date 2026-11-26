package ru.itmo.citysystem.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.itmo.citysystem.domain.Climate;
import ru.itmo.citysystem.domain.Government;
import ru.itmo.citysystem.domain.StandardOfLiving;
import ru.itmo.citysystem.dto.CityChangeEvent;
import ru.itmo.citysystem.dto.CityRequest;
import ru.itmo.citysystem.dto.CityResponse;
import ru.itmo.citysystem.dto.PageResponse;
import ru.itmo.citysystem.service.CityService;

@RestController
@RequestMapping("/api/cities")
public class CityController {
    private final CityService cityService;
    private final SimpMessagingTemplate messagingTemplate;

    public CityController(CityService cityService, SimpMessagingTemplate messagingTemplate) {
        this.cityService = cityService;
        this.messagingTemplate = messagingTemplate;
    }

    @GetMapping
    public PageResponse<CityResponse> all(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "ASC") Sort.Direction direction,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Climate climate,
            @RequestParam(required = false) Government government,
            @RequestParam(required = false) StandardOfLiving standardOfLiving,
            @RequestParam(required = false) String governorName) {
        return cityService.findAll(page, size, sort, direction, name, climate, government,
                standardOfLiving, governorName);
    }

    @GetMapping("/{id}")
    public CityResponse one(@PathVariable Integer id) {
        return cityService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CityResponse create(@Valid @RequestBody CityRequest request) {
        CityResponse response = cityService.create(request);
        publish("CREATED", response.id());
        return response;
    }

    @PutMapping("/{id}")
    public CityResponse update(@PathVariable Integer id, @Valid @RequestBody CityRequest request) {
        CityResponse response = cityService.update(id, request);
        publish("UPDATED", id);
        return response;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        cityService.delete(id);
        publish("DELETED", id);
    }

    private void publish(String type, Integer id) {
        messagingTemplate.convertAndSend("/topic/cities", new CityChangeEvent(type, id));
    }
}

