package ru.itmo.citysystem.controller;

import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.itmo.citysystem.dto.CityChangeEvent;
import ru.itmo.citysystem.dto.ImportOperationResponse;
import ru.itmo.citysystem.dto.PageResponse;
import ru.itmo.citysystem.security.SecurityUtils;
import ru.itmo.citysystem.service.ImportService;

@RestController
@RequestMapping("/api/imports")
public class ImportController {
    private final ImportService importService;
    private final SimpMessagingTemplate messagingTemplate;

    public ImportController(ImportService importService, SimpMessagingTemplate messagingTemplate) {
        this.importService = importService;
        this.messagingTemplate = messagingTemplate;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ImportOperationResponse importCities(@RequestParam("file") MultipartFile file) {
        ImportOperationResponse response = importService.importCities(file, SecurityUtils.currentUser());
        messagingTemplate.convertAndSend("/topic/cities", new CityChangeEvent("IMPORTED", null));
        return response;
    }

    @GetMapping
    public PageResponse<ImportOperationResponse> history(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return importService.history(SecurityUtils.currentUser(), page, size);
    }
}
