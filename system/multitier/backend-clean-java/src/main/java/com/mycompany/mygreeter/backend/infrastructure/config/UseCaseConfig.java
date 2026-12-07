package com.mycompany.mygreeter.backend.infrastructure.config;

import com.mycompany.mygreeter.backend.domain.gateways.UserDirectory;
import com.mycompany.mygreeter.backend.domain.repositories.GreetingRepository;
import com.mycompany.mygreeter.backend.usecases.UseCase;
import com.mycompany.mygreeter.backend.usecases.commands.greeting.GreetUser;
import com.mycompany.mygreeter.backend.usecases.commands.greeting.GreetUserRequest;
import com.mycompany.mygreeter.backend.usecases.commands.greeting.GreetUserResponse;
import com.mycompany.mygreeter.backend.usecases.decorators.LoggingUseCase;
import com.mycompany.mygreeter.backend.usecases.decorators.RefusalTranslatingUseCase;
import com.mycompany.mygreeter.backend.usecases.decorators.TransactionRunner;
import com.mycompany.mygreeter.backend.usecases.decorators.TransactionalUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Composition, written out rather than conjured by a convention. Every use case is wrapped in the
// same observed() pipeline, and the ones that write are additionally wrapped in transacted() -- so
// which use cases run in a transaction is a list you can read in one file instead of a hunt through
// annotations. No proxies and no mediator: the controller already knows which use case it wants.
@Configuration
public class UseCaseConfig {

    @Bean
    UseCase<GreetUserRequest, GreetUserResponse> greetUser(
            UserDirectory userDirectory, GreetingRepository greetingRepository,
            TransactionRunner transactionRunner) {
        return transacted("GreetUser", transactionRunner, new GreetUser(userDirectory, greetingRepository));
    }

    // Every use case gets the refusal translator, which is the point of putting it here: the
    // guarantee "a refusal always reaches the caller as an error" is made once, by construction.
    //
    // The order is not arbitrary. Translating sits INSIDE logging so the log sees one uniform thing
    // -- a Result -- for every outcome a caller can be given, and OUTSIDE the transaction so a
    // thrown refusal passes the transaction boundary, and rolls it back, while it is still an
    // exception.
    private static <Q, S> UseCase<Q, S> observed(String name, UseCase<Q, S> useCase) {
        return new LoggingUseCase<>(name, new RefusalTranslatingUseCase<>(useCase));
    }

    private static <Q, S> UseCase<Q, S> transacted(String name, TransactionRunner transactionRunner,
                                                   UseCase<Q, S> useCase) {
        return observed(name, new TransactionalUseCase<>(transactionRunner, useCase));
    }
}
