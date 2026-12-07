package ma.enset.banque.beneficiary.aggregates;

import java.util.UUID;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static ma.enset.banque.beneficiary.commands.BeneficiaryMessages.*;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class BeneficiaryAggregate {
    @AggregateIdentifier
    private UUID id;

    protected BeneficiaryAggregate() {}

    @CommandHandler
    public BeneficiaryAggregate(Create command) {
        if (!isRibValid(command.rib())) {
            throw new CommandExecutionException("RIB invalide", null, "Le RIB doit contenir 24 chiffres.");
        }
        apply(new Created(command.id(), command.name(), command.firstName(), command.rib(), command.personType()));
    }

    private boolean isRibValid(String rib) {
        return rib != null && rib.matches("[0-9]{24}");
    }

    @EventSourcingHandler
    public void on(Created event) {
        id = event.id();
    }
}
