package ma.enset.banque.transfer.config;

import java.util.List;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static ma.enset.banque.transfer.commands.TransferMessages.*;

@Configuration
public class DemoData {
    @Bean
    ApplicationRunner seedTransferData(CommandGateway commands, EventStore events) {
        return args -> {
            for (Create command : List.of(
                    new Create(UUID.fromString("00000000-0000-4000-9000-000000000001"),
                            UUID.fromString("00000000-0000-4000-8000-000000000001"), "123456789012345678901241",
                            BigDecimal.valueOf(250), "Remboursement", Instant.parse("2026-12-01T09:00:00Z"), TransferType.NORMAL),
                    new Create(UUID.fromString("00000000-0000-4000-9000-000000000002"),
                            UUID.fromString("00000000-0000-4000-8000-000000000002"), "123456789012345678901242",
                            BigDecimal.valueOf(450), "Facture", Instant.parse("2026-12-02T09:00:00Z"), TransferType.INSTANTANE))) {
                if (!events.readEvents(command.id().toString()).hasNext()) {
                    commands.sendAndWait(command);
                }
            }
        };
    }
}
