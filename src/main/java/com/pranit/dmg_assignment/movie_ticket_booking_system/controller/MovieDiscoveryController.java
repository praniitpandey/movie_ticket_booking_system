package com.pranit.dmg_assignment.movie_ticket_booking_system.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class MovieDiscoveryController {

    @GetMapping("/cities")
    public ResponseEntity<Map<String, Object>> listActiveCities() {
        return ApiResponseFactory.ok("city", "list-active");
    }

    @GetMapping("/cities/{cityId}/theaters")
    public ResponseEntity<Map<String, Object>> listTheatersByCity(@PathVariable Long cityId) {
        return ApiResponseFactory.ok("theater", "list-by-city");
    }

    @GetMapping("/movies")
    public ResponseEntity<Map<String, Object>> searchMovies(
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String genre
    ) {
        return ApiResponseFactory.ok("movie", "search");
    }

    @GetMapping("/movies/{movieId}")
    public ResponseEntity<Map<String, Object>> getMovie(@PathVariable Long movieId) {
        return ApiResponseFactory.ok("movie", "get");
    }

    @GetMapping("/shows")
    public ResponseEntity<Map<String, Object>> searchShows(
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) Long theaterId,
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ApiResponseFactory.ok("show", "search");
    }

    @GetMapping("/shows/{showId}")
    public ResponseEntity<Map<String, Object>> getShow(@PathVariable Long showId) {
        return ApiResponseFactory.ok("show", "get");
    }

    @GetMapping("/shows/{showId}/seats")
    public ResponseEntity<Map<String, Object>> getShowSeatAvailability(@PathVariable Long showId) {
        return ApiResponseFactory.ok("show-seat", "availability");
    }
}
