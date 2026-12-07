package com.mycompany.mygreeter.core.repositories;

import com.mycompany.mygreeter.core.entities.Greeting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GreetingRepository extends JpaRepository<Greeting, Long> {
}
