package com.jobshield.analysis;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JobAnalysisRequest(
		@NotBlank(message = "Please enter a job description.")
		@Size(max = 10000, message = "Job descriptions must be 10,000 characters or fewer.")
		String description) {
}
