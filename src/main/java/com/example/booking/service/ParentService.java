package com.example.booking.service;

import com.example.booking.dto.CreateParentRequest;
import com.example.booking.entity.Parent;
import com.example.booking.repository.ParentRepository;
import org.springframework.stereotype.Service;

@Service
public class ParentService {

    private final ParentRepository parentRepository;

    public ParentService(ParentRepository parentRepository) {
        this.parentRepository = parentRepository;
    }

    public Parent createParent(CreateParentRequest request) {

        Parent parent = new Parent();

        parent.setName(request.getName());
        parent.setTimezone(request.getTimezone());

        return parentRepository.save(parent);
    }
}