package com.mahesh.ai_resume_backend.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ResumeCompareRequest {

    @NotBlank(message = "Original resume text cannot be empty. Please upload or provide the previous resume.")
    @Size(max = 200000, message = "Original resume text exceeds maximum allowed length.")
    private String oldResumeText;

    @NotBlank(message = "Updated resume text cannot be empty. Please upload or provide the updated resume.")
    @Size(max = 200000, message = "Updated resume text exceeds maximum allowed length.")
    private String newResumeText;

    @Size(max = 255, message = "Original resume name must not exceed 255 characters.")
    private String oldResumeName;

    @Size(max = 255, message = "Updated resume name must not exceed 255 characters.")
    private String newResumeName;

    @Size(max = 50000, message = "Job description exceeds maximum allowed length.")
    private String jobDescription;

    public ResumeCompareRequest() {
    }

    public ResumeCompareRequest(String oldResumeText, String newResumeText, String jobDescription) {
        this.oldResumeText = oldResumeText;
        this.newResumeText = newResumeText;
        this.jobDescription = jobDescription;
    }

    public String getOldResumeText() {
        return oldResumeText;
    }

    public void setOldResumeText(String oldResumeText) {
        this.oldResumeText = oldResumeText;
    }

    public String getNewResumeText() {
        return newResumeText;
    }

    public void setNewResumeText(String newResumeText) {
        this.newResumeText = newResumeText;
    }

    public String getOldResumeName() {
        return oldResumeName;
    }

    public void setOldResumeName(String oldResumeName) {
        this.oldResumeName = oldResumeName;
    }

    public String getNewResumeName() {
        return newResumeName;
    }

    public void setNewResumeName(String newResumeName) {
        this.newResumeName = newResumeName;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }
}
