package com.mycompany.mygreeter.backend.core.repositories;

import com.mycompany.mygreeter.backend.core.entities.Greeting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GreetingRepository extends JpaRepository<Greeting, Long> {
}
