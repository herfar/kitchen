package house.kitchen.controllers;

import house.kitchen.requests.KettleRequest;
import house.kitchen.responses.KettleResponse;
import house.kitchen.services.KettleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/kettles")
@RequiredArgsConstructor
public class KettleController {

    private final KettleService service;

    @PostMapping
    public ResponseEntity<KettleResponse> create(@Valid @RequestBody KettleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/turn-on")
    public ResponseEntity<KettleResponse> turnItemOn(@Valid @RequestBody KettleRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(service.itemTernsOn(request));
    }

    @PutMapping("/turn-all-on")
    public ResponseEntity<Void> turnAllItemsOn() {
        service.turnAllKettlesOn();
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<Void> deleteItem(@PathVariable String name) {
        service.deleteItem(name);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<KettleResponse>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @PutMapping("/turn-all-off")
    public ResponseEntity<Void> turnAllItemsOff() {
        service.turnAllKettlesOff();
        return ResponseEntity.ok().build();
    }
}