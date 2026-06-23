package com.ledger.app;

import spark.Response;

import static com.ledger.app.JsonHelper.toJson;

public final class ResourceHelper {

    public static final int OK = 200;
    public static final int CREATED = 201;
    public static final int BAD_REQUEST = 400;
    public static final int NOT_FOUND = 404;
    public static final int INTERNAL_SERVER_ERROR = 500;

    private ResourceHelper() {
    }

    public static Object ok(Response response, Object body) {
        return json(response, OK, body);
    }

    public static Object created(Response response, Object body) {
        return json(response, CREATED, body);
    }

    public static Object json(Response response, int status, Object body) {
        response.status(status);
        response.type("application/json");
        return toJson(body);
    }

    public static void writeJson(Response response, int status, Object body) {
        response.status(status);
        response.type("application/json");
        response.body(toJson(body));
    }
}
