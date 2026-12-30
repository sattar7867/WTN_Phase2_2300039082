package com.university.placement.drive.dto;

import com.university.placement.drive.entity.InterviewSchedule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class InterviewRequest {

    @NotNull(message = "Drive ID is required")
    private Long driveId;

    @NotNull(message = "Student ID is required")
    private Long studentId;

    private Long applicationId;

    @NotBlank(message = "Round name is required")
    private String roundName;

    @NotNull(message = "Interview type is required")
    private InterviewSchedule.InterviewType interviewType;

    @NotNull(message = "Scheduled date/time is required")
    private LocalDateTime scheduledAt;

    private InterviewSchedule.InterviewMode mode = InterviewSchedule.InterviewMode.ONLINE;

    @NotBlank(message = "Meeting link or venue is required")
    private String meetingLinkOrVenue;

    private String interviewerName;

    public Long getDriveId() { return driveId; }
    public void setDriveId(Long driveId) { this.driveId = driveId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }
    public String getRoundName() { return roundName; }
    public void setRoundName(String roundName) { this.roundName = roundName; }
    public InterviewSchedule.InterviewType getInterviewType() { return interviewType; }
    public void setInterviewType(InterviewSchedule.InterviewType interviewType) { this.interviewType = interviewType; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    public InterviewSchedule.InterviewMode getMode() { return mode; }
    public void setMode(InterviewSchedule.InterviewMode mode) { this.mode = mode; }
    public String getMeetingLinkOrVenue() { return meetingLinkOrVenue; }
    public void setMeetingLinkOrVenue(String meetingLinkOrVenue) { this.meetingLinkOrVenue = meetingLinkOrVenue; }
    public String getInterviewerName() { return interviewerName; }
    public void setInterviewerName(String interviewerName) { this.interviewerName = interviewerName; }
}
