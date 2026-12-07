package br.com.reservas.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ErrosController {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Erro> regraDeNegocio(ResponseStatusException excecao) {
        return ResponseEntity.status(excecao.getStatus()).body(new Erro(excecao.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<ErroValidacao>> validacao(MethodArgumentNotValidException excecao) {
        var erros = excecao.getBindingResult().getFieldErrors().stream()
                .map(erro -> new ErroValidacao(erro.getField(), erro.getDefaultMessage()))
                .toList();
        return ResponseEntity.badRequest().body(erros);
    }

    public record Erro(String mensagem) {}
    public record ErroValidacao(String campo, String mensagem) {}
}
