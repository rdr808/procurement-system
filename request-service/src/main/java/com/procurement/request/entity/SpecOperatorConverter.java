package com.procurement.request.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class SpecOperatorConverter implements AttributeConverter<SpecOperator, String> {

    @Override
    public String convertToDatabaseColumn(SpecOperator attribute) {
        return attribute == null ? null : attribute.getDbValue();
    }

    @Override
    public SpecOperator convertToEntityAttribute(String dbData) {
        return dbData == null ? null : SpecOperator.fromDbValue(dbData);
    }
}
