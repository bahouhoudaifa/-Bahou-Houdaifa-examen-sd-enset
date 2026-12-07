package ma.enset.beneficiaryservice;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;
import static ma.enset.beneficiaryservice.Domain.*;

class LedgerAggregateTest {
    private final AggregateTestFixture<LedgerAggregate> fixture = new AggregateTestFixture<>(LedgerAggregate.class);

    @Test void acceptsValidRib() {
        String rib = "123456789012345678901234";
        fixture.givenNoPriorActivity().when(new Create("b1", new Input("Bahou", "Houdaifa", rib, PersonType.PHYSICAL)))
            .expectSuccessfulHandlerExecution().expectEvents(new Created("b1", "Bahou", "Houdaifa", rib, PersonType.PHYSICAL));
    }

    @Test void rejectsShortRib() {
        fixture.givenNoPriorActivity().when(new Create("b1", new Input("Nom", "Prénom", "123", PersonType.PHYSICAL)))
            .expectException(IllegalArgumentException.class).expectNoEvents();
    }
}
