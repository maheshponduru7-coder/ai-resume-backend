package com.mahesh.ai_resume_backend.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class JobDescriptionRequest {

    @NotBlank(message = "Resume text cannot be empty. Please upload or provide a resume with readable text.")
    @Size(max = 200000, message = "Resume text exceeds maximum allowed length of 200,000 characters.")
    private String resumeText;

    @Size(max = 50000, message = "Job description exceeds maximum allowed length of 50,000 characters.")
    private String jobDescription;

    public String getResumeText() {
        return resumeText;
    }

    public void setResumeText(String resumeText) {
        this.resumeText = resumeText;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }
}
