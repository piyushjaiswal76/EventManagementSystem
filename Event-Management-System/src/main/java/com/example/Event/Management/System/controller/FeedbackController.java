package com.example.Event.Management.System.controller;

import com.example.Event.Management.System.dto.FeedbackRequest;
import com.example.Event.Management.System.dto.FeedbackResponse;
import com.example.Event.Management.System.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping("/events/{eventId}")
    public ResponseEntity<FeedbackResponse> addFeedback(@PathVariable Long eventId,
                                                        @Valid @RequestBody FeedbackRequest request,
                                                        @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(feedbackService.addFeedback(eventId, request, userDetails.getUsername()));
    }

    @GetMapping("/events/{eventId}")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackForEvent(@PathVariable Long eventId) {
        return ResponseEntity.ok(feedbackService.getFeedbackForEvent(eventId));
    }
}

