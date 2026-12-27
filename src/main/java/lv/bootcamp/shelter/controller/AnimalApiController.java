package lv.bootcamp.shelter.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lv.bootcamp.shelter.dto.AnimalCreateRequest;
import lv.bootcamp.shelter.dto.AnimalResponse;
import lv.bootcamp.shelter.service.AnimalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for shelter animal endpoints.
 * Returns JSON — does not render HTML pages.
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/animals")
@Tag(name = "Animals", description = "REST API controller for checking and managing animals in shelter")
public class AnimalApiController {

    private final AnimalService animalService;

    @GetMapping
    @Operation(summary = "Get all animals", description = "Returns a list of all animals in the shelter.")
    @ApiResponse(responseCode = "200", description = "List of animals returned")
    public List<AnimalResponse> findAll() {
        return animalService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find animal by id", description = "Returns specific animal by its unique id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Animal found"),
            @ApiResponse(responseCode = "404", description = "Animal not found", content = @Content)
    })
    public ResponseEntity<AnimalResponse> findById(
            @Parameter(description = "Id of the animal", example = "1")
            @PathVariable Long id
    ) {
        return animalService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Lists adopted animals.
     */
    @GetMapping("/adopted")
    @Operation(summary = "Get adopted animals", description = "Returns a list of animals marked as adopted")
    @ApiResponse(responseCode = "200", description = "List of adopted animals returned")
    public List<AnimalResponse> findAdopted() {
        return animalService.findAdopted();
    }

    /**
     * Creates a new animal.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create new animal", description = "Creates a new animal record in shelter")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "New animal created"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload", content = @Content)
    })
    public AnimalResponse create(@RequestBody @Valid AnimalCreateRequest request) {
        return animalService.create(request);
    }

    /**
     * Adopts an animal
     */
    @PostMapping("/{id}/adopt")
    @Operation(summary = "Adopt an animal", description = "Mark the specific animal as adopted")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Animal adopted successfully"),
            @ApiResponse(responseCode = "404", description = "Animal not found", content = @Content),
            @ApiResponse(
                    responseCode = "409",
                    description = "Animal is already adopted",
                    content = @Content(schema = @Schema(implementation = String.class))
            )
    })
    public ResponseEntity<AnimalResponse> adopt(
            @Parameter(description = "Id of the animal", example = "1")
            @PathVariable Long id
    ) {
        return animalService.adopt(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleAlreadyAdopted(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }
}
