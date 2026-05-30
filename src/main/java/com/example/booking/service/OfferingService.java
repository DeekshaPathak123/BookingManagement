//package com.example.booking.service;
//
//import com.example.booking.dto.CreateOfferingRequest;
//import com.example.booking.dto.OfferingDTO;
//import com.example.booking.dto.SessionDTO;
//import com.example.booking.entity.Booking;
//import com.example.booking.entity.Offering;
//import com.example.booking.entity.Session;
//import com.example.booking.repository.BookingRepository;
//import com.example.booking.repository.OfferingRepository;
//import com.example.booking.repository.SessionRepository;
//import com.example.booking.util.TimezoneUtil;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Service
//public class OfferingService {
//
//    private final OfferingRepository offeringRepository;
//    private final SessionRepository sessionRepository;
//    private final BookingRepository bookingRepository;
//
//    public OfferingService(OfferingRepository offeringRepository, SessionRepository sessionRepository, BookingRepository bookingRepository) {
//        this.offeringRepository = offeringRepository;
//        this.sessionRepository = sessionRepository;
//        this.bookingRepository = bookingRepository;
//    }
//
//    public Offering createOffering(CreateOfferingRequest request) {
//        Offering offering = new Offering();
//        offering.setCourseId(request.getCourseId());
//        offering.setTeacherId(request.getTeacherId());
//        offering.setName(request.getName());
//        offering.setTimezone(request.getTimezone());
//
//        return offeringRepository.save(offering);
//    }
//
//    public List<Offering> getTeacherOfferings(Long teacherId) {
//        return offeringRepository.findByTeacherId(teacherId);
//    }
//
//    public List<Offering> getAllOfferings() {
//        return offeringRepository.findAll();
//    }
//
//    public OfferingDTO getOfferingWithConvertedTimezone(Long offeringId, String parentTimezone, Long parentId) {
//        Offering offering = offeringRepository.findById(offeringId)
//                .orElse(null);
//        
//        if (offering == null) {
//            return null;
//        }
//
//        OfferingDTO dto = new OfferingDTO();
//        dto.setId(offering.getId());
//        dto.setCourseId(offering.getCourseId());
//        dto.setTeacherId(offering.getTeacherId());
//        dto.setName(offering.getName());
//        dto.setTimezone(offering.getTimezone());
//
//        // Check if already booked
//        List<Booking> bookings = bookingRepository.findByParentId(parentId);
//        boolean isBooked = bookings.stream()
//                .anyMatch(b -> b.getOfferingId().equals(offeringId));
//        dto.setIsBooked(isBooked);
//
//        // Get sessions and convert to parent's timezone
//        List<Session> sessions = sessionRepository.findByOfferingId(offeringId);
//        List<SessionDTO> sessionDTOs = sessions.stream()
//                .map(session -> {
//                    SessionDTO sessionDTO = new SessionDTO();
//                    sessionDTO.setId(session.getId());
//                    sessionDTO.setOfferingId(session.getOfferingId());
//                    sessionDTO.setStartTime(session.getStartTime());
//                    sessionDTO.setEndTime(session.getEndTime());
//                    
//                    // Convert to parent's timezone
//                    sessionDTO.setStartTimeInTimezone(
//                        TimezoneUtil.formatDateInTimezone(session.getStartTime(), parentTimezone)
//                    );
//                    sessionDTO.setEndTimeInTimezone(
//                        TimezoneUtil.formatDateInTimezone(session.getEndTime(), parentTimezone)
//                    );
//                    
//                    return sessionDTO;
//                })
//                .collect(Collectors.toList());
//
//        dto.setSessions(sessionDTOs);
//        return dto;
//    }
//
//    public List<OfferingDTO> getAllOfferingsWithConvertedTimezone(String parentTimezone, Long parentId) {
//        List<Offering> offerings = getAllOfferings();
//        return offerings.stream()
//                .map(offering -> getOfferingWithConvertedTimezone(offering.getId(), parentTimezone, parentId))
//                .collect(Collectors.toList());
//    }
//}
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

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OfferingService {

    private final OfferingRepository offeringRepository;
    private final SessionRepository sessionRepository;
    private final BookingRepository bookingRepository;
    private final CourseRepository courseRepository;

    public OfferingService(OfferingRepository offeringRepository,
                           SessionRepository sessionRepository,
                           BookingRepository bookingRepository,
                           CourseRepository courseRepository) {
        this.offeringRepository = offeringRepository;
        this.sessionRepository = sessionRepository;
        this.bookingRepository = bookingRepository;
        this.courseRepository = courseRepository;
    }

    // ---------------- CREATE OFFERING ----------------
    public Offering createOffering(CreateOfferingRequest request) {

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new RuntimeException("Course not found"));

        Offering offering = new Offering();
        offering.setCourse(course);
        offering.setTeacherId(request.getTeacherId());
        offering.setName(request.getName());
        offering.setTimezone(request.getTimezone());

        return offeringRepository.save(offering);
    }

    // ---------------- TEACHER OFFERINGS ----------------
    public List<Offering> getTeacherOfferings(Long teacherId) {
        return offeringRepository.findByTeacherId(teacherId);
    }

    // ---------------- ALL OFFERINGS ----------------
    public List<Offering> getAllOfferings() {
        return offeringRepository.findAll();
    }

    // ---------------- SINGLE OFFERING (TIMEZONE CONVERSION) ----------------
    public OfferingDTO getOfferingWithConvertedTimezone(Long offeringId,
                                                         String parentTimezone,
                                                         Long parentId) {

        Offering offering = offeringRepository.findById(offeringId)
                .orElseThrow(() -> new RuntimeException("Offering not found"));

        OfferingDTO dto = new OfferingDTO();
        dto.setId(offering.getId());
        dto.setCourseId(offering.getCourse().getId());
        dto.setTeacherId(offering.getTeacherId());
        dto.setName(offering.getName());
        dto.setTimezone(offering.getTimezone());

        // ---------------- CHECK BOOKING ----------------
        List<Booking> bookings = bookingRepository.findByParentId(parentId);

        boolean isBooked = bookings.stream()
                .anyMatch(b -> b.getOfferingId().equals(offeringId));

        dto.setIsBooked(isBooked);

        // ---------------- SESSIONS + TIMEZONE CONVERSION ----------------
        List<Session> sessions = sessionRepository.findByOfferingId(offeringId);

        List<SessionDTO> sessionDTOs = sessions.stream()
                .map(session -> {
                    SessionDTO sessionDTO = new SessionDTO();
                    sessionDTO.setId(session.getId());
                    sessionDTO.setOfferingId(session.getOfferingId());
                    sessionDTO.setStartTime(session.getStartTime());
                    sessionDTO.setEndTime(session.getEndTime());

                    sessionDTO.setStartTimeInTimezone(
                            TimezoneUtil.formatDateInTimezone(session.getStartTime(), parentTimezone)
                    );

                    sessionDTO.setEndTimeInTimezone(
                            TimezoneUtil.formatDateInTimezone(session.getEndTime(), parentTimezone)
                    );

                    return sessionDTO;
                })
                .collect(Collectors.toList());

        dto.setSessions(sessionDTOs);

        return dto;
    }

    // ---------------- ALL OFFERINGS FOR PARENT ----------------
    public List<OfferingDTO> getAllOfferingsWithConvertedTimezone(String parentTimezone,
                                                                   Long parentId) {

        return offeringRepository.findAll()
                .stream()
                .map(offering -> getOfferingWithConvertedTimezone(
                        offering.getId(),
                        parentTimezone,
                        parentId
                ))
                .collect(Collectors.toList());
    }
}