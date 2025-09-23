package com.taitly.weatherapp.mapper;

import com.taitly.weatherapp.dto.LocationDto;
import com.taitly.weatherapp.model.Location;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LocationMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    Location toEntity(LocationDto locationDto);

    @Mapping(source = "id", target = "locationId")
    @Mapping(source = "latitude", target = "latitude")
    @Mapping(source = "longitude", target = "longitude")
    @Mapping(target = "country", ignore = true)
    @Mapping(target = "state", ignore = true)
    LocationDto toDto(Location location);
}
