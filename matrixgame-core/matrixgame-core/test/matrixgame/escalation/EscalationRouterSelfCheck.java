package matrixgame.escalation;

import static matrixgame.escalation.EscalationRouter.*;
import java.util.List;

/** Dependency-free checks for routing and permission boundaries. */
public final class EscalationRouterSelfCheck {
    private static int passed;
    private static int failed;
    private EscalationRouterSelfCheck() {}

    public static void main(String[] args) {
        CaseSignal ordinary = new CaseSignal("case-1", Domain.GENERAL, 2, 2, 2,
                false, false, false, List.of());
        check("ordinary case starts with personal agent", initialRoute(ordinary).targetTier() == Tier.PERSONAL_AGENT);
        check("unresolved case advances to frontline", nextRoute(ordinary, Tier.PERSONAL_AGENT, Outcome.UNRESOLVED).targetTier() == Tier.FRONTLINE);
        check("frontline advances to specialist", nextRoute(ordinary, Tier.FRONTLINE, Outcome.UNRESOLVED).targetTier() == Tier.SPECIALIST);
        check("partial resolution escalates", nextRoute(ordinary, Tier.SPECIALIST, Outcome.PARTIALLY_RESOLVED).targetTier() == Tier.TEAM_LEAD);
        check("resolved case closes", nextRoute(ordinary, Tier.SPECIALIST, Outcome.RESOLVED).status() == RouteStatus.CLOSED);

        CaseSignal rights = new CaseSignal("case-2", Domain.EDUCATION, 4, 3, 3,
                false, true, false, List.of("evidence://decision"));
        CaseSignal safety = new CaseSignal("case-3", Domain.SAFETY, 5, 3, 2,
                true, false, false, List.of());
        CaseSignal conflict = new CaseSignal("case-4", Domain.PLATFORM_ACCOUNT, 3, 3, 3,
                false, false, true, List.of());
        check("rights impact bypasses generic triage", initialRoute(rights).targetTier() == Tier.SPECIALIST);
        check("safety-critical case goes to human specialist", initialRoute(safety).targetTier() == Tier.SPECIALIST);
        check("conflict of interest routes independently", initialRoute(conflict).targetTier() == Tier.INDEPENDENT_REVIEW);
        check("appeal request routes to independent review", nextRoute(ordinary, Tier.FRONTLINE, Outcome.APPEAL_REQUESTED).targetTier() == Tier.INDEPENDENT_REVIEW);
        check("independent review may route externally", nextRoute(ordinary, Tier.INDEPENDENT_REVIEW, Outcome.UNRESOLVED).targetTier() == Tier.EXTERNAL_REVIEW);
        check("external review is a finite boundary", nextRoute(ordinary, Tier.EXTERNAL_REVIEW, Outcome.UNRESOLVED).status() == RouteStatus.NO_FURTHER_INTERNAL_REVIEW);

        check("scoped agent may summarize", agentMayPerform(AgentAction.SUMMARIZE, true, false));
        check("message sending needs per-action approval", !agentMayPerform(AgentAction.SEND_MESSAGE, true, false));
        check("per-action approved message may be sent", agentMayPerform(AgentAction.SEND_MESSAGE, true, true));
        check("agent cannot pay or subscribe", !agentMayPerform(AgentAction.PAY_OR_SUBSCRIBE, true, true));
        check("agent cannot file formal appeal", !agentMayPerform(AgentAction.FILE_FORMAL_APPEAL, true, true));
        check("agent cannot make binding decision", !agentMayPerform(AgentAction.MAKE_BINDING_DECISION, true, true));

        boolean rejected = false;
        try { new CaseSignal("bad", Domain.GENERAL, 6, 2, 2, false, false, false, List.of()); }
        catch (IllegalArgumentException expected) { rejected = true; }
        check("invalid scale values are rejected", rejected);
        System.out.println("EscalationRouterSelfCheck: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) System.exit(1);
    }
    private static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS " : "FAIL ") + name);
    }
}
