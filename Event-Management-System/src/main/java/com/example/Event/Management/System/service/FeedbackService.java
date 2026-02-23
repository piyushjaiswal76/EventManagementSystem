package com.example.Event.Management.System.service;

import com.example.Event.Management.System.dto.FeedbackRequest;
import com.example.Event.Management.System.dto.FeedbackResponse;

import java.util.List;

public interface FeedbackService {

    FeedbackResponse addFeedback(Long eventId, FeedbackRequest request, String userEmail);

    List<FeedbackResponse> getFeedbackForEvent(Long eventId);
}

