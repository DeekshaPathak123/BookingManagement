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

    @PostMapping
    public Offering createOffering(
            @Valid @RequestBody CreateOfferingRequest request,
            HttpServletRequest httpRequest) {

        return offeringService.createOffering(request);
    }

    @GetMapping
    public List<Offering> getOfferings() {
        return offeringService.getAllOfferings();
    }

    @GetMapping("/available")
    public List<OfferingDTO> getAvailableOfferings(
            @RequestParam String parentTimezone,
            @RequestParam Long parentId) {
        
        return offeringService.getAllOfferingsWithConvertedTimezone(parentTimezone, parentId);
    }

    @GetMapping("/{offeringId}/details")
    public OfferingDTO getOfferingDetails(
            @PathVariable Long offeringId,
            @RequestParam String parentTimezone,
            @RequestParam Long parentId) {
        
        return offeringService.getOfferingWithConvertedTimezone(offeringId, parentTimezone, parentId);
    }

    @GetMapping("/teacher/{teacherId}")
    public List<Offering> getTeacherOfferings(
            @PathVariable Long teacherId) {

        return offeringService.getTeacherOfferings(teacherId);
    }
}