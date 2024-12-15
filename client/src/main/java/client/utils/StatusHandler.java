package client.utils;

import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Controller;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.function.Predicate;

/// A class providing arguments for onStatus functions.
/// As of now, it handles the following main codes:
/// HTTP 400 - Bad Request - used if a user provides an invalid request and/or item (empty name, bad id, etc.)
/// HTTP 403 - Forbidden - used if a user tries a forbidden action (for example, adding two notes with the same name)
/// HTTP 404 - Not Found - used if a requested item is not found
/// Corresponding predicates and Error Handlers are provided.
@Controller
public class StatusHandler {
    Predicate<HttpStatusCode> isBad(){
        return httpStatusCode -> httpStatusCode.value()==400;
    }

    Predicate<HttpStatusCode> isNotFound(){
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
            throw new ResponseStatusException(HttpStatusCode.valueOf(404),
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
            throw new ResponseStatusException(HttpStatusCode.valueOf(404),
                    "The collection you have specified is not found");
        });
    }

    RestClient.ResponseSpec.ErrorHandler sameCollectionName(){
        return ((request, response) -> {
            throw new ResponseStatusException(HttpStatusCode.valueOf(403),
                    "A collection with the specified name already exists");
        });
    }

}
