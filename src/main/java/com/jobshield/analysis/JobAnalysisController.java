package com.jobshield.analysis;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analyze")
public class JobAnalysisController {

	private final JobAnalysisService analysisService;

	public JobAnalysisController(JobAnalysisService analysisService) {
		this.analysisService = analysisService;
	}

	@PostMapping
	public JobAnalysisResponse analyze(@Valid @RequestBody JobAnalysisRequest request) {
		return analysisService.analyze(request.description());
	}
}
