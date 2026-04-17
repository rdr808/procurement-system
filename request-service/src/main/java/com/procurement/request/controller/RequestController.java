package com.procurement.request.controller;

import com.procurement.request.dto.CreateRequestDto;
import com.procurement.request.dto.OfferResponseDto;
import com.procurement.request.dto.RequestResponseDto;
import com.procurement.request.dto.RequestStatusDto;
import com.procurement.request.service.RequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/requests")
@Tag(name = "Requests")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create procurement request")
    public RequestResponseDto createRequest(@Valid @RequestBody CreateRequestDto requestDto) {
        return requestService.createRequest(requestDto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get request by id")
    public RequestResponseDto getRequest(@PathVariable Long id) {
        return requestService.getRequest(id);
    }

    @GetMapping
    @Operation(summary = "Get all requests")
    public List<RequestResponseDto> getRequests() {
        return requestService.getRequests();
    }

    @GetMapping("/{id}/status")
    @Operation(summary = "Get request matching status")
    public RequestStatusDto getRequestStatus(@PathVariable Long id) {
        return new RequestStatusDto(requestService.getRequestStatus(id));
    }

    @GetMapping("/{id}/offers")
    @Operation(summary = "Get matched offers for request")
    public List<OfferResponseDto> getOffers(@PathVariable Long id) {
        return requestService.getOffers(id);
    }

    @PostMapping("/{id}/match")
    @Operation(summary = "Start request matching process")
    public RequestResponseDto matchRequest(@PathVariable Long id) {
        return requestService.startMatching(id);
    }
}
