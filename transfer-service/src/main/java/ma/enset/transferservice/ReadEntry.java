package ma.enset.transferservice;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import static ma.enset.transferservice.Domain.*;

@Entity
public class ReadEntry {
    @Id String id;
    String beneficiaryId;
    String sourceRib;
    BigDecimal amount;
    String description;
    LocalDate date;
    @Enumerated(EnumType.STRING) TransferType type;
    @Enumerated(EnumType.STRING) Status status;

    protected ReadEntry() {}

    ReadEntry(Created event) {
        id = event.id();
        beneficiaryId = event.beneficiaryId();
        sourceRib = event.sourceRib();
        amount = event.amount();
        description = event.description();
        date = event.date();
        type = event.type();
        status = Status.PENDING;
    }

    public record View(String id, String beneficiaryId, String sourceRib, BigDecimal amount, String description, LocalDate date, TransferType type, Status status) {}

    View view() {
        return new View(id, beneficiaryId, sourceRib, amount, description, date, type, status);
    }
}
