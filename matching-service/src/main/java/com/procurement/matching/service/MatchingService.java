package com.procurement.matching.service;

import com.procurement.matching.dto.ExternalApiRequestDto;
import com.procurement.matching.dto.ExternalOfferDto;
import com.procurement.matching.dto.MatchResultDto;
import com.procurement.matching.dto.OfferSpecificationDto;
import com.procurement.matching.dto.RequestEventDto;
import com.procurement.matching.dto.RequestSpecificationDto;
import com.procurement.matching.entity.Offer;
import com.procurement.matching.entity.OfferSpecification;
import com.procurement.matching.messaging.NatsPublisher;
import com.procurement.matching.repository.OfferRepository;
import com.procurement.matching.repository.OfferSpecificationRepository;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MatchingService {

    private static final String MATCHED_SUBJECT = "procurement.request.matched";

    private final ExternalApiEmulator externalApiEmulator;
    private final OfferRepository offerRepository;
    private final OfferSpecificationRepository offerSpecificationRepository;
    private final NatsPublisher natsPublisher;

    public MatchingService(
            ExternalApiEmulator externalApiEmulator,
            OfferRepository offerRepository,
            OfferSpecificationRepository offerSpecificationRepository,
            NatsPublisher natsPublisher) {
        this.externalApiEmulator = externalApiEmulator;
        this.offerRepository = offerRepository;
        this.offerSpecificationRepository = offerSpecificationRepository;
        this.natsPublisher = natsPublisher;
    }

    @Transactional
    public void processRequest(RequestEventDto event) {
        offerRepository.deleteByRequestId(event.requestId());

        ExternalApiRequestDto apiRequest =
                new ExternalApiRequestDto(event.requestId(), event.category(), event.maxPrice(), event.specifications());

        List<ExternalOfferDto> matchedOffers = externalApiEmulator.fetchOffers(apiRequest).stream()
                .filter(offer -> Objects.equals(offer.category(), event.category()))
                .filter(offer -> offer.price() != null
                        && event.maxPrice() != null
                        && offer.price().compareTo(event.maxPrice()) <= 0)
                .filter(offer -> matchesAllSpecifications(offer, event.specifications()))
                .toList();

        int savedOffers = 0;
        for (ExternalOfferDto matchedOffer : matchedOffers) {
            saveOffer(event.requestId(), matchedOffer);
            savedOffers++;
        }

        MatchResultDto matchResult = new MatchResultDto(event.requestId(), savedOffers, Instant.now().toString());
        natsPublisher.publish(MATCHED_SUBJECT, matchResult);
    }

    private void saveOffer(Long requestId, ExternalOfferDto externalOffer) {
        Offer offer = new Offer();
        offer.setRequestId(requestId);
        offer.setSupplierName(externalOffer.supplierName());
        offer.setProductName(externalOffer.productName());
        offer.setPrice(externalOffer.price());
        Offer savedOffer = offerRepository.save(offer);

        List<OfferSpecification> offerSpecs = safeList(externalOffer.specifications()).stream()
                .map(spec -> toOfferSpecification(savedOffer, spec))
                .toList();
        offerSpecificationRepository.saveAll(offerSpecs);
    }

    private OfferSpecification toOfferSpecification(Offer offer, OfferSpecificationDto specDto) {
        OfferSpecification spec = new OfferSpecification();
        spec.setOffer(offer);
        spec.setName(specDto.name());
        spec.setValue(specDto.value());
        return spec;
    }

    private boolean matchesAllSpecifications(ExternalOfferDto offer, List<RequestSpecificationDto> requestSpecs) {
        List<OfferSpecificationDto> offerSpecs = safeList(offer.specifications());
        for (RequestSpecificationDto requestSpec : safeList(requestSpecs)) {
            if (requestSpec == null || requestSpec.name() == null) {
                return false;
            }
            OfferSpecificationDto offerSpec = offerSpecs.stream()
                    .filter(spec -> spec.name() != null && spec.name().equalsIgnoreCase(requestSpec.name()))
                    .findFirst()
                    .orElse(null);
            if (offerSpec == null || !applyOperator(requestSpec.operator(), offerSpec.value(), requestSpec.value())) {
                return false;
            }
        }
        return true;
    }

    private boolean applyOperator(String operator, String offerValue, String requestValue) {
        if (operator == null || offerValue == null || requestValue == null) {
            return false;
        }

        String normalizedOperator = operator.trim().toLowerCase(Locale.ROOT);
        try {
            switch (normalizedOperator) {
                case ">=":
                    return Double.parseDouble(offerValue) >= Double.parseDouble(requestValue);
                case "<=":
                    return Double.parseDouble(offerValue) <= Double.parseDouble(requestValue);
                case "=":
                    try {
                        return Double.parseDouble(offerValue) == Double.parseDouble(requestValue);
                    } catch (NumberFormatException e) {
                        return offerValue.equalsIgnoreCase(requestValue);
                    }
                default:
                    return false;
            }
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private <T> List<T> safeList(List<T> items) {
        return items == null ? List.of() : items;
    }
}
