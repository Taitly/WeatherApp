package com.taitly.weatherapp.mapper;

import com.taitly.weatherapp.dto.UserRegistrationDto;
import com.taitly.weatherapp.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toUser(UserRegistrationDto userRegistrationDto);

    UserRegistrationDto toUserRegistrationDto(User user);
}
