package com.example.booking.controller;

import com.example.booking.dto.CreateParentRequest;
import com.example.booking.entity.Parent;
import com.example.booking.service.ParentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/parents")
@CrossOrigin(origins = "*")
public class ParentController {

    private final ParentService parentService;

    public ParentController(ParentService parentService) {
        this.parentService = parentService;
    }

    @PostMapping
    public Parent createParent(
            @Valid @RequestBody CreateParentRequest request) {

        return parentService.createParent(request);
    }
}