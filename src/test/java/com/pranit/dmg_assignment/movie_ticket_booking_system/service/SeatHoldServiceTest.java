package com.pranit.dmg_assignment.movie_ticket_booking_system.service;

import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.SeatHoldDtos.CreateSeatHoldRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.exception.ApiException;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.DiscountCodeMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.SeatHoldMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.ShowMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.ShowSeatMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.DiscountCode;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.SeatHold;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Show;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.ShowSeat;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.DiscountType;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.HoldStatus;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.SeatStatus;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.ShowStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SeatHoldServiceTest {

    @Mock
    private SeatHoldMapper seatHoldMapper;

    @Mock
    private ShowMapper showMapper;

    @Mock
    private ShowSeatMapper showSeatMapper;

    @Mock
    private DiscountCodeMapper discountCodeMapper;

    @InjectMocks
    private SeatHoldService seatHoldService;

    @Test
    void shouldCreateSeatHoldWithoutDiscount() {
        LocalDateTime now = LocalDateTime.now();
        Show show = Show.builder()
                .id(10L)
                .startsAt(now.plusMinutes(20))
                .status(ShowStatus.SCHEDULED)
                .build();
        ShowSeat seat1 = ShowSeat.builder()
                .id(101L)
                .showId(10L)
                .price(BigDecimal.valueOf(100))
                .status(SeatStatus.AVAILABLE)
                .build();
        ShowSeat seat2 = ShowSeat.builder()
                .id(102L)
                .showId(10L)
                .price(BigDecimal.valueOf(120))
                .status(SeatStatus.AVAILABLE)
                .build();

        when(seatHoldMapper.selectActiveHolds()).thenReturn(List.of());
        when(showMapper.selectById(10L)).thenReturn(show);
        when(showSeatMapper.selectById(101L)).thenReturn(seat1);
        when(showSeatMapper.selectById(102L)).thenReturn(seat2);
        doAnswer(invocation -> {
            SeatHold hold = invocation.getArgument(0);
            hold.setId(555L);
            return 1;
        }).when(seatHoldMapper).insert(any(SeatHold.class));
        when(seatHoldMapper.insertSeatHoldSeat(555L, 101L)).thenReturn(1);
        when(seatHoldMapper.insertSeatHoldSeat(555L, 102L)).thenReturn(1);

        SeatHold hold = seatHoldService.createSeatHold(7L, new CreateSeatHoldRequest(10L, List.of(101L, 102L), null));

        assertThat(hold).isNotNull();
        assertThat(hold.getId()).isEqualTo(555L);
        assertThat(hold.getStatus()).isEqualTo(HoldStatus.ACTIVE);
        assertThat(hold.getQuotedAmount()).isEqualByComparingTo(BigDecimal.valueOf(220));
        assertThat(hold.getShowSeatIds()).containsExactly(101L, 102L);
        assertThat(seat1.getStatus()).isEqualTo(SeatStatus.HELD);
        assertThat(seat1.getCurrentHoldId()).isEqualTo(555L);
        assertThat(seat2.getStatus()).isEqualTo(SeatStatus.HELD);
        assertThat(seat2.getCurrentHoldId()).isEqualTo(555L);

        verify(seatHoldMapper).insert(any(SeatHold.class));
        verify(seatHoldMapper).insertSeatHoldSeat(555L, 101L);
        verify(seatHoldMapper).insertSeatHoldSeat(555L, 102L);
    }

    @Test
    void shouldRejectHoldWhenShowIsMissing() {
        when(seatHoldMapper.selectActiveHolds()).thenReturn(List.of());
        when(showMapper.selectById(10L)).thenReturn(null);

        assertThatThrownBy(() -> seatHoldService.createSeatHold(7L, new CreateSeatHoldRequest(10L, List.of(101L), null)))
                .isInstanceOf(ApiException.class)
                .hasFieldOrPropertyWithValue("status", org.springframework.http.HttpStatus.NOT_FOUND)
                .hasMessageContaining("Show not found");
    }
}
