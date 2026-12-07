package ma.enset.transferservice;

import java.math.BigDecimal;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;
import static ma.enset.transferservice.Domain.*;

@Aggregate
public class LedgerAggregate {
    @AggregateIdentifier private String id;
    private Status status;

    protected LedgerAggregate() {}

    @CommandHandler
    public LedgerAggregate(Create command) {
        Input input = command.input();
        if (blank(input.beneficiaryId()) || blank(input.sourceRib()) || input.date() == null || input.type() == null)
            throw new IllegalArgumentException("Bénéficiaire, compte, date et type obligatoires");
        if (input.amount() == null || input.amount().compareTo(new BigDecimal("100")) <= 0)
            throw new IllegalArgumentException("Montant strictement supérieur à 100 DH");
        if (!hasBalance(input.amount())) throw new IllegalArgumentException("Solde insuffisant");
        apply(new Created(command.id(), input.beneficiaryId(), input.sourceRib(), input.amount(), input.description(), input.date(), input.type()));
    }

    @EventSourcingHandler
    public void on(Created event) {
        id = event.id();
        status = Status.PENDING;
    }

    @CommandHandler
    public void handle(Update command) {
        if (status != Status.PENDING || command.status() == null || command.status() == Status.PENDING)
            throw new IllegalStateException("Transition interdite");
        apply(new Updated(id, command.status()));
    }

    @EventSourcingHandler
    public void on(Updated event) {
        status = event.status();
    }

    private static boolean hasBalance(BigDecimal amount) {
        return amount.compareTo(new BigDecimal("10000")) <= 0;
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
