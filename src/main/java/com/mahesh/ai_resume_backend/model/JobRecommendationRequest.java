package com.mahesh.ai_resume_backend.model;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class JobRecommendationRequest {

    @Size(max = 200000, message = "Resume text exceeds maximum allowed length.")
    private String resumeText;

    @Positive(message = "Resume ID must be a positive number.")
    private Long resumeId;

    public JobRecommendationRequest() {
    }

    public JobRecommendationRequest(String resumeText) {
        this.resumeText = resumeText;
    }

    public JobRecommendationRequest(String resumeText, Long resumeId) {
        this.resumeText = resumeText;
        this.resumeId = resumeId;
    }

    public String getResumeText() {
        return resumeText;
    }

    public void setResumeText(String resumeText) {
        this.resumeText = resumeText;
    }

    public Long getResumeId() {
        return resumeId;
    }

    public void setResumeId(Long resumeId) {
        this.resumeId = resumeId;
    }
}
