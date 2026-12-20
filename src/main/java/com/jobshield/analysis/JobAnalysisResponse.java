package com.jobshield.analysis;

import java.util.List;

public record JobAnalysisResponse(
		int riskScore,
		String riskLevel,
		String notice,
		List<SuspiciousIndicator> indicators) {
}
