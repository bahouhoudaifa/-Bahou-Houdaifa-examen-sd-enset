package ma.enset.transferservice;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;
import static ma.enset.transferservice.Domain.*;

class LedgerAggregateTest {
    private final AggregateTestFixture<LedgerAggregate> fixture = new AggregateTestFixture<>(LedgerAggregate.class);

    private static final LocalDate DATE = LocalDate.of(2026, 12, 7);
    private final Created created = new Created("t1", "b1", "rib", new BigDecimal("101"), "Test", DATE, TransferType.NORMAL);

    @Test void acceptsValidTransfer() {
        fixture.givenNoPriorActivity().when(new Create("t1", input("101")))
            .expectSuccessfulHandlerExecution().expectEvents(created);
    }

    @Test void rejectsThreshold() {
        fixture.givenNoPriorActivity().when(new Create("t1", input("100")))
            .expectException(IllegalArgumentException.class).expectNoEvents();
    }

    @Test void rejectsInsufficientBalance() {
        fixture.givenNoPriorActivity().when(new Create("t1", input("10001")))
            .expectException(IllegalArgumentException.class).expectNoEvents();
    }

    @Test void executesPendingTransfer() {
        fixture.given(created).when(new Update("t1", Status.EXECUTED))
            .expectSuccessfulHandlerExecution().expectEvents(new Updated("t1", Status.EXECUTED));
    }

    @Test void rejectsTransitionFromTerminalState() {
        fixture.given(created, new Updated("t1", Status.EXECUTED)).when(new Update("t1", Status.CANCELED))
            .expectException(IllegalStateException.class).expectNoEvents();
    }

    private Input input(String amount) {
        return new Input("b1", "rib", new BigDecimal(amount), "Test", DATE, TransferType.NORMAL);
    }
}
