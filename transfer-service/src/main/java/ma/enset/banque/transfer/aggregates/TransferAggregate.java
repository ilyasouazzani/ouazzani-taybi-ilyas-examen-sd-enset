package ma.enset.banque.transfer.aggregates;

import java.util.UUID;
import java.math.BigDecimal;

import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static ma.enset.banque.transfer.commands.TransferMessages.*;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class TransferAggregate {
    @AggregateIdentifier
    private UUID id;
    private State state;

    protected TransferAggregate() {}

    @CommandHandler
    public TransferAggregate(Create command) {
        if (command.amount().compareTo(BigDecimal.valueOf(100)) <= 0) {
            throw new CommandExecutionException("Montant invalide", null, "Le montant doit dépasser 100 DH.");
        }
        if (!hasFunds(command.debitRib(), command.amount())) {
            throw new CommandExecutionException("Solde insuffisant", null, "Solde du compte source insuffisant.");
        }
        apply(new Created(command.id(), command.beneficiaryId(), command.debitRib(), command.amount(),
                command.description(), command.createdAt(), command.type()));
    }

    private boolean hasFunds(String debitRib, BigDecimal amount) {
        // Le compte de démonstration se terminant par 2 dispose de 500 DH.
        BigDecimal balance = BigDecimal.valueOf(debitRib.endsWith("2") ? 500 : 5_000);
        return balance.compareTo(amount) >= 0;
    }

    @CommandHandler
    public void changeState(ChangeState command) {
        if (state != State.PENDING || command.target() == null || command.target() == State.PENDING) {
            throw new CommandExecutionException("Transition refusée", null,
                    "Seul un virement PENDING peut passer à un état final.");
        }
        apply(new StateChanged(id, command.target()));
    }

    @EventSourcingHandler
    public void on(Created event) {
        id = event.id();
        state = State.PENDING;
    }

    @EventSourcingHandler
    public void on(StateChanged event) {
        state = event.state();
    }
}
