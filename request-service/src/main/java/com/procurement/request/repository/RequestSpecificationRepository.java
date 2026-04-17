package com.procurement.request.repository;

import com.procurement.request.entity.RequestSpecification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequestSpecificationRepository extends JpaRepository<RequestSpecification, Long> {
}
