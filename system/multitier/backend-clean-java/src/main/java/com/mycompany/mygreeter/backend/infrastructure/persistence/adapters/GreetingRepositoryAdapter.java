package com.mycompany.mygreeter.backend.infrastructure.persistence.adapters;

import com.mycompany.mygreeter.backend.domain.entities.Greeting;
import com.mycompany.mygreeter.backend.domain.repositories.GreetingRepository;
import com.mycompany.mygreeter.backend.infrastructure.persistence.entities.GreetingJpaEntity;
import com.mycompany.mygreeter.backend.infrastructure.persistence.repositories.GreetingJpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public class GreetingRepositoryAdapter implements GreetingRepository {

    private final GreetingJpaRepository jpaRepository;

    public GreetingRepositoryAdapter(GreetingJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(Greeting greeting) {
        jpaRepository.save(new GreetingJpaEntity(
                greeting.userId().value(), greeting.userName().value(), greeting.greetedAt()));
    }
}
