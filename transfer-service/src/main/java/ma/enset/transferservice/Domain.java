package ma.enset.transferservice;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public final class Domain {
    private Domain() {}
    public enum TransferType { NORMAL, INSTANT }
    public enum Status { PENDING, EXECUTED, REJECTED, CANCELED }
    public record Input(String beneficiaryId, String sourceRib, BigDecimal amount, String description, LocalDate date, TransferType type) {}
    public record Create(@TargetAggregateIdentifier String id, Input input) {}
    public record Created(String id, String beneficiaryId, String sourceRib, BigDecimal amount, String description, LocalDate date, TransferType type) {}
    public record Update(@TargetAggregateIdentifier String id, Status status) {}
    public record Updated(String id, Status status) {}
    public record UpdateInput(Status status) {}
}
