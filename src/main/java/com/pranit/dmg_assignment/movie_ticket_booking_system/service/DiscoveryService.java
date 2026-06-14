package com.pranit.dmg_assignment.movie_ticket_booking_system.service;

import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.DiscoveryDtos.SeatAvailabilityResponse;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.DiscoveryDtos.ShowDetailsResponse;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.CityMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.MovieMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.ScreenMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.ShowMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.ShowSeatMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.TheaterMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.City;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Movie;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Screen;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Show;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.ShowSeat;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Theater;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.ShowStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class DiscoveryService {

    private static final Logger log = LoggerFactory.getLogger(DiscoveryService.class);

    private final CityMapper cityMapper;
    private final TheaterMapper theaterMapper;
    private final MovieMapper movieMapper;
    private final ShowMapper showMapper;
    private final ScreenMapper screenMapper;
    private final ShowSeatMapper showSeatMapper;
    private final SeatHoldService seatHoldService;

    public DiscoveryService(
            CityMapper cityMapper,
            TheaterMapper theaterMapper,
            MovieMapper movieMapper,
            ShowMapper showMapper,
            ScreenMapper screenMapper,
            ShowSeatMapper showSeatMapper,
            SeatHoldService seatHoldService) {
        this.cityMapper = cityMapper;
        this.theaterMapper = theaterMapper;
        this.movieMapper = movieMapper;
        this.showMapper = showMapper;
        this.screenMapper = screenMapper;
        this.showSeatMapper = showSeatMapper;
        this.seatHoldService = seatHoldService;
    }

    public List<City> listActiveCities() {
        log.debug("listActiveCities called");
        return cityMapper.selectActive();
    }

    public List<Theater> listTheatersByCity(Long cityId) {
        ValidationSupport.requireId(cityId, "cityId");
        return theaterMapper.selectByCityId(cityId);
    }

    public List<Movie> searchMovies(Long cityId, String language, String genre) {
        log.info("searchMovies: cityId={} language={} genre={}", cityId, language, genre);
        return movieMapper.selectAll().stream()
                .filter(movie -> Boolean.TRUE.equals(movie.getActive()))
                .filter(movie -> language == null || language.equalsIgnoreCase(movie.getLanguage()))
                .filter(movie -> genre == null || genre.equalsIgnoreCase(movie.getGenre()))
                .filter(movie -> cityId == null || hasShowInCity(movie.getId(), cityId))
                .sorted(Comparator.comparing(Movie::getTitle))
                .toList();
    }

    public Movie getMovie(Long movieId) {
        Movie movie = movieMapper.selectById(movieId);
        ValidationSupport.require(movie != null, HttpStatus.NOT_FOUND, "Movie not found");
        return movie;
    }

    public List<ShowDetailsResponse> searchShows(Long cityId, Long theaterId, Long movieId, LocalDate date) {
        seatHoldService.expireHolds();
        return showMapper.selectAll().stream()
                .filter(show -> show.getStatus() == ShowStatus.SCHEDULED)
                .filter(show -> movieId == null || Objects.equals(show.getMovieId(), movieId))
                .filter(show -> date == null || show.getStartsAt().toLocalDate().equals(date))
                .filter(show -> theaterId == null || Objects.equals(screen(show).getTheaterId(), theaterId))
                .filter(show -> cityId == null || Objects.equals(theater(screen(show).getTheaterId()).getCityId(), cityId))
                .sorted(Comparator.comparing(Show::getStartsAt))
                .map(this::toShowDetails)
                .toList();
    }

    public ShowDetailsResponse getShow(Long showId) {
        Show show = showMapper.selectById(showId);
        ValidationSupport.require(show != null, HttpStatus.NOT_FOUND, "Show not found");
        return toShowDetails(show);
    }

    public SeatAvailabilityResponse getShowSeatAvailability(Long showId) {
        seatHoldService.expireHolds();
        Show show = showMapper.selectById(showId);
        ValidationSupport.require(show != null, HttpStatus.NOT_FOUND, "Show not found");
        List<ShowSeat> seats = showSeatMapper.selectByShowId(showId);
        seats.sort(Comparator.comparing(ShowSeat::getId));
        return new SeatAvailabilityResponse(showId, seats);
    }

    private boolean hasShowInCity(Long movieId, Long cityId) {
        return showMapper.selectByMovieId(movieId).stream()
                .map(this::screen)
                .filter(Objects::nonNull)
                .map(screen -> theater(screen.getTheaterId()))
                .filter(Objects::nonNull)
                .anyMatch(theater -> Objects.equals(theater.getCityId(), cityId));
    }

    private ShowDetailsResponse toShowDetails(Show show) {
        Movie movie = movieMapper.selectById(show.getMovieId());
        Screen screen = screen(show);
        Theater theater = theater(screen.getTheaterId());
        return new ShowDetailsResponse(show, movie.getTitle(), theater.getName(), screen.getName());
    }

    private Screen screen(Show show) {
        return screenMapper.selectById(show.getScreenId());
    }

    private Theater theater(Long theaterId) {
        return theaterMapper.selectById(theaterId);
    }
}
