package com.pranit.dmg_assignment.movie_ticket_booking_system.service;

import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.CityRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.DiscountCodeRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.MovieRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.PricingTierRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.RefundPolicyRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.ScreenRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.SeatRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.ShowRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.TheaterRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.CityMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.DiscountCodeMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.MovieMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.PricingTierMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.RefundPolicyMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.ScreenMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.SeatMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.ShowMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.ShowSeatMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.TheaterMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.City;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.DiscountCode;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Movie;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.PricingTier;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.RefundPolicy;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Screen;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Seat;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Show;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.ShowSeat;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Theater;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.SeatStatus;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.SeatType;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.ShowStatus;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.TheaterStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class CatalogService {

    private static final Logger log = LoggerFactory.getLogger(CatalogService.class);

    private static final BigDecimal DEFAULT_REGULAR_PRICE = BigDecimal.valueOf(250);
    private static final BigDecimal DEFAULT_PREMIUM_PRICE = BigDecimal.valueOf(400);
    private static final BigDecimal DEFAULT_WEEKEND_MULTIPLIER = BigDecimal.valueOf(1.2);

    private final CityMapper cityMapper;
    private final TheaterMapper theaterMapper;
    private final ScreenMapper screenMapper;
    private final SeatMapper seatMapper;
    private final MovieMapper movieMapper;
    private final ShowMapper showMapper;
    private final ShowSeatMapper showSeatMapper;
    private final PricingTierMapper pricingTierMapper;
    private final DiscountCodeMapper discountCodeMapper;
    private final RefundPolicyMapper refundPolicyMapper;

    public CatalogService(
            CityMapper cityMapper,
            TheaterMapper theaterMapper,
            ScreenMapper screenMapper,
            SeatMapper seatMapper,
            MovieMapper movieMapper,
            ShowMapper showMapper,
            ShowSeatMapper showSeatMapper,
            PricingTierMapper pricingTierMapper,
            DiscountCodeMapper discountCodeMapper,
            RefundPolicyMapper refundPolicyMapper) {
        this.cityMapper = cityMapper;
        this.theaterMapper = theaterMapper;
        this.screenMapper = screenMapper;
        this.seatMapper = seatMapper;
        this.movieMapper = movieMapper;
        this.showMapper = showMapper;
        this.showSeatMapper = showSeatMapper;
        this.pricingTierMapper = pricingTierMapper;
        this.discountCodeMapper = discountCodeMapper;
        this.refundPolicyMapper = refundPolicyMapper;
    }

    public City createCity(CityRequest request) {
        log.info("createCity: name={}", request.name());
        ValidationSupport.requireText(request.name(), "name");
        LocalDateTime now = LocalDateTime.now();
        City city = City.builder()
                .name(request.name())
                .state(request.state())
                .country(request.country())
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
        cityMapper.insert(city);
        log.info("city created: id={} name={}", city.getId(), city.getName());
        return city;
    }

    public List<City> listCities() {
        return cityMapper.selectAll();
    }

    public City updateCity(Long cityId, CityRequest request) {
        City city = city(cityId);
        ValidationSupport.requireText(request.name(), "name");
        city.setName(request.name());
        city.setState(request.state());
        city.setCountry(request.country());
        city.setUpdatedAt(LocalDateTime.now());
        cityMapper.update(city);
        return city;
    }

    public void deactivateCity(Long cityId) {
        City city = city(cityId);
        city.setActive(false);
        city.setUpdatedAt(LocalDateTime.now());
        cityMapper.update(city);
    }

    public Theater createTheater(TheaterRequest request) {
        ValidationSupport.requireId(request.cityId(), "cityId");
        city(request.cityId());
        ValidationSupport.requireText(request.name(), "name");
        LocalDateTime now = LocalDateTime.now();
        Theater theater = Theater.builder()
                .cityId(request.cityId())
                .name(request.name())
                .address(request.address())
                .status(TheaterStatus.ACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();
        theaterMapper.insert(theater);
        return theater;
    }

    public List<Theater> listTheaters() {
        return theaterMapper.selectAll();
    }

    public Theater updateTheater(Long theaterId, TheaterRequest request) {
        Theater theater = theater(theaterId);
        city(request.cityId());
        ValidationSupport.requireText(request.name(), "name");
        theater.setCityId(request.cityId());
        theater.setName(request.name());
        theater.setAddress(request.address());
        theater.setUpdatedAt(LocalDateTime.now());
        theaterMapper.update(theater);
        return theater;
    }

    @Transactional
    public Screen createScreen(ScreenRequest request) {
        theater(request.theaterId());
        ValidationSupport.requireText(request.name(), "name");
        ValidationSupport.require(request.totalRows() != null && request.totalRows() > 0, HttpStatus.BAD_REQUEST, "totalRows must be positive");
        ValidationSupport.require(request.totalColumns() != null && request.totalColumns() > 0, HttpStatus.BAD_REQUEST, "totalColumns must be positive");
        LocalDateTime now = LocalDateTime.now();
        Screen screen = Screen.builder()
                .theaterId(request.theaterId())
                .name(request.name())
                .totalRows(request.totalRows())
                .totalColumns(request.totalColumns())
                .totalSeats(0)
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
        screenMapper.insert(screen);
        return screen;
    }

    @Transactional
    public Seat createSeat(Long screenId, SeatRequest request) {
        Screen screen = screen(screenId);
        ValidationSupport.requireText(request.rowLabel(), "rowLabel");
        ValidationSupport.require(request.seatNumber() != null && request.seatNumber() > 0, HttpStatus.BAD_REQUEST, "seatNumber must be positive");
        SeatType seatType = request.seatType() == null ? SeatType.REGULAR : request.seatType();
        LocalDateTime now = LocalDateTime.now();
        Seat seat = Seat.builder()
                .screenId(screenId)
                .rowLabel(request.rowLabel())
                .seatNumber(request.seatNumber())
                .seatType(seatType)
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
        seatMapper.insert(seat);
        screen.setTotalSeats((screen.getTotalSeats() == null ? 0 : screen.getTotalSeats()) + 1);
        screen.setUpdatedAt(now);
        screenMapper.update(screen);
        return seat;
    }

    public Movie createMovie(MovieRequest request) {
        ValidationSupport.requireText(request.title(), "title");
        ValidationSupport.require(request.durationMinutes() != null && request.durationMinutes() > 0, HttpStatus.BAD_REQUEST, "durationMinutes must be positive");
        LocalDateTime now = LocalDateTime.now();
        Movie movie = Movie.builder()
                .title(request.title())
                .description(request.description())
                .language(request.language())
                .genre(request.genre())
                .durationMinutes(request.durationMinutes())
                .certification(request.certification())
                .releaseDate(request.releaseDate())
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
        movieMapper.insert(movie);
        return movie;
    }

    public Movie updateMovie(Long movieId, MovieRequest request) {
        Movie movie = movie(movieId);
        ValidationSupport.requireText(request.title(), "title");
        movie.setTitle(request.title());
        movie.setDescription(request.description());
        movie.setLanguage(request.language());
        movie.setGenre(request.genre());
        movie.setDurationMinutes(request.durationMinutes());
        movie.setCertification(request.certification());
        movie.setReleaseDate(request.releaseDate());
        movie.setUpdatedAt(LocalDateTime.now());
        movieMapper.update(movie);
        return movie;
    }

    @Transactional
    public Show createShow(ShowRequest request) {
        Movie movie = movie(request.movieId());
        Screen screen = screen(request.screenId());
        ValidationSupport.require(request.startsAt() != null, HttpStatus.BAD_REQUEST, "startsAt is required");
        LocalDateTime endsAt = request.endsAt() == null
                ? request.startsAt().plusMinutes(movie.getDurationMinutes())
                : request.endsAt();
        ValidationSupport.require(endsAt.isAfter(request.startsAt()), HttpStatus.BAD_REQUEST, "endsAt must be after startsAt");
        LocalDateTime now = LocalDateTime.now();
        Show show = Show.builder()
                .movieId(request.movieId())
                .screenId(request.screenId())
                .startsAt(request.startsAt())
                .endsAt(endsAt)
                .status(ShowStatus.SCHEDULED)
                .createdAt(now)
                .updatedAt(now)
                .build();
        showMapper.insert(show);
        createShowSeats(show, screen);
        return show;
    }

    public Show updateShow(Long showId, ShowRequest request) {
        Show show = show(showId);
        movie(request.movieId());
        screen(request.screenId());
        ValidationSupport.require(request.startsAt() != null && request.endsAt() != null, HttpStatus.BAD_REQUEST, "startsAt and endsAt are required");
        ValidationSupport.require(request.endsAt().isAfter(request.startsAt()), HttpStatus.BAD_REQUEST, "endsAt must be after startsAt");
        show.setMovieId(request.movieId());
        show.setScreenId(request.screenId());
        show.setStartsAt(request.startsAt());
        show.setEndsAt(request.endsAt());
        show.setUpdatedAt(LocalDateTime.now());
        showMapper.update(show);
        return show;
    }

    public void cancelShow(Long showId) {
        Show show = show(showId);
        show.setStatus(ShowStatus.CANCELLED);
        show.setUpdatedAt(LocalDateTime.now());
        showMapper.update(show);
    }

    public PricingTier createPricingTier(PricingTierRequest request) {
        screen(request.screenId());
        SeatType seatType = request.seatType() == null ? SeatType.REGULAR : request.seatType();
        ValidationSupport.require(request.basePrice() != null && request.basePrice().signum() >= 0, HttpStatus.BAD_REQUEST, "basePrice must be zero or positive");
        LocalDateTime now = LocalDateTime.now();
        PricingTier pricingTier = PricingTier.builder()
                .theaterId(request.theaterId())
                .screenId(request.screenId())
                .seatType(seatType)
                .basePrice(request.basePrice())
                .multiplier(request.multiplier() == null ? BigDecimal.ONE : request.multiplier())
                .active(true)
                .validFrom(request.validFrom())
                .validUntil(request.validUntil())
                .createdAt(now)
                .updatedAt(now)
                .build();
        pricingTierMapper.insert(pricingTier);
        return pricingTier;
    }

    public DiscountCode createDiscountCode(DiscountCodeRequest request) {
        ValidationSupport.requireText(request.code(), "code");
        ValidationSupport.require(request.discountType() != null, HttpStatus.BAD_REQUEST, "discountType is required");
        ValidationSupport.require(request.discountValue() != null && request.discountValue().signum() > 0, HttpStatus.BAD_REQUEST, "discountValue must be positive");
        LocalDateTime now = LocalDateTime.now();
        DiscountCode discountCode = DiscountCode.builder()
                .code(request.code().trim().toUpperCase())
                .description(request.description())
                .discountType(request.discountType())
                .discountValue(request.discountValue())
                .maxDiscountAmount(request.maxDiscountAmount())
                .minimumBookingAmount(request.minimumBookingAmount())
                .usageLimit(request.usageLimit())
                .usedCount(0)
                .active(true)
                .validFrom(request.validFrom())
                .validUntil(request.validUntil())
                .createdAt(now)
                .updatedAt(now)
                .build();
        discountCodeMapper.insert(discountCode);
        return discountCode;
    }

    public RefundPolicy createRefundPolicy(RefundPolicyRequest request) {
        ValidationSupport.requireText(request.name(), "name");
        ValidationSupport.require(request.policyType() != null, HttpStatus.BAD_REQUEST, "policyType is required");
        LocalDateTime now = LocalDateTime.now();
        RefundPolicy policy = RefundPolicy.builder()
                .name(request.name())
                .policyType(request.policyType())
                .minMinutesBeforeShow(request.minMinutesBeforeShow())
                .maxMinutesBeforeShow(request.maxMinutesBeforeShow())
                .refundPercentage(request.refundPercentage())
                .flatCancellationFee(request.flatCancellationFee())
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
        refundPolicyMapper.insert(policy);
        return policy;
    }

    City city(Long id) {
        ValidationSupport.requireId(id, "cityId");
        City city = cityMapper.selectById(id);
        ValidationSupport.require(city != null, HttpStatus.NOT_FOUND, "City not found");
        return city;
    }

    Theater theater(Long id) {
        ValidationSupport.requireId(id, "theaterId");
        Theater theater = theaterMapper.selectById(id);
        ValidationSupport.require(theater != null, HttpStatus.NOT_FOUND, "Theater not found");
        return theater;
    }

    Screen screen(Long id) {
        ValidationSupport.requireId(id, "screenId");
        Screen screen = screenMapper.selectById(id);
        ValidationSupport.require(screen != null, HttpStatus.NOT_FOUND, "Screen not found");
        return screen;
    }

    Movie movie(Long id) {
        ValidationSupport.requireId(id, "movieId");
        Movie movie = movieMapper.selectById(id);
        ValidationSupport.require(movie != null, HttpStatus.NOT_FOUND, "Movie not found");
        return movie;
    }

    Show show(Long id) {
        ValidationSupport.requireId(id, "showId");
        Show show = showMapper.selectById(id);
        ValidationSupport.require(show != null, HttpStatus.NOT_FOUND, "Show not found");
        return show;
    }

    private void createShowSeats(Show show, Screen screen) {
        seatMapper.selectByScreenId(screen.getId()).stream()
                .filter(Seat::getActive)
                .forEach(seat -> {
                    LocalDateTime now = LocalDateTime.now();
                    ShowSeat showSeat = ShowSeat.builder()
                            .showId(show.getId())
                            .seatId(seat.getId())
                            .seatType(seat.getSeatType())
                            .status(SeatStatus.AVAILABLE)
                            .price(priceFor(show, screen, seat.getSeatType()))
                            .createdAt(now)
                            .updatedAt(now)
                            .build();
                    showSeatMapper.insert(showSeat);
                });
    }

    private BigDecimal priceFor(Show show, Screen screen, SeatType seatType) {
        BigDecimal price = pricingTierMapper.selectActiveByScreenId(screen.getId()).stream()
                .filter(tier -> tier.getSeatType() == seatType)
                .findFirst()
                .map(tier -> tier.getBasePrice().multiply(tier.getMultiplier()))
                .orElse(seatType == SeatType.PREMIUM ? DEFAULT_PREMIUM_PRICE : DEFAULT_REGULAR_PRICE);

        DayOfWeek day = show.getStartsAt().getDayOfWeek();
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            return price.multiply(DEFAULT_WEEKEND_MULTIPLIER);
        }
        return price;
    }
}
