package com.example.secretservice;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.Optional;

@RestController
@RequestMapping("/secrets")
public class SecretController {

    private final SecretService secretService;

    public SecretController(SecretService secretService) {
        this.secretService = secretService;
    }

    @PostMapping
    public ResponseEntity<Dtos.CreateSecretResponse> createSecret(
            @Valid @RequestBody Dtos.CreateSecretRequest request) {

        String id = secretService.createSecret(request.getSecret());

        String url = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/secrets/{id}")
                .buildAndExpand(id)
                .toUriString();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new Dtos.CreateSecretResponse(id, url));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Dtos.SecretResponse> getSecret(@PathVariable String id) {
        Optional<String> secret = secretService.consumeSecret(id);

        return secret
                .map(value -> ResponseEntity.ok(new Dtos.SecretResponse(value)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}
