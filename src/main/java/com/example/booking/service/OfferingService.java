package com.example.booking.service;

import com.example.booking.dto.CreateOfferingRequest;
import com.example.booking.dto.OfferingDTO;
import com.example.booking.dto.SessionDTO;
import com.example.booking.entity.Booking;
import com.example.booking.entity.Course;
import com.example.booking.entity.Offering;
import com.example.booking.entity.Session;
import com.example.booking.repository.BookingRepository;
import com.example.booking.repository.CourseRepository;
import com.example.booking.repository.OfferingRepository;
import com.example.booking.repository.SessionRepository;
import com.example.booking.util.TimezoneUtil;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OfferingService {

    private final OfferingRepository offeringRepository;
    private final CourseRepository courseRepository;
    private final SessionRepository sessionRepository;
    private final BookingRepository bookingRepository;

    public OfferingService(OfferingRepository offeringRepository,
                           CourseRepository courseRepository,
                           SessionRepository sessionRepository,
                           BookingRepository bookingRepository) {

        this.offeringRepository = offeringRepository;
        this.courseRepository = courseRepository;
        this.sessionRepository = sessionRepository;
        this.bookingRepository = bookingRepository;
    }

    // ---------------- CREATE OFFERING ----------------
    public Offering createOffering(CreateOfferingRequest request) {

        if (request.getCourseId() == null) {
            throw new RuntimeException("courseId is required");
        }

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new RuntimeException(
                        "Course not found with id: " + request.getCourseId()
                ));

        Offering offering = new Offering();
        offering.setCourse(course);
        offering.setTeacherId(request.getTeacherId());
        offering.setName(request.getName());
        offering.setTimezone(request.getTimezone());

        return offeringRepository.save(offering);
    }

    // ---------------- GET ALL OFFERINGS ----------------
    public List<Offering> getAllOfferings() {
        return offeringRepository.findAll();
    }

    // ---------------- GET BY ID ----------------
    public Offering getOfferingById(Long id) {
        return offeringRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Offering not found"));
    }

    // ---------------- TEACHER OFFERINGS ----------------
    public List<Offering> getTeacherOfferings(Long teacherId) {
        return offeringRepository.findByTeacherId(teacherId);
    }

    // ---------------- DELETE OFFERING ----------------
    public void deleteOffering(Long id) {
        offeringRepository.deleteById(id);
    }

    // ---------------- SINGLE OFFERING WITH TIMEZONE ----------------
    public OfferingDTO getOfferingWithConvertedTimezone(Long offeringId,
                                                         String parentTimezone,
                                                         Long parentId) {

        Offering offering = offeringRepository.findById(offeringId)
                .orElseThrow(() -> new RuntimeException("Offering not found"));

        String timezone = (parentTimezone == null || parentTimezone.isEmpty())
                ? "UTC"
                : parentTimezone;

        OfferingDTO dto = new OfferingDTO();
        dto.setId(offering.getId());
        dto.setCourseId(offering.getCourse().getId());
        dto.setTeacherId(offering.getTeacherId());
        dto.setName(offering.getName());
        dto.setTimezone(offering.getTimezone());

        // ---------------- BOOKING CHECK ----------------
        List<Booking> bookings = bookingRepository.findByParentId(parentId);
        if (bookings == null) bookings = new ArrayList<>();

        boolean isBooked = bookings.stream()
                .anyMatch(b -> b.getOfferingId().equals(offeringId));

        dto.setIsBooked(isBooked);

        // ---------------- SESSIONS ----------------
        List<Session> sessions = sessionRepository.findByOfferingId(offeringId);
        if (sessions == null) sessions = new ArrayList<>();

        List<SessionDTO> sessionDTOs = sessions.stream()
                .map(session -> {
                    SessionDTO s = new SessionDTO();
                    s.setId(session.getId());
                    s.setOfferingId(session.getOfferingId());
                    s.setStartTime(session.getStartTime());
                    s.setEndTime(session.getEndTime());

                    try {
                        s.setStartTimeInTimezone(
                                TimezoneUtil.formatDateInTimezone(session.getStartTime(), timezone)
                        );
                        s.setEndTimeInTimezone(
                                TimezoneUtil.formatDateInTimezone(session.getEndTime(), timezone)
                        );
                    } catch (Exception e) {
                        s.setStartTimeInTimezone("INVALID TIMEZONE");
                        s.setEndTimeInTimezone("INVALID TIMEZONE");
                    }

                    return s;
                })
                .collect(Collectors.toList());

        dto.setSessions(sessionDTOs);

        return dto;
    }

    // ---------------- ALL OFFERINGS FOR PARENT ----------------
    public List<OfferingDTO> getAllOfferingsWithConvertedTimezone(String parentTimezone,
                                                                   Long parentId) {

        String timezone = (parentTimezone == null || parentTimezone.isEmpty())
                ? "UTC"
                : parentTimezone;

        return offeringRepository.findAll()
                .stream()
                .map(o -> {
                    try {
                        return getOfferingWithConvertedTimezone(
                                o.getId(),
                                timezone,
                                parentId
                        );
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(o -> o != null)
                .collect(Collectors.toList());
    }
}