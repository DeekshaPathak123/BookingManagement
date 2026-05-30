package com.example.booking.controller;

import com.example.booking.dto.CreateSessionRequest;
import com.example.booking.entity.Session;
import com.example.booking.service.SessionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sessions")
@CrossOrigin(origins = "*")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping
    public Session createSession(
            @Valid @RequestBody CreateSessionRequest request) {

        return sessionService.createSession(request);
    }

    @GetMapping("/offering/{offeringId}")
    public List<Session> getSessions(
            @PathVariable Long offeringId) {

        return sessionService.getSessionsByOffering(offeringId);
    }
}