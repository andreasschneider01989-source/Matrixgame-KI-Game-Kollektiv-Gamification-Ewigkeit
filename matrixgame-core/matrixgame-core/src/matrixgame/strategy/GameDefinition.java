package matrixgame.strategy;

import java.util.List;

/** Shared immutable-state contract for game engines and search agents. */
public interface GameDefinition<S, A> {
    int playerCount();
    int currentPlayer(S state);
    List<A> legalActions(S state);
    /** Returns a new state. Implementations must not mutate the supplied state. */
    S apply(S state, A action);
    boolean isTerminal(S state);
    /** One finite utility value per player, in player-index order. */
    double[] utilityVector(S state);
    /** Stable key for the complete decision-relevant state. */
    String stateKey(S state);
    /** Stable key for deterministic action ordering and tie-breaking. */
    String actionKey(A action);
}