package com.pranit.dmg_assignment.movie_ticket_booking_system.mapper;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.RefundPolicy;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RefundPolicyMapper {

    @Select("SELECT * FROM refund_policies WHERE id = #{id}")
    RefundPolicy selectById(Long id);

    @Select("SELECT * FROM refund_policies WHERE active = true ORDER BY id")
    List<RefundPolicy> selectActive();

    @Insert("INSERT INTO refund_policies (name, policy_type, min_minutes_before_show, max_minutes_before_show, refund_percentage, flat_cancellation_fee, active, created_at, updated_at) VALUES (#{name}, #{policyType}, #{minMinutesBeforeShow}, #{maxMinutesBeforeShow}, #{refundPercentage}, #{flatCancellationFee}, #{active}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(RefundPolicy refundPolicy);
}
