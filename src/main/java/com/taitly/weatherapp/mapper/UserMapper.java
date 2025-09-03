package com.taitly.weatherapp.mapper;

import com.taitly.weatherapp.dto.UserRegistrationDto;
import com.taitly.weatherapp.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toEntity(UserRegistrationDto userRegistrationDto);

    UserRegistrationDto toDto(User user);
}
