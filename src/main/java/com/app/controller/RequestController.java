package com.app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.app.model.Request;
import com.app.repository.RequestRepository;

@RestController
@RequestMapping("/requests")
public class RequestController {

    private final RequestRepository requestRepository;

    public RequestController(RequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    @GetMapping
    public List<Request> all(@RequestParam(required = false) String recipientEmail) {
        if (recipientEmail != null && !recipientEmail.isBlank()) {
            return requestRepository.findByRecipientEmailIgnoreCase(recipientEmail);
        }
        return requestRepository.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Request create(@RequestBody Request request) {
        if (request.getStatus() == null || request.getStatus().isBlank()) {
            request.setStatus("REQUESTED");
        }
        return requestRepository.save(request);
    }

    @PutMapping("/{id}")
    public Request update(@PathVariable Long id, @RequestBody Request payload) {
        Request request = find(id);
        if (payload.getStatus() != null) {
            request.setStatus(payload.getStatus());
        }
        if (payload.getFeedback() != null) {
            request.setFeedback(payload.getFeedback());
        }
        return requestRepository.save(request);
    }

    @PutMapping("/{id}/status")
    public Request updateStatus(@PathVariable Long id, @RequestParam String status) {
        Request request = find(id);
        request.setStatus(status);
        return requestRepository.save(request);
    }

    @PutMapping("/{id}/feedback")
    public Request updateFeedback(@PathVariable Long id, @RequestParam String feedback) {
        Request request = find(id);
        request.setFeedback(feedback);
        return requestRepository.save(request);
    }

    private Request find(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found."));
    }
}
