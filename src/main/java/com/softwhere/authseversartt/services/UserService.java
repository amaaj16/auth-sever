package com.softwhere.authseversartt.services;

import com.softwhere.authseversartt.dtos.UserDto;

import java.util.List;

public interface UserService {

    int migrateUsersFromSqlToMongo(List<UserDto> users);
}
