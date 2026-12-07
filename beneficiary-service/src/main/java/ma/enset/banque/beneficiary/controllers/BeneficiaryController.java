package ma.enset.banque.beneficiary.controllers;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import ma.enset.banque.beneficiary.projections.BeneficiaryProjection;
import ma.enset.banque.beneficiary.projections.BeneficiaryProjection.View;
import static ma.enset.banque.beneficiary.commands.BeneficiaryMessages.*;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

@RestController
@RequestMapping("/api/beneficiaires")
public class BeneficiaryController {
    private final CommandGateway commands;
    private final BeneficiaryProjection projection;

    public BeneficiaryController(CommandGateway commands, BeneficiaryProjection projection) {
        this.commands = commands;
        this.projection = projection;
    }

    @PostMapping
    public ResponseEntity<Map<String, UUID>> create(@Valid @RequestBody CreateRequest request) {
        UUID id = UUID.randomUUID();
        commands.sendAndWait(new Create(id, request.name(), request.firstName(), request.rib(), request.personType()));
        return ResponseEntity.created(URI.create("/api/beneficiaires/" + id)).body(Map.of("id", id));
    }

    @GetMapping
    public List<View> list() {
        return projection.findAll();
    }

    @GetMapping("/{id}")
    public View get(@PathVariable UUID id) {
        return projection.findById(id).stream().findFirst().orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND));
    }

    @ExceptionHandler(CommandExecutionException.class)
    public ResponseEntity<Map<String, String>> commandError(CommandExecutionException exception) {
        String message = exception.getDetails().filter(String.class::isInstance).map(String.class::cast)
                .orElseThrow(() -> exception);
        return ResponseEntity.status(UNPROCESSABLE_ENTITY).body(Map.of("message", message));
    }

    public record CreateRequest(
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Size(max = 120) String firstName,
            @NotBlank String rib,
            @NotNull PersonType personType) {}
}
