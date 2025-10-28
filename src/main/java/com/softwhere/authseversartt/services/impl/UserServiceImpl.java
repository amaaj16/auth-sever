package com.softwhere.authseversartt.services.impl;

import com.softwhere.authseversartt.dtos.UserDto;
import com.softwhere.authseversartt.services.UserService;

import java.util.List;

public class UserServiceImpl implements UserService {

    @Override
    public int migrateUsersFromSqlToMongo(List<UserDto> users) {
        return 0;
    }
}
