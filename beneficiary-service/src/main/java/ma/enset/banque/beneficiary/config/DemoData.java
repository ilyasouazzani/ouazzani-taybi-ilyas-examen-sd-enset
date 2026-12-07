package ma.enset.banque.beneficiary.config;

import java.util.List;
import java.util.UUID;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static ma.enset.banque.beneficiary.commands.BeneficiaryMessages.*;

@Configuration
public class DemoData {
    @Bean
    ApplicationRunner seedBeneficiaryData(CommandGateway commands, EventStore events) {
        return args -> {
            for (Create command : List.of(
                    new Create(UUID.fromString("00000000-0000-4000-8000-000000000001"),
                            "Amrani", "Nadia", "123456789012345678901231", PersonType.PHYSIQUE),
                    new Create(UUID.fromString("00000000-0000-4000-8000-000000000002"),
                            "Atlas Conseil", "Société", "123456789012345678901232", PersonType.MORALE))) {
                if (!events.readEvents(command.id().toString()).hasNext()) {
                    commands.sendAndWait(command);
                }
            }
        };
    }
}
