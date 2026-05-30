package com.example.booking.controller;

import com.example.booking.dto.CreateOfferingRequest;
import com.example.booking.dto.OfferingDTO;
import com.example.booking.entity.Offering;
import com.example.booking.service.OfferingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/offerings")
@CrossOrigin(origins = "*")
public class OfferingController {

    private final OfferingService offeringService;

    public OfferingController(OfferingService offeringService) {
        this.offeringService = offeringService;
    }

    // ---------------- CREATE OFFERING ----------------
    @PostMapping
    public Offering createOffering(
            @Valid @RequestBody CreateOfferingRequest request,
            HttpServletRequest httpRequest) {

        return offeringService.createOffering(request);
    }

    // ---------------- GET ALL OFFERINGS ----------------
    @GetMapping
    public List<Offering> getAllOfferings() {
        return offeringService.getAllOfferings();
    }

    // ---------------- GET OFFERING BY ID ----------------
    @GetMapping("/{offeringId}")
    public Offering getOfferingById(@PathVariable Long offeringId) {
        return offeringService.getOfferingById(offeringId);
    }

    // ---------------- TEACHER OFFERINGS ----------------
    @GetMapping("/teacher/{teacherId}")
    public List<Offering> getTeacherOfferings(@PathVariable Long teacherId) {
        return offeringService.getTeacherOfferings(teacherId);
    }

    // ---------------- AVAILABLE OFFERINGS (TIMEZONE CONVERTED) ----------------
    @GetMapping("/available")
    public List<OfferingDTO> getAvailableOfferings(
            @RequestParam String parentTimezone,
            @RequestParam Long parentId) {

        return offeringService.getAllOfferingsWithConvertedTimezone(parentTimezone, parentId);
    }

    // ---------------- SINGLE OFFERING DETAILS ----------------
    @GetMapping("/{offeringId}/details")
    public OfferingDTO getOfferingDetails(
            @PathVariable Long offeringId,
            @RequestParam String parentTimezone,
            @RequestParam Long parentId) {

        return offeringService.getOfferingWithConvertedTimezone(
                offeringId,
                parentTimezone,
                parentId
        );
    }

    // ---------------- DELETE OFFERING ----------------
    @DeleteMapping("/{offeringId}")
    public String deleteOffering(@PathVariable Long offeringId) {
        offeringService.deleteOffering(offeringId);
        return "Offering deleted successfully";
    }
}