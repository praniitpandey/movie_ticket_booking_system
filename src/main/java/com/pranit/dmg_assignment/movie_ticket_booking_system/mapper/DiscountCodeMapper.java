package com.pranit.dmg_assignment.movie_ticket_booking_system.mapper;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.DiscountCode;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface DiscountCodeMapper {

    @Select("SELECT * FROM discount_codes WHERE id = #{id}")
    DiscountCode selectById(Long id);

    @Select("SELECT * FROM discount_codes WHERE code = #{code} LIMIT 1")
    DiscountCode selectByCode(String code);

    @Insert("INSERT INTO discount_codes (code, description, discount_type, discount_value, max_discount_amount, minimum_booking_amount, usage_limit, used_count, active, valid_from, valid_until, created_at, updated_at) VALUES (#{code}, #{description}, #{discountType}, #{discountValue}, #{maxDiscountAmount}, #{minimumBookingAmount}, #{usageLimit}, #{usedCount}, #{active}, #{validFrom}, #{validUntil}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(DiscountCode discountCode);

    @Update("UPDATE discount_codes SET used_count = #{usedCount}, updated_at = #{updatedAt} WHERE id = #{id}")
    int updateUsage(DiscountCode discountCode);
}
