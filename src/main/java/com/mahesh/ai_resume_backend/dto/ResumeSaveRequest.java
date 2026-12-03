package com.mahesh.ai_resume_backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class ResumeSaveRequest {

    @Positive(message = "Resume ID must be a positive number")
    private Long id;

    @Size(max = 255, message = "Resume name must not exceed 255 characters")
    private String resumeName;

    @Size(max = 5000, message = "Skills field must not exceed 5000 characters")
    private String skills;

    @Size(max = 500000, message = "Resume builder data must not exceed 500000 characters")
    private String resumeData;

    @Min(value = 0, message = "ATS score must be between 0 and 100")
    @Max(value = 100, message = "ATS score must be between 0 and 100")
    private Integer atsScore;

    @Min(value = 0, message = "Match percentage must be between 0 and 100")
    @Max(value = 100, message = "Match percentage must be between 0 and 100")
    private Integer matchPercentage;

    public ResumeSaveRequest() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getResumeName() {
        return resumeName;
    }

    public void setResumeName(String resumeName) {
        this.resumeName = resumeName;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getResumeData() {
        return resumeData;
    }

    public void setResumeData(String resumeData) {
        this.resumeData = resumeData;
    }

    public Integer getAtsScore() {
        return atsScore;
    }

    public void setAtsScore(Integer atsScore) {
        this.atsScore = atsScore;
    }

    public Integer getMatchPercentage() {
        return matchPercentage;
    }

    public void setMatchPercentage(Integer matchPercentage) {
        this.matchPercentage = matchPercentage;
    }
}
