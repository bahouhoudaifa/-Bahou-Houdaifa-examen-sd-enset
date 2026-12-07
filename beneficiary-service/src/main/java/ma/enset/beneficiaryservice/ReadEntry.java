package ma.enset.beneficiaryservice;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import static ma.enset.beneficiaryservice.Domain.*;

@Entity
public class ReadEntry {
    @Id String id;
    String name;
    String firstName;
    String rib;
    @Enumerated(EnumType.STRING) PersonType type;


    protected ReadEntry() {}

    ReadEntry(Created event) {
        id = event.id();
        name = event.name();
        firstName = event.firstName();
        rib = event.rib();
        type = event.type();

    }

    public record View(String id, String name, String firstName, String rib, PersonType type) {}

    View view() {
        return new View(id, name, firstName, rib, type);
    }
}
