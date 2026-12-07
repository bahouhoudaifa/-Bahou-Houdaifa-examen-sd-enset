package ma.enset.beneficiaryservice;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public final class Domain {
    private Domain() {}
    public enum PersonType { PHYSICAL, LEGAL }
    public record Input(String name, String firstName, String rib, PersonType type) {}
    public record Create(@TargetAggregateIdentifier String id, Input input) {}
    public record Created(String id, String name, String firstName, String rib, PersonType type) {}

}
