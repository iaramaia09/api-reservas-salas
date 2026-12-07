package br.com.reservas.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatusController {
    @GetMapping("/status")
    public StatusSaida status() {
        return new StatusSaida("online");
    }

    public record StatusSaida(String status) {}
}
