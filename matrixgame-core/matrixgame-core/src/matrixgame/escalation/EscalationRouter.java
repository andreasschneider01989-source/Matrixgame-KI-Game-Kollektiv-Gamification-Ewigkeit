package matrixgame.escalation;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Deterministic, human-governed routing for support requests, disputes and review.
 * Workflow aid only: not a legal decision-maker or autonomous authority.
 */
public final class EscalationRouter {
    private EscalationRouter() {}

    public enum Domain {
        GENERAL, TECHNICAL, PLATFORM_ACCOUNT, EDUCATION, EMPLOYMENT, CONSUMER,
        LEGAL, HEALTH, SAFETY, RESEARCH
    }
    public enum Tier {
        PERSONAL_AGENT, FRONTLINE, SPECIALIST, TEAM_LEAD, EXECUTIVE_REVIEW,
        INDEPENDENT_REVIEW, EXTERNAL_REVIEW
    }
    public enum Outcome {
        UNRESOLVED, PARTIALLY_RESOLVED, RESOLVED, APPEAL_REQUESTED, CONFLICT_OF_INTEREST
    }
    public enum RouteStatus { ROUTE, CLOSED, NO_FURTHER_INTERNAL_REVIEW }
    public enum AgentAction {
        SUMMARIZE, CLASSIFY, RESEARCH_PUBLIC_INFORMATION, DRAFT_RESPONSE,
        TEST_REPRODUCIBLE_STEPS, SEND_MESSAGE, CHANGE_ACCOUNT, PUBLISH_CONTENT,
        PAY_OR_SUBSCRIBE, FILE_FORMAL_APPEAL, MAKE_BINDING_DECISION
    }

    /** Routing metadata only. Store private evidence in user-controlled storage. */
    public record CaseSignal(
            String caseId, Domain domain, int impactLevel, int complexityLevel,
            int uncertaintyLevel, boolean safetyCritical, boolean rightsImpact,
            boolean conflictOfInterest, List<String> evidenceReferences) {
        public CaseSignal {
            caseId = requireText(caseId, "caseId");
            domain = Objects.requireNonNull(domain, "domain");
            checkScale(impactLevel, "impactLevel");
            checkScale(complexityLevel, "complexityLevel");
            checkScale(uncertaintyLevel, "uncertaintyLevel");
            evidenceReferences = List.copyOf(Objects.requireNonNull(evidenceReferences, "evidenceReferences"));
        }
    }

    public record RoutingDecision(
            String caseId, Tier targetTier, RouteStatus status, List<String> reasons,
            boolean humanDecisionRequired, boolean independentReviewAvailable, String explanation) {
        public RoutingDecision {
            caseId = requireText(caseId, "caseId");
            targetTier = Objects.requireNonNull(targetTier, "targetTier");
            status = Objects.requireNonNull(status, "status");
            reasons = List.copyOf(Objects.requireNonNull(reasons, "reasons"));
            explanation = requireText(explanation, "explanation");
        }
    }

    /** Ordinary cases start with a personal assistant; hard gates bypass generic triage. */
    public static RoutingDecision initialRoute(CaseSignal signal) {
        Objects.requireNonNull(signal, "signal");
        List<String> reasons = new ArrayList<>();
        if (signal.safetyCritical()) {
            reasons.add("Safety-critical indicator: route directly to qualified human review.");
            return route(signal, Tier.SPECIALIST, reasons,
                    "The agent may organize information, but a qualified human specialist must assess the matter.");
        }
        if (signal.conflictOfInterest()) {
            reasons.add("Potential conflict of interest: independent review is preferred.");
            return route(signal, Tier.INDEPENDENT_REVIEW, reasons,
                    "Do not route through a person whose impartiality may reasonably be questioned.");
        }
        if (signal.rightsImpact() || signal.domain() == Domain.LEGAL) {
            reasons.add("Potential legal or fundamental-rights impact: skip generic triage.");
            return route(signal, Tier.SPECIALIST, reasons,
                    "Route to a qualified human specialist; this workflow does not provide legal advice or decide rights.");
        }
        if (signal.impactLevel() >= 4 && signal.complexityLevel() >= 4) {
            reasons.add("High impact and high complexity: specialist triage avoids repeated frontline transfers.");
            return route(signal, Tier.SPECIALIST, reasons,
                    "Specialist assessment is recommended; an accountable human retains decision authority.");
        }
        reasons.add("No hard-gate indicator: personal agent may summarize and prepare the request.");
        return route(signal, Tier.PERSONAL_AGENT, reasons,
                "The personal agent may summarize and draft; it cannot bind an organization or another party.");
    }

    /** Advances only after an explicit outcome; elapsed time and silence are not outcomes. */
    public static RoutingDecision nextRoute(CaseSignal signal, Tier currentTier, Outcome outcome) {
        Objects.requireNonNull(signal, "signal");
        Objects.requireNonNull(currentTier, "currentTier");
        Objects.requireNonNull(outcome, "outcome");

        if (outcome == Outcome.RESOLVED) {
            return new RoutingDecision(signal.caseId(), currentTier, RouteStatus.CLOSED,
                    List.of("An authorized reviewer recorded the case as resolved."),
                    false, true, "The case is closed in this workflow; new evidence or a permitted appeal may reopen review.");
        }
        if (currentTier == Tier.EXTERNAL_REVIEW) {
            return new RoutingDecision(signal.caseId(), currentTier, RouteStatus.NO_FURTHER_INTERNAL_REVIEW,
                    List.of("The configured escalation path has reached its external review boundary."),
                    true, false, "The user chooses any available formal route and independently checks real-world deadlines.");
        }
        if (outcome == Outcome.CONFLICT_OF_INTEREST || outcome == Outcome.APPEAL_REQUESTED) {
            Tier target = currentTier.ordinal() < Tier.INDEPENDENT_REVIEW.ordinal()
                    ? Tier.INDEPENDENT_REVIEW : Tier.EXTERNAL_REVIEW;
            String reason = outcome == Outcome.CONFLICT_OF_INTEREST
                    ? "A conflict-of-interest concern was explicitly recorded."
                    : "The participant explicitly requested an independent review.";
            return route(signal, target, List.of(reason),
                    "Provide the applicable process, evidence requirements and deadlines; filing remains the participant's decision.");
        }
        Tier next = switch (currentTier) {
            case PERSONAL_AGENT -> Tier.FRONTLINE;
            case FRONTLINE -> Tier.SPECIALIST;
            case SPECIALIST -> Tier.TEAM_LEAD;
            case TEAM_LEAD -> Tier.EXECUTIVE_REVIEW;
            case EXECUTIVE_REVIEW -> Tier.INDEPENDENT_REVIEW;
            case INDEPENDENT_REVIEW -> Tier.EXTERNAL_REVIEW;
            case EXTERNAL_REVIEW -> Tier.EXTERNAL_REVIEW;
        };
        String reason = outcome == Outcome.PARTIALLY_RESOLVED
                ? "The prior reviewer recorded only a partial resolution."
                : "The prior reviewer recorded the case as unresolved.";
        return route(signal, next, List.of(reason,
                "Advance one defined tier and carry the rationale and evidence references forward."),
                "The next reviewer must state scope, evidence, reasons, available remedies and review options.");
    }

    /** Agents can analyze and draft. Consequential actions stay with the human. */
    public static boolean agentMayPerform(AgentAction action, boolean scopedGrant, boolean perActionHumanApproval) {
        Objects.requireNonNull(action, "action");
        return switch (action) {
            case SUMMARIZE, CLASSIFY, RESEARCH_PUBLIC_INFORMATION, DRAFT_RESPONSE, TEST_REPRODUCIBLE_STEPS -> scopedGrant;
            case SEND_MESSAGE -> scopedGrant && perActionHumanApproval;
            case CHANGE_ACCOUNT, PUBLISH_CONTENT, PAY_OR_SUBSCRIBE, FILE_FORMAL_APPEAL, MAKE_BINDING_DECISION -> false;
        };
    }

    private static RoutingDecision route(CaseSignal signal, Tier tier, List<String> reasons, String explanation) {
        return new RoutingDecision(signal.caseId(), tier, RouteStatus.ROUTE, reasons,
                true, tier.ordinal() < Tier.EXTERNAL_REVIEW.ordinal(), explanation);
    }
    private static void checkScale(int value, String name) {
        if (value < 1 || value > 5) throw new IllegalArgumentException(name + " must be in [1,5]");
    }
    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " must not be blank");
        return value.trim();
    }
}
