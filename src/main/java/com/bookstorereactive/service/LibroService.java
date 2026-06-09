package com.bookstorereactive.service;

import com.bookstorereactive.controller.LibroStreamController;
import com.bookstorereactive.exception.LibroNoEncontradoException;
import com.bookstorereactive.model.Libro;
import com.bookstorereactive.repository.LibroRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.stream.Collectors;

@Service
public class LibroService {

    private static final Logger log = LoggerFactory.getLogger(LibroService.class);
    private final LibroRepository repo;

    public LibroService(LibroRepository repo) {
        this.repo = repo;
    }

    public Flux<Libro> listarTodos() {
        return repo.findAll();
    }

    public Mono<Libro> buscarPorId(Long id) {
        return repo.findById(id)
                .switchIfEmpty(Mono.error(new LibroNoEncontradoException(id)));
    }

    public Flux<Libro> buscarPorCategoria(String categoria) {
        return repo.findByCategoria(categoria)
                .filter(l -> l.precio() > 0);
    }

    public Mono<Double> calcularPromedio() {
        return repo.findAll()
                .map(Libro::precio)
                .collect(Collectors.averagingDouble(Double::doubleValue));
    }

    public Mono<Libro> guardar(Libro libro) {
        return repo.save(libro)
                .doOnNext(l -> {
                    log.info("Libro guardado: {}", l);
                    LibroStreamController.sink.tryEmitNext(l);
                })
                .doOnError(e -> log.error("Error al guardar: {}", e.getMessage()))
                .onErrorResume(e -> Mono.empty());
    }

    public Mono<Libro> actualizarPrecio(Long id, Double nuevoPrecio) {
        return repo.findById(id)
                .switchIfEmpty(Mono.error(new LibroNoEncontradoException(id)))
                .flatMap(l -> {
                    Libro actualizado = new Libro(l.id(), l.titulo(), l.autor(), nuevoPrecio, l.categoria());
                    return repo.save(actualizado);
                })
                .onErrorResume(LibroNoEncontradoException.class, Mono::error)
                .onErrorResume(e -> {
                    log.error("Error al actualizar precio: {}", e.getMessage());
                    return Mono.error(e);
                });
    }

    public Mono<Void> eliminar(Long id) {
        return repo.deleteById(id)
                .doOnSuccess(v -> log.info("Libro eliminado con id: {}", id));
    }
}
