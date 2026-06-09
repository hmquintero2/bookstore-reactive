package com.bookstorereactive.controller;

import com.bookstorereactive.model.Libro;
import com.bookstorereactive.service.LibroService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService service;

    public LibroController(LibroService service) {
        this.service = service;
    }

    @GetMapping
    public Flux<Libro> listar() {
        return service.listarTodos();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<Libro>> buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id)
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.notFound().build());
    }

    @GetMapping("/categoria/{cat}")
    public Flux<Libro> porCategoria(@PathVariable String cat) {
        return service.buscarPorCategoria(cat);
    }

    @GetMapping("/promedio")
    public Mono<Double> promedio() {
        return service.calcularPromedio();
    }

    @PostMapping
    public Mono<ResponseEntity<Libro>> crear(@RequestBody Libro libro) {
        return service.guardar(libro)
                .map(l -> ResponseEntity.status(HttpStatus.CREATED).body(l));
    }

    @PutMapping("/{id}/precio")
    public Mono<ResponseEntity<Libro>> actualizarPrecio(@PathVariable Long id,
                                                        @RequestParam Double nuevo) {
        return service.actualizarPrecio(id, nuevo)
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> eliminar(@PathVariable Long id) {
        return service.eliminar(id)
                .then(Mono.just(ResponseEntity.<Void>noContent().build()));
    }
}