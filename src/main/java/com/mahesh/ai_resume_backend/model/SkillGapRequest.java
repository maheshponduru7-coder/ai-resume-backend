package com.mahesh.ai_resume_backend.model;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class SkillGapRequest {

    @Size(max = 200000, message = "Resume text exceeds maximum allowed length.")
    private String resumeText;

    @Size(max = 100, message = "Target role must not exceed 100 characters.")
    private String targetRole;

    @Positive(message = "Resume ID must be a positive number.")
    private Long resumeId;

    public SkillGapRequest() {
    }

    public SkillGapRequest(String resumeText, String targetRole) {
        this.resumeText = resumeText;
        this.targetRole = targetRole;
    }

    public SkillGapRequest(String resumeText, String targetRole, Long resumeId) {
        this.resumeText = resumeText;
        this.targetRole = targetRole;
        this.resumeId = resumeId;
    }

    public String getResumeText() {
        return resumeText;
    }

    public void setResumeText(String resumeText) {
        this.resumeText = resumeText;
    }

    public String getTargetRole() {
        return targetRole;
    }

    public void setTargetRole(String targetRole) {
        this.targetRole = targetRole;
    }

    public Long getResumeId() {
        return resumeId;
    }

    public void setResumeId(Long resumeId) {
        this.resumeId = resumeId;
    }
}
