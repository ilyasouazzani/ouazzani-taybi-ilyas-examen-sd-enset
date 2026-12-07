package ma.enset.banque.beneficiary.projections;

import java.util.List;
import java.util.UUID;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import static ma.enset.banque.beneficiary.commands.BeneficiaryMessages.*;

@Component
@ProcessingGroup("beneficiaries")
public class BeneficiaryProjection {
    private final JdbcTemplate jdbc;

    public BeneficiaryProjection(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @EventHandler
    public void on(Created e) {
        jdbc.update("merge into beneficiaries (id, name, first_name, rib, person_type) key (id) values (?, ?, ?, ?, ?)",
                e.id(), e.name(), e.firstName(), e.rib(), e.personType().name());
    }

    public List<View> findAll() {
        return select(" order by name, id");
    }

    public List<View> findById(UUID id) {
        return select(" where id = ?", id);
    }

    private List<View> select(String clause, Object... parameters) {
        return jdbc.query("select id, name, first_name, rib, person_type from beneficiaries" + clause,
                (row, number) -> new View(row.getObject("id", UUID.class), row.getString("name"),
                        row.getString("first_name"), row.getString("rib"), PersonType.valueOf(row.getString("person_type"))), parameters);
    }

    public record View(UUID id, String name, String firstName, String rib, PersonType personType) {}
}
