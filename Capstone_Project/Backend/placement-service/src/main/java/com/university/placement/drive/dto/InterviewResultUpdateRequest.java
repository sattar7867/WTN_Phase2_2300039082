package com.university.placement.drive.dto;

import com.university.placement.drive.entity.InterviewSchedule;
import jakarta.validation.constraints.NotNull;

public class InterviewResultUpdateRequest {

    @NotNull(message = "Interview status is required")
    private InterviewSchedule.InterviewStatus status;

    @NotNull(message = "Interview result is required")
    private InterviewSchedule.InterviewResult result;

    private String feedback;

    public InterviewSchedule.InterviewStatus getStatus() { return status; }
    public void setStatus(InterviewSchedule.InterviewStatus status) { this.status = status; }
    public InterviewSchedule.InterviewResult getResult() { return result; }
    public void setResult(InterviewSchedule.InterviewResult result) { this.result = result; }
    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
}
