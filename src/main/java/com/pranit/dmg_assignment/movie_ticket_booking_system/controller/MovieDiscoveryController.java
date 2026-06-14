package com.pranit.dmg_assignment.movie_ticket_booking_system.controller;

import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.DiscoveryDtos.SeatAvailabilityResponse;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.DiscoveryDtos.ShowDetailsResponse;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.City;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Movie;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Theater;
import com.pranit.dmg_assignment.movie_ticket_booking_system.service.DiscoveryService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/v1")
public class MovieDiscoveryController {

    private final DiscoveryService discoveryService;

    private static final Logger log = LoggerFactory.getLogger(MovieDiscoveryController.class);

    public MovieDiscoveryController(DiscoveryService discoveryService) {
        this.discoveryService = discoveryService;
    }

    @GetMapping("/cities")
    public ResponseEntity<List<City>> listActiveCities() {
        log.info("listActiveCities called");
        return ResponseEntity.ok(discoveryService.listActiveCities());
    }

    @GetMapping("/cities/{cityId}/theaters")
    public ResponseEntity<List<Theater>> listTheatersByCity(@PathVariable Long cityId) {
        log.info("listTheatersByCity: cityId={}", cityId);
        return ResponseEntity.ok(discoveryService.listTheatersByCity(cityId));
    }

    @GetMapping("/movies")
    public ResponseEntity<List<Movie>> searchMovies(
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String genre
    ) {
        log.info("searchMovies: cityId={} language={} genre={}", cityId, language, genre);
        return ResponseEntity.ok(discoveryService.searchMovies(cityId, language, genre));
    }

    @GetMapping("/movies/{movieId}")
    public ResponseEntity<Movie> getMovie(@PathVariable Long movieId) {
        return ResponseEntity.ok(discoveryService.getMovie(movieId));
    }

    @GetMapping("/shows")
    public ResponseEntity<List<ShowDetailsResponse>> searchShows(
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) Long theaterId,
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(discoveryService.searchShows(cityId, theaterId, movieId, date));
    }

    @GetMapping("/shows/{showId}")
    public ResponseEntity<ShowDetailsResponse> getShow(@PathVariable Long showId) {
        log.info("getShow: showId={}", showId);
        return ResponseEntity.ok(discoveryService.getShow(showId));
    }

    @GetMapping("/shows/{showId}/seats")
    public ResponseEntity<SeatAvailabilityResponse> getShowSeatAvailability(@PathVariable Long showId) {
        log.info("getShowSeatAvailability: showId={}", showId);
        return ResponseEntity.ok(discoveryService.getShowSeatAvailability(showId));
    }
}
