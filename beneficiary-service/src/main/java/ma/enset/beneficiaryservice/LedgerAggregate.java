package ma.enset.beneficiaryservice;

import java.math.BigDecimal;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;
import static ma.enset.beneficiaryservice.Domain.*;

@Aggregate
public class LedgerAggregate {
    @AggregateIdentifier private String id;


    protected LedgerAggregate() {}

    @CommandHandler
    public LedgerAggregate(Create command) {
        Input input = command.input();
        if (blank(input.name()) || blank(input.firstName()) || input.type() == null)
            throw new IllegalArgumentException("Nom, prénom et type obligatoires");
        if (!validRib(input.rib())) throw new IllegalArgumentException("RIB invalide");
        apply(new Created(command.id(), input.name(), input.firstName(), input.rib(), input.type()));
    }

    @EventSourcingHandler
    public void on(Created event) {
        id = event.id();

    }

    private static boolean validRib(String rib) {
        return rib != null && rib.matches("[0-9]{24}");
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
