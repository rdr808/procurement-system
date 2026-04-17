package com.procurement.matching.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.procurement.matching.dto.ExternalApiRequestDto;
import com.procurement.matching.dto.ExternalOfferDto;
import com.procurement.matching.dto.OfferSpecificationDto;
import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ExternalApiEmulator {

    private static final Logger log = LoggerFactory.getLogger(ExternalApiEmulator.class);

    private final ObjectMapper objectMapper;

    public ExternalApiEmulator(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<ExternalOfferDto> fetchOffers(ExternalApiRequestDto request) {
        try {
            String requestJson = objectMapper.writeValueAsString(request);
            log.info("External API request: {}", requestJson);

            List<ExternalOfferDto> offers = List.of(
                    new ExternalOfferDto(
                            "TechSupplier",
                            "Lenovo ThinkBook",
                            "Ноутбук",
                            BigDecimal.valueOf(340000),
                            List.of(
                                    new OfferSpecificationDto("RAM", "16"),
                                    new OfferSpecificationDto("Storage", "512"),
                                    new OfferSpecificationDto("OS", "Windows"))),
                    new ExternalOfferDto(
                            "OfficeMarket",
                            "HP ProBook",
                            "Ноутбук",
                            BigDecimal.valueOf(355000),
                            List.of(
                                    new OfferSpecificationDto("RAM", "8"),
                                    new OfferSpecificationDto("Storage", "256"),
                                    new OfferSpecificationDto("OS", "Windows"))),
                    new ExternalOfferDto(
                            "DigiStore",
                            "Dell Latitude",
                            "Ноутбук",
                            BigDecimal.valueOf(320000),
                            List.of(
                                    new OfferSpecificationDto("RAM", "16"),
                                    new OfferSpecificationDto("Storage", "256"),
                                    new OfferSpecificationDto("OS", "Windows"))),
                    new ExternalOfferDto(
                            "ScreenPro",
                            "LG 27UK850",
                            "Монитор",
                            BigDecimal.valueOf(180000),
                            List.of(
                                    new OfferSpecificationDto("Resolution", "4K"),
                                    new OfferSpecificationDto("Size", "27"),
                                    new OfferSpecificationDto("Panel", "IPS"))),
                    new ExternalOfferDto(
                            "ServerHub",
                            "Dell PowerEdge",
                            "Сервер",
                            BigDecimal.valueOf(1200000),
                            List.of(
                                    new OfferSpecificationDto("RAM", "64"),
                                    new OfferSpecificationDto("Storage", "2048"),
                                    new OfferSpecificationDto("OS", "Linux"))));

            String responseJson = objectMapper.writeValueAsString(offers);
            log.info("External API response: {}", responseJson);
            return offers;
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize external API request/response", e);
        }
    }
}
