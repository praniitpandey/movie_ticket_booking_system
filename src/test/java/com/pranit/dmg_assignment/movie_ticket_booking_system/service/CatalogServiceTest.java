package com.pranit.dmg_assignment.movie_ticket_booking_system.service;

import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.CityRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.CatalogDtos.TheaterRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.exception.ApiException;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.*;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.City;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.TheaterStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

    @Mock
    private CityMapper cityMapper;
    @Mock
    private TheaterMapper theaterMapper;
    @Mock
    private ScreenMapper screenMapper;
    @Mock
    private SeatMapper seatMapper;
    @Mock
    private MovieMapper movieMapper;
    @Mock
    private ShowMapper showMapper;
    @Mock
    private ShowSeatMapper showSeatMapper;
    @Mock
    private PricingTierMapper pricingTierMapper;
    @Mock
    private DiscountCodeMapper discountCodeMapper;
    @Mock
    private RefundPolicyMapper refundPolicyMapper;

    @InjectMocks
    private CatalogService catalogService;

    @Test
    void shouldCreateCity() {
        CityRequest request = new CityRequest("Pune", "Maharashtra", "India");
        doAnswer(invocation -> {
            City city = invocation.getArgument(0);
            city.setId(100L);
            return 1;
        }).when(cityMapper).insert(any(City.class));

        City result = catalogService.createCity(request);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(100L);
        assertThat(result.getName()).isEqualTo("Pune");
        assertThat(result.getState()).isEqualTo("Maharashtra");
        assertThat(result.getCountry()).isEqualTo("India");
        assertThat(result.getActive()).isTrue();
        assertThat(result.getCreatedAt()).isNotNull();
        assertThat(result.getUpdatedAt()).isNotNull();

        verify(cityMapper).insert(any(City.class));
    }

    @Test
    void shouldRejectCityWithoutName() {
        CityRequest request = new CityRequest("", "Maharashtra", "India");

        assertThatThrownBy(() -> catalogService.createCity(request))
                .isInstanceOf(ApiException.class)
                .hasFieldOrPropertyWithValue("status", org.springframework.http.HttpStatus.BAD_REQUEST)
                .hasMessageContaining("name is required");

        verifyNoInteractions(cityMapper);
    }

    @Test
    void shouldRejectTheaterForMissingCity() {
        long cityId = 123L;
        when(cityMapper.selectById(cityId)).thenReturn(null);

        TheaterRequest request = new TheaterRequest(cityId, "Nucleus Cinema", "Main street");

        assertThatThrownBy(() -> catalogService.createTheater(request))
                .isInstanceOf(ApiException.class)
                .hasFieldOrPropertyWithValue("status", org.springframework.http.HttpStatus.NOT_FOUND)
                .hasMessageContaining("City not found");

        verify(cityMapper).selectById(cityId);
    }
}
