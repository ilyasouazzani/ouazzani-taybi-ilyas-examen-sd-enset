package ma.enset.banque.beneficiary.commands;

import java.util.UUID;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public final class BeneficiaryMessages {
    private BeneficiaryMessages() {}

    public enum PersonType { PHYSIQUE, MORALE }

    public record Create(@TargetAggregateIdentifier UUID id, String name, String firstName, String rib, PersonType personType) {}

    public record Created(UUID id, String name, String firstName, String rib, PersonType personType) {}
}
