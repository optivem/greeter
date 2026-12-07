package com.mycompany.mygreeter.backend.infrastructure.persistence.repositories;

import com.mycompany.mygreeter.backend.infrastructure.persistence.entities.GreetingJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GreetingJpaRepository extends JpaRepository<GreetingJpaEntity, Long> {
}
