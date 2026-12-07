package ma.enset.transferservice;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;
import static ma.enset.transferservice.Domain.*;

interface ReadRepository extends JpaRepository<ReadEntry, String> {}

@Component
@ProcessingGroup("transfer-projection")
public class Projection {
    private final ReadRepository repository;

    Projection(ReadRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(Created event) {
        if (!repository.existsById(event.id())) repository.save(new ReadEntry(event));
    }

    @EventHandler
    public void on(Updated event) {
        ReadEntry entry = repository.findById(event.id()).orElseThrow();
        entry.status = event.status();
        repository.save(entry);
    }
}
