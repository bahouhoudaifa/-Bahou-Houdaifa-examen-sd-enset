package ma.enset.beneficiaryservice;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class McpController {
    private static final String TOOL = "list_beneficiaries";
    private final ReadRepository repository;
    private final ObjectMapper mapper;

    McpController(ReadRepository repository, ObjectMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @PostMapping("/mcp")
    public ResponseEntity<?> handle(@RequestBody JsonNode request) throws Exception {
        if (!request.has("id")) return ResponseEntity.accepted().build();
        JsonNode id = request.get("id");
        return switch (request.path("method").asText()) {
            case "initialize" -> result(id, Map.of("protocolVersion", "2025-06-18",
                "serverInfo", Map.of("name", "beneficiary-service", "version", "1.0"),
                "capabilities", Map.of("tools", Map.of())));
            case "ping" -> result(id, Map.of());
            case "tools/list" -> result(id, Map.of("tools", List.of(Map.of(
                "name", TOOL, "description", "Consulter les bénéficiaires",
                "inputSchema", Map.of("type", "object", "properties", Map.of()),
                "annotations", Map.of("readOnlyHint", true)))));
            case "tools/call" -> TOOL.equals(request.path("params").path("name").asText())
                ? result(id, Map.of("content", List.of(Map.of("type", "text", "text",
                    mapper.writeValueAsString(repository.findAll().stream().map(ReadEntry::view).toList())))))
                : error(id, -32602, "Outil inconnu");
            default -> error(id, -32601, "Méthode inconnue");
        };
    }

    private ResponseEntity<?> result(JsonNode id, Object payload) {
        return ResponseEntity.ok(Map.of("jsonrpc", "2.0", "id", id, "result", payload));
    }

    private ResponseEntity<?> error(JsonNode id, int code, String message) {
        return ResponseEntity.ok(Map.of("jsonrpc", "2.0", "id", id, "error", Map.of("code", code, "message", message)));
    }
}
