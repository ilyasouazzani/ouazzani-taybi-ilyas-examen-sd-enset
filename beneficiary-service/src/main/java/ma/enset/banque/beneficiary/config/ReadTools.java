package ma.enset.banque.beneficiary.config;

import java.util.List;
import java.util.UUID;

import ma.enset.banque.beneficiary.projections.BeneficiaryProjection;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class ReadTools {
    @Bean
    ToolCallbackProvider beneficiaryTools(BeneficiaryProjection projection) {
        return MethodToolCallbackProvider.builder().toolObjects(new Consultation(projection)).build();
    }

    public record Consultation(BeneficiaryProjection projection) {
        @Tool(name = "lister_beneficiaires", description = "Consulte les beneficiaires de démonstration, sans RIB.")
        public List<BeneficiarySummary> list() {
            return projection.findAll().stream().map(v -> new BeneficiarySummary(v.id(), v.name(), v.firstName(), v.personType().name())).toList();
        }
    }

    public record BeneficiarySummary(UUID id, String name, String firstName, String personType) {}
}
