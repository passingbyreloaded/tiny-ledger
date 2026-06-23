package com.ledger.app;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import spark.ExceptionHandler;
import spark.Request;

import java.util.Map;

import static com.ledger.app.ResourceHelper.*;
import static spark.Spark.exception;

public class ExceptionResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExceptionResource.class);

    public void register() {
        exception(IllegalArgumentException.class, badRequest());
        exception(AccountNotFoundException.class, notFound());
        exception(Exception.class, internalServerError());
    }

    private ExceptionHandler<RuntimeException> badRequest() {
        return (exception, request, response) -> {
            logHandled(request, BAD_REQUEST, exception);
            writeJson(response, BAD_REQUEST, Map.of("error", exception.getMessage()));
        };
    }

    private ExceptionHandler<AccountNotFoundException> notFound() {
        return (exception, request, response) -> {
            logHandled(request, NOT_FOUND, exception);
            writeJson(response, NOT_FOUND, Map.of("error", exception.getMessage()));
        };
    }

    private ExceptionHandler<Exception> internalServerError() {
        return (exception, request, response) -> {
            LOGGER.error("{} {} -> {}", request.requestMethod(), request.pathInfo(), INTERNAL_SERVER_ERROR, exception);
            writeJson(response, INTERNAL_SERVER_ERROR, Map.of("error", "Unexpected server error"));
        };
    }

    private void logHandled(Request request, int status, Exception exception) {
        LOGGER.warn(
                "{} {} -> {} ({})",
                request.requestMethod(),
                request.pathInfo(),
                status,
                exception.getMessage()
        );
    }
}
