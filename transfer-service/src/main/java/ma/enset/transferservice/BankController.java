package ma.enset.transferservice;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import static ma.enset.transferservice.Domain.*;

@RestController
@RequestMapping("/api/transfers")
public class BankController {
    private final CommandGateway commands;
    private final ReadRepository repository;

    BankController(CommandGateway commands, ReadRepository repository) {
        this.commands = commands;
        this.repository = repository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, String> create(@RequestBody Input input) {
        String id = UUID.randomUUID().toString();
        execute(new Create(id, input));
        return Map.of("id", id);
    }

    @GetMapping
    public List<ReadEntry.View> list() {
        return repository.findAll().stream().map(ReadEntry::view).toList();
    }

    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void update(@PathVariable String id, @RequestBody UpdateInput input) {
        execute(new Update(id, input.status()));
    }

    private void execute(Object command) {
        try {
            commands.sendAndWait(command);
        } catch (org.axonframework.commandhandling.CommandExecutionException ex) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), ex);
        }
    }
}
