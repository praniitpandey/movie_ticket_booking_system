package com.pranit.dmg_assignment.movie_ticket_booking_system.controller;

import org.springframework.http.ResponseEntity;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

final class ApiResponseFactory {

    private ApiResponseFactory() {
    }

    static ResponseEntity<Map<String, Object>> ok(String resource, String action) {
        return ResponseEntity.ok(body(resource, action));
    }

    static ResponseEntity<Map<String, Object>> created(String location, String resource, String action) {
        return ResponseEntity.created(URI.create(location)).body(body(resource, action));
    }

    static ResponseEntity<Map<String, Object>> accepted(String resource, String action) {
        return ResponseEntity.accepted().body(body(resource, action));
    }

    private static Map<String, Object> body(String resource, String action) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resource", resource);
        response.put("action", action);
        response.put("message", "Controller contract is ready. Service implementation will provide data.");
        return response;
    }
}
