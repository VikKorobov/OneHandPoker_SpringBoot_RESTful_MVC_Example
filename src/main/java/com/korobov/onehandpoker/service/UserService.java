package com.korobov.onehandpoker.service;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.korobov.onehandpoker.utilities.IError;
import com.korobov.onehandpoker.utilities.Result;

public class UserService implements IUserService {

    private static final String USER_PATH = "/api/user/{userId}";

    private final RestClient restClient;

    public UserService(RestClient restClient) {

        this.restClient = restClient;
    }

    @Override
    public Result<Boolean, IError> exists(Long userId) {

        try {

            restClient.get()
                .uri(USER_PATH, userId)
                .retrieve()
                .toBodilessEntity();

            return Result.success(true);
        }
        catch (HttpClientErrorException.NotFound exception) {

            return Result.success(false);
        }
        catch (RestClientException exception) {

            return Result.failure(EServiceError.VERIFICATION_FAILED);
        }
    }
}
