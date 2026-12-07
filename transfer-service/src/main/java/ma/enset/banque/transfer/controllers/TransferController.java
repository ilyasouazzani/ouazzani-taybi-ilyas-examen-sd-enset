package ma.enset.banque.transfer.controllers;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import ma.enset.banque.transfer.projections.TransferProjection;
import ma.enset.banque.transfer.projections.TransferProjection.View;
import static ma.enset.banque.transfer.commands.TransferMessages.*;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

@RestController
@RequestMapping("/api/virements")
public class TransferController {
    private final CommandGateway commands;
    private final TransferProjection projection;

    public TransferController(CommandGateway commands, TransferProjection projection) {
        this.commands = commands;
        this.projection = projection;
    }

    @PostMapping
    public ResponseEntity<Map<String, UUID>> create(@Valid @RequestBody CreateRequest request) {
        UUID id = UUID.randomUUID();
        commands.sendAndWait(new Create(id, request.beneficiaryId(), request.debitRib(),
                request.amount(), request.description(), Instant.now(), request.type()));
        return ResponseEntity.created(URI.create("/api/virements/" + id)).body(Map.of("id", id));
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

    @PatchMapping("/{id}/etat")
    public ResponseEntity<Void> changeState(@PathVariable UUID id, @Valid @RequestBody StateRequest request) {
        get(id);
        commands.sendAndWait(new ChangeState(id, request.state()));
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(CommandExecutionException.class)
    public ResponseEntity<Map<String, String>> commandError(CommandExecutionException exception) {
        String message = exception.getDetails().filter(String.class::isInstance).map(String.class::cast)
                .orElseThrow(() -> exception);
        return ResponseEntity.status(UNPROCESSABLE_ENTITY).body(Map.of("message", message));
    }

    public record CreateRequest(
            @NotNull UUID beneficiaryId,
            @NotBlank @Pattern(regexp = "[0-9]{24}") String debitRib,
            @NotNull @Digits(integer = 17, fraction = 2) BigDecimal amount,
            @NotBlank @Size(max = 255) String description,
            @NotNull TransferType type) {}

    public record StateRequest(@NotNull State state) {}
}
