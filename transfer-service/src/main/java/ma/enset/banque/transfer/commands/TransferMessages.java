package ma.enset.banque.transfer.commands;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public final class TransferMessages {
    private TransferMessages() {}

    public enum TransferType { NORMAL, INSTANTANE }

    public enum State { PENDING, EXECUTED, REJECTED, CANCELED }

    public record Create(@TargetAggregateIdentifier UUID id, UUID beneficiaryId, String debitRib, BigDecimal amount, String description, Instant createdAt, TransferType type) {}

    public record Created(UUID id, UUID beneficiaryId, String debitRib, BigDecimal amount, String description, Instant createdAt, TransferType type) {}

    public record ChangeState(@TargetAggregateIdentifier UUID id, State target) {}

    public record StateChanged(UUID id, State state) {}
}
