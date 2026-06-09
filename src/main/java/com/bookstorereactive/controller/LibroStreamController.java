package com.bookstorereactive.controller;

import com.bookstorereactive.model.Libro;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@RestController
@RequestMapping("/api/libros")
public class LibroStreamController {

    public static final Sinks.Many<Libro> sink =
            Sinks.many().multicast().onBackpressureBuffer();

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Libro> stream() {
        return sink.asFlux();
    }
}