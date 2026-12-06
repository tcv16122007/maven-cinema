package com.asm.maven_cinema.repository;

import com.asm.maven_cinema.entity.SupportRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportRequestRepository extends JpaRepository<SupportRequest, Long> {
}