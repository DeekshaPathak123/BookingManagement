package com.example.booking.service;

import com.example.booking.dto.CreateSessionRequest;
import com.example.booking.entity.Session;
import com.example.booking.repository.SessionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class SessionService {

    private final SessionRepository sessionRepository;

    public SessionService(SessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    public Session createSession(CreateSessionRequest request) {

        Session session = new Session();

        session.setOfferingId(request.getOfferingId());

        session.setStartTime(
                Instant.parse(request.getStartTime())
        );

        session.setEndTime(
                Instant.parse(request.getEndTime())
        );

        return sessionRepository.save(session);
    }

    public List<Session> getSessionsByOffering(Long offeringId) {

        return sessionRepository.findByOfferingId(offeringId);
    }
}