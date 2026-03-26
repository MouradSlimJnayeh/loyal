package com.kata.loyalty.api.mapper;

import com.kata.loyalty.api.dto.RedemptionLineResponse;
import com.kata.loyalty.domain.PointRedemption;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PointRedemptionMapper {
  @Mapping(target = "redemptionId", source = "id")
  @Mapping(target = "loyaltyPointId", source = "points.id")
  RedemptionLineResponse toLine(PointRedemption pr);
}

