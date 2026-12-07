package ma.enset.banque.transfer.projections;

import java.util.List;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import static ma.enset.banque.transfer.commands.TransferMessages.*;

@Component
@ProcessingGroup("transfers")
public class TransferProjection {
    private final JdbcTemplate jdbc;

    public TransferProjection(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @EventHandler
    public void on(Created e) {
        jdbc.update("merge into transfers (id, beneficiary_id, debit_rib, amount, description, created_at, transfer_type, state) key (id) values (?, ?, ?, ?, ?, ?, ?, ?)",
                e.id(), e.beneficiaryId(), e.debitRib(), e.amount(), e.description(), OffsetDateTime.ofInstant(e.createdAt(), ZoneOffset.UTC), e.type().name(), State.PENDING.name());
    }

    @EventHandler
    public void on(StateChanged e) {
        jdbc.update("update transfers set state = ? where id = ?", e.state().name(), e.id());
    }

    public List<View> findAll() {
        return select(" order by created_at desc, id");
    }

    public List<View> findById(UUID id) {
        return select(" where id = ?", id);
    }

    private List<View> select(String clause, Object... parameters) {
        return jdbc.query("select id, beneficiary_id, debit_rib, amount, description, created_at, transfer_type, state from transfers" + clause,
                (row, number) -> new View(row.getObject("id", UUID.class), row.getObject("beneficiary_id", UUID.class),
                        row.getString("debit_rib"), row.getBigDecimal("amount"), row.getString("description"),
                        row.getObject("created_at", OffsetDateTime.class).toInstant(),
                        TransferType.valueOf(row.getString("transfer_type")), State.valueOf(row.getString("state"))), parameters);
    }

    public record View(UUID id, UUID beneficiaryId, String debitRib, BigDecimal amount, String description, Instant createdAt, TransferType type, State state) {}
}
