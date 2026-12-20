package com.jobshield.analysis;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

@Service
public class JobAnalysisService {

	private static final String NOTICE =
			"This score reflects warning signs only. It is not proof that a job is fraudulent.";

	private static final Pattern PAYMENT_NEGATION = Pattern.compile(
			"\\b(?:no|not|never|without|does\\s+not\\s+require|doesn't\\s+require|do\\s+not\\s+require|don't\\s+require)\\b",
			Pattern.CASE_INSENSITIVE);
	private static final Pattern NEGATION_AFTER_PAYMENT = Pattern.compile(
			"^\\s*(?:(?:is|are)\\s+)?(?:not\\s+(?:required|needed|mandatory|due)|(?:isn't|aren't)\\s+(?:required|needed|mandatory|due))\\b",
			Pattern.CASE_INSENSITIVE);

	private static final List<Rule> RULES = List.of(
			new Rule(
					"Registration or application fee",
					Pattern.compile(
							"\\b(?:(?:must|have\\s+to|need\\s+to)\\s+)?(?:pay|send|submit|transfer)\\s+(?:(?:a|an|the)\\s+)?(?:registration|application|recruitment|placement)\\s+(?:fees?|charges?)\\b"
									+ "|\\b(?:registration|application|recruitment|placement)\\s+(?:fees?|charges?)\\s+(?:(?:is|are)\\s+)?(?:required|mandatory|due)\\b",
							Pattern.CASE_INSENSITIVE),
					35,
					"Legitimate employers generally do not ask applicants to pay registration or application fees.",
					true),
			new Rule(
					"Advance payment or deposit",
					Pattern.compile(
							"\\b(?:advance\\s+payments?|upfront\\s+(?:payments?|fees?)|pay\\s+in\\s+advance|advance\\s+fees?|deposit\\s+(?:(?:is|are)\\s+)?(?:required|mandatory|due))\\b"
									+ "|\\b(?:pay|send|transfer)\\s+(?:(?:a|an|the)\\s+)?deposit\\b",
							Pattern.CASE_INSENSITIVE),
					35,
					"The posting refers to an upfront payment or deposit. Verify any requested payment independently.",
					true),
			new Rule(
					"Guaranteed job offer",
					Pattern.compile(
							"\\b(?:guaranteed\\s+(?:job|employment|placement|offer)|(?:job|employment|placement)\\s+(?:is\\s+)?guaranteed|instant\\s+(?:job|offer))\\b",
							Pattern.CASE_INSENSITIVE),
					25,
					"A guaranteed job or instant offer can be a warning sign when no meaningful hiring process is described.",
					false),
			new Rule(
					"High-pressure recruitment language",
					Pattern.compile(
							"\\b(?:act\\s+now|limited\\s+(?:time|slots|positions|vacancies)|no\\s+interview\\s+(?:is\\s+)?(?:required|needed)|immediate\\s+selection|instant\\s+hiring|apply\\s+immediately)\\b",
							Pattern.CASE_INSENSITIVE),
					15,
					"Urgency or claims that an interview is not needed can pressure applicants to act before checking the employer.",
					false)
	);

	public JobAnalysisResponse analyze(String description) {
		List<SuspiciousIndicator> indicators = new ArrayList<>();
		int score = 0;

		for (Rule rule : RULES) {
			if (hasWarningSign(rule, description)) {
				indicators.add(new SuspiciousIndicator(rule.title(), rule.explanation(), rule.points()));
				score += rule.points();
			}
		}

		int riskScore = Math.min(score, 100);
		return new JobAnalysisResponse(riskScore, riskLevel(riskScore), NOTICE, List.copyOf(indicators));
	}

	private boolean hasWarningSign(Rule rule, String description) {
		Matcher matcher = rule.pattern().matcher(description);
		while (matcher.find()) {
			if (!rule.paymentRequest() || !isNegatedPayment(description, matcher.start(), matcher.end())) {
				return true;
			}
		}
		return false;
	}

	private boolean isNegatedPayment(String description, int start, int end) {
		String prefix = description.substring(0, start);
		int sentenceStart = Math.max(
				Math.max(prefix.lastIndexOf('.'), prefix.lastIndexOf('!')),
				Math.max(prefix.lastIndexOf('?'), Math.max(prefix.lastIndexOf(';'), prefix.lastIndexOf('\n'))));
		String sameSentencePrefix = prefix.substring(sentenceStart + 1);
		String lowerPrefix = sameSentencePrefix.toLowerCase(Locale.ROOT);
		int contrast = Math.max(lowerPrefix.lastIndexOf(" but "), lowerPrefix.lastIndexOf(" however "));
		if (contrast >= 0) {
			sameSentencePrefix = sameSentencePrefix.substring(contrast);
		}
		if (PAYMENT_NEGATION.matcher(sameSentencePrefix).find()) {
			return true;
		}

		int sentenceEnd = description.length();
		for (char delimiter : new char[] { '.', '!', '?', ';', '\n' }) {
			int index = description.indexOf(delimiter, end);
			if (index >= 0) {
				sentenceEnd = Math.min(sentenceEnd, index);
			}
		}
		return NEGATION_AFTER_PAYMENT.matcher(description.substring(end, sentenceEnd)).find();
	}

	private String riskLevel(int score) {
		if (score == 0) {
			return "No signals";
		}
		if (score < 30) {
			return "Low";
		}
		if (score < 60) {
			return "Moderate";
		}
		return "High";
	}

	private record Rule(String title, Pattern pattern, int points, String explanation, boolean paymentRequest) {
	}
}
