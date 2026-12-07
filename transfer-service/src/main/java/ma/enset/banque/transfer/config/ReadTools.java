package ma.enset.banque.transfer.config;

import java.util.List;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;

import ma.enset.banque.transfer.projections.TransferProjection;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class ReadTools {
    @Bean
    ToolCallbackProvider transferTools(TransferProjection projection) {
        return MethodToolCallbackProvider.builder().toolObjects(new Consultation(projection)).build();
    }

    public record Consultation(TransferProjection projection) {
        @Tool(name = "lister_virements", description = "Consulte les virements de démonstration, sans RIB.")
        public List<TransferSummary> list() {
            return projection.findAll().stream().map(v -> new TransferSummary(v.id(), v.beneficiaryId(), v.amount(), v.createdAt(), v.type().name(), v.state().name())).toList();
        }
    }

    public record TransferSummary(UUID id, UUID beneficiaryId, BigDecimal amount, Instant createdAt, String type, String state) {}
}
