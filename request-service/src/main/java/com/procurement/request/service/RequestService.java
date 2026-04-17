package com.procurement.request.service;

import com.procurement.request.dto.CreateRequestDto;
import com.procurement.request.dto.OfferResponseDto;
import com.procurement.request.dto.OfferSpecDto;
import com.procurement.request.dto.RequestResponseDto;
import com.procurement.request.dto.SpecificationDto;
import com.procurement.request.entity.Offer;
import com.procurement.request.entity.Request;
import com.procurement.request.entity.RequestSpecification;
import com.procurement.request.entity.RequestStatus;
import com.procurement.request.entity.SpecOperator;
import com.procurement.request.exception.MatchingInProgressException;
import com.procurement.request.messaging.NatsPublisher;
import com.procurement.request.repository.OfferRepository;
import com.procurement.request.repository.RequestRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RequestService {

    private static final String REQUEST_CREATED_SUBJECT = "procurement.request.created";

    private final RequestRepository requestRepository;
    private final OfferRepository offerRepository;
    private final NatsPublisher natsPublisher;

    public RequestService(
            RequestRepository requestRepository,
            OfferRepository offerRepository,
            NatsPublisher natsPublisher) {
        this.requestRepository = requestRepository;
        this.offerRepository = offerRepository;
        this.natsPublisher = natsPublisher;
    }

    @Transactional
    public RequestResponseDto createRequest(CreateRequestDto dto) {
        Request request = new Request();
        request.setTitle(dto.getTitle());
        request.setCategory(dto.getCategory());
        request.setMaxPrice(dto.getMaxPrice());
        request.setStatus(RequestStatus.PENDING);
        request.setCreatedAt(LocalDateTime.now());

        List<RequestSpecification> specs = dto.getSpecifications().stream()
                .map(specificationDto -> toRequestSpecification(request, specificationDto))
                .toList();
        request.getSpecifications().clear();
        request.getSpecifications().addAll(specs);

        Request savedRequest = requestRepository.save(request);
        publishRequestCreatedEvent(savedRequest);
        return toRequestResponseDto(savedRequest);
    }

    @Transactional(readOnly = true)
    public List<RequestResponseDto> getRequests() {
        return requestRepository.findAll().stream()
                .map(this::toRequestResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public RequestResponseDto getRequest(Long id) {
        Request request = requestRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Request not found: " + id));
        return toRequestResponseDto(request);
    }

    @Transactional(readOnly = true)
    public List<OfferResponseDto> getOffers(Long id) {
        if (!requestRepository.existsById(id)) {
            throw new EntityNotFoundException("Request not found: " + id);
        }
        return offerRepository.findAllByRequestId(id).stream()
                .map(this::toOfferResponseDto)
                .toList();
    }

    @Transactional
    public RequestResponseDto startMatching(Long requestId) {
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("Request not found: " + requestId));
        if (request.getStatus() == RequestStatus.MATCHING) {
            throw new MatchingInProgressException("Matching already in progress");
        }
        request.setStatus(RequestStatus.MATCHING);
        requestRepository.save(request);
        publishRequestCreatedEvent(request);
        return toRequestResponseDto(request);
    }

    @Transactional(readOnly = true)
    public String getRequestStatus(Long id) {
        Request request = requestRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Request not found: " + id));
        return request.getStatus().name();
    }

    @Transactional
    public boolean completeMatching(Long requestId) {
        return requestRepository.findById(requestId).map(request -> {
            request.setStatus(RequestStatus.MATCHED);
            requestRepository.save(request);
            return true;
        }).orElse(false);
    }

    private void publishRequestCreatedEvent(Request request) {
        List<RequestCreatedSpecificationEvent> specs = request.getSpecifications().stream()
                .map(spec -> new RequestCreatedSpecificationEvent(
                        spec.getName(), spec.getOperator().getDbValue(), spec.getValue()))
                .toList();
        RequestCreatedEvent payload = new RequestCreatedEvent(
                request.getId(),
                request.getTitle(),
                request.getCategory(),
                request.getMaxPrice(),
                specs);
        natsPublisher.publish(REQUEST_CREATED_SUBJECT, payload);
    }

    private RequestSpecification toRequestSpecification(Request request, SpecificationDto specificationDto) {
        RequestSpecification spec = new RequestSpecification();
        spec.setRequest(request);
        spec.setName(specificationDto.getName());
        spec.setOperator(SpecOperator.fromDbValue(specificationDto.getOperator()));
        spec.setValue(specificationDto.getValue());
        return spec;
    }

    private RequestResponseDto toRequestResponseDto(Request request) {
        List<SpecificationDto> specs = request.getSpecifications().stream()
                .map(spec -> new SpecificationDto(spec.getName(), spec.getOperator().getDbValue(), spec.getValue()))
                .toList();
        return new RequestResponseDto(
                request.getId(),
                request.getTitle(),
                request.getCategory(),
                request.getStatus().name(),
                request.getMaxPrice(),
                request.getCreatedAt(),
                specs);
    }

    private OfferResponseDto toOfferResponseDto(Offer offer) {
        List<OfferSpecDto> specs = offer.getSpecifications().stream()
                .map(spec -> new OfferSpecDto(spec.getName(), spec.getValue()))
                .toList();
        return new OfferResponseDto(
                offer.getId(),
                offer.getSupplierName(),
                offer.getProductName(),
                offer.getPrice(),
                specs);
    }

    private record RequestCreatedEvent(
            Long requestId,
            String title,
            String category,
            java.math.BigDecimal maxPrice,
            List<RequestCreatedSpecificationEvent> specifications) {}

    private record RequestCreatedSpecificationEvent(String name, String operator, String value) {}
}
