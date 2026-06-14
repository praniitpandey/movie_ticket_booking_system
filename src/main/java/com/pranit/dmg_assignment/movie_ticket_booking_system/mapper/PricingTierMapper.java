package com.pranit.dmg_assignment.movie_ticket_booking_system.mapper;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.PricingTier;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PricingTierMapper {

    @Select("SELECT * FROM pricing_tiers WHERE id = #{id}")
    PricingTier selectById(Long id);

    @Select("SELECT * FROM pricing_tiers WHERE screen_id = #{screenId} AND active = true ORDER BY id")
    List<PricingTier> selectActiveByScreenId(Long screenId);

    @Insert("INSERT INTO pricing_tiers (theater_id, screen_id, seat_type, day_of_week, base_price, multiplier, active, valid_from, valid_until, created_at, updated_at) VALUES (#{theaterId}, #{screenId}, #{seatType}, #{dayOfWeek}, #{basePrice}, #{multiplier}, #{active}, #{validFrom}, #{validUntil}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PricingTier pricingTier);
}
