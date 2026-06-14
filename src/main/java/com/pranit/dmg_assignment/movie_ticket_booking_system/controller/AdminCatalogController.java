package com.pranit.dmg_assignment.movie_ticket_booking_system.controller;

import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.CityRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.DiscountCodeRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.MovieRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.PricingTierRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.RefundPolicyRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.ScreenRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.SeatRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.ShowRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.TheaterRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.City;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.DiscountCode;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Movie;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.PricingTier;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.RefundPolicy;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Screen;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Seat;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Show;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Theater;
import com.pranit.dmg_assignment.movie_ticket_booking_system.service.CatalogService;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminCatalogController {

    private static final Logger log = LoggerFactory.getLogger(AdminCatalogController.class);

    private final CatalogService catalogService;

    public AdminCatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @PostMapping("/cities")
    public ResponseEntity<City> createCity(@RequestBody CityRequest request) {
        City city = catalogService.createCity(request);
        return ResponseEntity.created(URI.create("/api/v1/admin/cities/" + city.getId())).body(city);
    }

    @GetMapping("/cities")
    public ResponseEntity<List<City>> listCities() {
        return ResponseEntity.ok(catalogService.listCities());
    }

    @PutMapping("/cities/{cityId}")
    public ResponseEntity<City> updateCity(@PathVariable Long cityId, @RequestBody CityRequest request) {
        return ResponseEntity.ok(catalogService.updateCity(cityId, request));
    }

    @DeleteMapping("/cities/{cityId}")
    public ResponseEntity<Void> deactivateCity(@PathVariable Long cityId) {
        catalogService.deactivateCity(cityId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/theaters")
    public ResponseEntity<Theater> createTheater(@RequestBody TheaterRequest request) {
        Theater theater = catalogService.createTheater(request);
        return ResponseEntity.created(URI.create("/api/v1/admin/theaters/" + theater.getId())).body(theater);
    }

    @GetMapping("/theaters")
    public ResponseEntity<List<Theater>> listTheaters() {
        return ResponseEntity.ok(catalogService.listTheaters());
    }

    @PutMapping("/theaters/{theaterId}")
    public ResponseEntity<Theater> updateTheater(@PathVariable Long theaterId, @RequestBody TheaterRequest request) {
        return ResponseEntity.ok(catalogService.updateTheater(theaterId, request));
    }

    @PostMapping("/screens")
    public ResponseEntity<Screen> createScreen(@RequestBody ScreenRequest request) {
        Screen screen = catalogService.createScreen(request);
        return ResponseEntity.created(URI.create("/api/v1/admin/screens/" + screen.getId())).body(screen);
    }

    @PostMapping("/screens/{screenId}/seats")
    public ResponseEntity<Seat> createSeat(@PathVariable Long screenId, @RequestBody SeatRequest request) {
        Seat seat = catalogService.createSeat(screenId, request);
        return ResponseEntity.created(URI.create("/api/v1/admin/screens/" + screenId + "/seats/" + seat.getId())).body(seat);
    }

    @PostMapping("/movies")
    public ResponseEntity<Movie> createMovie(@RequestBody MovieRequest request) {
        Movie movie = catalogService.createMovie(request);
        return ResponseEntity.created(URI.create("/api/v1/admin/movies/" + movie.getId())).body(movie);
    }

    @PutMapping("/movies/{movieId}")
    public ResponseEntity<Movie> updateMovie(@PathVariable Long movieId, @RequestBody MovieRequest request) {
        return ResponseEntity.ok(catalogService.updateMovie(movieId, request));
    }

    @PostMapping("/shows")
    public ResponseEntity<Show> createShow(@RequestBody ShowRequest request) {
        Show show = catalogService.createShow(request);
        return ResponseEntity.created(URI.create("/api/v1/admin/shows/" + show.getId())).body(show);
    }

    @PutMapping("/shows/{showId}")
    public ResponseEntity<Show> updateShow(@PathVariable Long showId, @RequestBody ShowRequest request) {
        return ResponseEntity.ok(catalogService.updateShow(showId, request));
    }

    @DeleteMapping("/shows/{showId}")
    public ResponseEntity<Void> cancelShow(@PathVariable Long showId) {
        catalogService.cancelShow(showId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/pricing-tiers")
    public ResponseEntity<PricingTier> createPricingTier(@RequestBody PricingTierRequest request) {
        PricingTier pricingTier = catalogService.createPricingTier(request);
        return ResponseEntity.created(URI.create("/api/v1/admin/pricing-tiers/" + pricingTier.getId())).body(pricingTier);
    }

    @PostMapping("/discount-codes")
    public ResponseEntity<DiscountCode> createDiscountCode(@RequestBody DiscountCodeRequest request) {
        DiscountCode discountCode = catalogService.createDiscountCode(request);
        return ResponseEntity.created(URI.create("/api/v1/admin/discount-codes/" + discountCode.getId())).body(discountCode);
    }

    @PostMapping("/refund-policies")
    public ResponseEntity<RefundPolicy> createRefundPolicy(@RequestBody RefundPolicyRequest request) {
        RefundPolicy refundPolicy = catalogService.createRefundPolicy(request);
        return ResponseEntity.created(URI.create("/api/v1/admin/refund-policies/" + refundPolicy.getId())).body(refundPolicy);
    }
}
