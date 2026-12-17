package com.korobov.onehandpoker.service;

import org.springframework.web.client.RestClient;

import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

public class UserService implements IUserService {

    public UserService(RestClient restClient) {

    }

    @Override
    public Result<Boolean, IError> exists(Long userId) {

        throw new UnsupportedOperationException("Unimplemented method 'exists'");
    }
}
