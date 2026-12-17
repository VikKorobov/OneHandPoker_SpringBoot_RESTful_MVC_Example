package com.korobov.onehandpoker.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import com.korobov.onehandpoker.utilities.IError;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTests {

    private static final String CASES = "com.korobov.onehandpoker.service.UserServiceTestCases#";
    private static final String USER_PATH = "/api/user/{userId}";
    private static final Long USER_ID = 1L;

    @Mock private RestClient restClient;
    @Mock private RestClient.RequestHeadersUriSpec<?> userRequest;
    @Mock private RestClient.RequestHeadersSpec<?> userRequestHeaders;
    @Mock private RestClient.ResponseSpec userResponse;

    @InjectMocks
    private UserService userService;

    @Test
    void exists_whenUserExists_thenReturnsSuccessResultWithTrue() {

        doReturn(userRequest).when(restClient).get();
        doReturn(userRequestHeaders).when(userRequest).uri(eq(USER_PATH), eq(USER_ID));
        doReturn(userResponse).when(userRequestHeaders).retrieve();
        when(userResponse.toBodilessEntity()).thenReturn(ResponseEntity.ok().build());

        var result = userService.exists(USER_ID);

        assertTrue(result.isSuccess());
        assertEquals(true, result.getSuccessData()); 
        verify(restClient, times(1)).get();
        verify(userRequest, times(1)).uri(eq(USER_PATH), eq(USER_ID));
        verify(userRequestHeaders, times(1)).retrieve();
        verify(userResponse, times(1)).toBodilessEntity();
        verifyNoMoreInteractions(restClient, userRequest, userRequestHeaders, userResponse);
    }

    @Test
    void exists_whenUserIsMissing_thenReturnsSuccessResultWithFalse() {

        doReturn(userRequest).when(restClient).get();
        doReturn(userRequestHeaders).when(userRequest).uri(eq(USER_PATH), eq(USER_ID));
        doReturn(userResponse).when(userRequestHeaders).retrieve();
        when(userResponse.toBodilessEntity()).thenThrow(notFound());

        var result = userService.exists(USER_ID);

        assertTrue(result.isSuccess());
        assertEquals(false, result.getSuccessData());    
        verify(restClient, times(1)).get();
        verify(userRequest, times(1)).uri(eq(USER_PATH), eq(USER_ID));
        verify(userRequestHeaders, times(1)).retrieve();
        verify(userResponse, times(1)).toBodilessEntity();
        verifyNoMoreInteractions(restClient, userRequest, userRequestHeaders, userResponse);
    }

    @ParameterizedTest
    @MethodSource(CASES + "verificationFailures")
    void exists_whenVerificationFails_thenReturnsFailureResultWithExpectedError(
        RuntimeException clientFailure,
        IError expectedError
    ) {

        doReturn(userRequest).when(restClient).get();
        doReturn(userRequestHeaders).when(userRequest).uri(eq(USER_PATH), eq(USER_ID));
        doReturn(userResponse).when(userRequestHeaders).retrieve();
        when(userResponse.toBodilessEntity()).thenThrow(clientFailure);

        var result = userService.exists(USER_ID);

        assertTrue(result.isFailure());
        assertEquals(expectedError, result.getFailureData());
        assertEquals(expectedError.getMessage(), result.getFailureData().getMessage()); 
        verify(restClient, times(1)).get();
        verify(userRequest, times(1)).uri(eq(USER_PATH), eq(USER_ID));
        verify(userRequestHeaders, times(1)).retrieve();
        verify(userResponse, times(1)).toBodilessEntity();
        verifyNoMoreInteractions(restClient, userRequest, userRequestHeaders, userResponse);
    }

    private static HttpClientErrorException notFound() {

        return HttpClientErrorException.create(
            HttpStatus.NOT_FOUND,
            "Not Found",
            HttpHeaders.EMPTY,
            new byte[0],
            null
        );
    }
}
