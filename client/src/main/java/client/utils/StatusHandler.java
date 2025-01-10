package client.utils;

import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Controller;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.function.Predicate;

/// A class providing arguments for onStatus functions, as well as throwing ResponseStatusException.
/// As of now, it handles the following main codes:
/// HTTP 400 - Bad Request - used if a user provides an invalid request and/or item (empty name, bad id, etc.)
/// HTTP 403 - Forbidden - used if a user tries a forbidden action (for example, adding two notes with the same name)
/// HTTP 404 - Not Found - used if no connection can be established
/// HTTP 410 - Gone - used if a requested resource is not accessible anymore (most likely, gone). Perhaps, it should be purged from client as well
/// HTTP 500 - Internal Server Error - most likely means the violation of database constraints. Also used for situations where an error wasn't expected at all.
/// Corresponding predicates and Error Handlers are provided.
@Controller
public class StatusHandler {
    Predicate<HttpStatusCode> isBad(){
        return httpStatusCode -> httpStatusCode.value()==400;
    }

    Predicate<HttpStatusCode> isNotFound(){
        return httpStatusCode -> httpStatusCode.value()==410;
    }

    Predicate<HttpStatusCode> noConnection(){
        return httpStatusCode -> httpStatusCode.value()==404;
    }

    Predicate<HttpStatusCode> violatesConstraints(){
        return httpStatusCode -> httpStatusCode.value()==500 ||
                httpStatusCode.value()==403;
    }

    RestClient.ResponseSpec.ErrorHandler invalidNoteName(){
        return ((request, response) -> {
            throw new ResponseStatusException(HttpStatusCode.valueOf(400),
                    "The note has an empty name");
        });
    }

    RestClient.ResponseSpec.ErrorHandler noteNotFound(){
        return ((request, response) -> {
            throw new ResponseStatusException(HttpStatusCode.valueOf(410),
                    "The note you have specified is not found");
        });
    }

    RestClient.ResponseSpec.ErrorHandler sameNoteName(){
        return ((request, response) -> {
            throw new ResponseStatusException(HttpStatusCode.valueOf(403),
                    "A note with the specified name already exists");
        });
    }

    //Status Handlers for Collections

    RestClient.ResponseSpec.ErrorHandler invalidCollectionName(){
        return ((request, response) -> {
            throw new ResponseStatusException(HttpStatusCode.valueOf(400),
                    "The collection has an empty name");
        });
    }

    RestClient.ResponseSpec.ErrorHandler collectionNotFound(){
        return ((request, response) -> {
            throw new ResponseStatusException(HttpStatusCode.valueOf(410),
                    "The collection you have specified is not found");
        });
    }

    RestClient.ResponseSpec.ErrorHandler sameCollectionName(){
        return ((request, response) -> {
            throw new ResponseStatusException(HttpStatusCode.valueOf(403),
                    "A collection with the specified name already exists");
        });
    }

    // No connection

    RestClient.ResponseSpec.ErrorHandler failedConnection(){
        return ((request, response) -> {
            throw new ResponseStatusException(HttpStatusCode.valueOf(404),
                    "No connection was established. Check your Internet connection");
        });
    }

    // Unknown error

    RestClient.ResponseSpec.ErrorHandler unknownServerProblem(){
        return ((request, response) -> {
            throw new ResponseStatusException(HttpStatusCode.valueOf(500),
                    "Looks like a server is not doing well.\n" +
                            "We deny any responsibility!");
        });
    }

   ResponseStatusException failedConnectionException(){
        throw new ResponseStatusException(HttpStatusCode.valueOf(404),
                "No connection was established. Check your Internet connection");
    }
}
