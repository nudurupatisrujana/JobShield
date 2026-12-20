package com.jobshield.analysis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class JobAnalysisServiceTests {

	private final JobAnalysisService analysisService = new JobAnalysisService();

	@Test
	void ordinaryDescriptionHasNoWarningSignals() {
		JobAnalysisResponse result = analysisService.analyze(
				"We are hiring a customer support specialist. Apply through our company careers page.");

		assertEquals(0, result.riskScore());
		assertEquals("No signals", result.riskLevel());
		assertTrue(result.indicators().isEmpty());
	}

	@Test
	void detectsRegistrationFeesAndAdvancePaymentsWithoutCaseSensitivity() {
		JobAnalysisResponse result = analysisService.analyze(
				"Applicants MUST PAY a registration fee. An advance payment is also required.");

		assertEquals(70, result.riskScore());
		assertEquals(2, result.indicators().size());
	}

	@Test
	void detectsGuaranteedOffersAndHighPressureLanguage() {
		JobAnalysisResponse result = analysisService.analyze(
				"Guaranteed job offer - act now, limited vacancies.");

		assertEquals(40, result.riskScore());
		assertEquals(2, result.indicators().size());
	}

	@Test
	void capsRiskScoreAtOneHundredAndExplainsThatItIsNotProof() {
		JobAnalysisResponse result = analysisService.analyze(
				"Pay a registration fee and an advance payment. Guaranteed job offer. No interview required.");

		assertEquals(100, result.riskScore());
		assertEquals("High", result.riskLevel());
		assertTrue(result.notice().contains("not proof"));
	}

	@Test
	void doesNotFlagExplicitlyWaivedFeesOrPayments() {
		JobAnalysisResponse result = analysisService.analyze(
				"No registration fee is required. An advance payment is not required.");

		assertEquals(0, result.riskScore());
		assertTrue(result.indicators().isEmpty());
	}
}
