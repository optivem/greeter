package com.mycompany.mygreeter.backend.domain.repositories;

import com.mycompany.mygreeter.backend.domain.entities.Greeting;

public interface GreetingRepository {

    void save(Greeting greeting);
}
