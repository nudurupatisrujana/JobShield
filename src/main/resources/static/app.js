"use strict";

const form = document.querySelector("#analysis-form");
const descriptionInput = document.querySelector("#job-description");
const analyzeButton = document.querySelector("#analyze-button");
const buttonLabel = analyzeButton.querySelector(".button-label");
const characterCount = document.querySelector("#character-count");
const formError = document.querySelector("#form-error");
const resultsSection = document.querySelector("#results");
const clearResultsButton = document.querySelector("#clear-results");
const scoreGauge = document.querySelector("#score-gauge");
const riskScore = document.querySelector("#risk-score");
const riskLevel = document.querySelector("#risk-level");
const resultSummary = document.querySelector("#result-summary");
const resultNotice = document.querySelector("#result-notice");
const indicatorList = document.querySelector("#indicator-list");

descriptionInput.addEventListener("input", () => {
	characterCount.textContent = `${descriptionInput.value.length.toLocaleString()} / 10,000`;
	formError.hidden = true;
});

clearResultsButton.addEventListener("click", () => {
	resultsSection.hidden = true;
	indicatorList.replaceChildren();
	descriptionInput.focus();
});

form.addEventListener("submit", async (event) => {
	event.preventDefault();
	formError.hidden = true;
	resultsSection.hidden = true;
	indicatorList.replaceChildren();

	const description = descriptionInput.value.trim();
	if (!description) {
		showError("Please paste a job description before starting the analysis.");
		descriptionInput.focus();
		return;
	}

	analyzeButton.disabled = true;
	buttonLabel.textContent = "Checking the posting...";

	try {
		const response = await fetch("/api/analyze", {
			method: "POST",
			headers: { "Content-Type": "application/json" },
			body: JSON.stringify({ description })
		});
		const data = await response.json();

		if (!response.ok) {
			throw new Error(data.detail || data.message || "The analysis could not be completed. Please try again.");
		}

		showResults(data);
	} catch (error) {
		showError(error instanceof Error
			? error.message
			: "The analysis could not be completed. Please try again.");
	} finally {
		analyzeButton.disabled = false;
		buttonLabel.textContent = "Analyze job posting";
	}
});

function showResults(data) {
	const score = Math.max(0, Math.min(100, Number(data.riskScore) || 0));
	const level = typeof data.riskLevel === "string" ? data.riskLevel : "Review";

	riskScore.textContent = String(score);
	riskLevel.textContent = level;
	resultSummary.textContent = summaryFor(score);
	resultNotice.textContent = data.notice || "This score reflects warning signs only, not proof that a job is fraudulent.";
	scoreGauge.style.setProperty("--score", `${score}%`);
	scoreGauge.dataset.level = level.toLowerCase();
	scoreGauge.setAttribute("aria-label", `Risk score ${score} out of 100, ${level}`);

	const indicators = Array.isArray(data.indicators) ? data.indicators : [];
	if (indicators.length === 0) {
		const emptyMessage = document.createElement("li");
		emptyMessage.className = "empty-indicators";
		emptyMessage.textContent = "No configured warning signs matched this description. A clear result does not guarantee that the job is legitimate.";
		indicatorList.append(emptyMessage);
	} else {
		for (const indicator of indicators) {
			indicatorList.append(createIndicator(indicator));
		}
	}

	resultsSection.hidden = false;
	resultsSection.scrollIntoView({ behavior: "smooth", block: "nearest" });
}

function createIndicator(indicator) {
	const item = document.createElement("li");
	item.className = "indicator-item";

	const bullet = document.createElement("span");
	bullet.className = "indicator-bullet";
	bullet.setAttribute("aria-hidden", "true");

	const content = document.createElement("div");
	const title = document.createElement("h5");
	title.textContent = indicator.title || "Warning sign";
	const explanation = document.createElement("p");
	explanation.textContent = indicator.explanation || "Review this wording before proceeding.";
	content.append(title, explanation);

	const points = document.createElement("span");
	points.className = "indicator-points";
	points.textContent = `+${Number(indicator.points) || 0} pts`;

	item.append(bullet, content, points);
	return item;
}

function summaryFor(score) {
	if (score === 0) {
		return "No configured warning signs were found in the text you provided.";
	}
	if (score < 30) {
		return "A few details deserve a closer look before you proceed.";
	}
	if (score < 60) {
		return "Review these signals and independently verify the employer.";
	}
	return "Several warning signs were found. Pause and verify the details independently.";
}

function showError(message) {
	formError.textContent = message;
	formError.hidden = false;
}
