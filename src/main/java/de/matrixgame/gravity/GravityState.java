package de.matrixgame.gravity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Immutable N-body state at one simulation time. */
public final class GravityState {
    private final double time;
    private final List<MassPoint> bodies;

    public GravityState(double time, List<MassPoint> bodies) {
        if (!Double.isFinite(time)) {
            throw new IllegalArgumentException("time must be finite");
        }
        if (bodies == null || bodies.isEmpty()) {
            throw new IllegalArgumentException("at least one mass point is required");
        }
        Set<String> ids = new HashSet<String>();
        List<MassPoint> copy = new ArrayList<MassPoint>(bodies.size());
        for (MassPoint body : bodies) {
            if (body == null) throw new IllegalArgumentException("body must not be null");
            if (!ids.add(body.id())) throw new IllegalArgumentException("duplicate body id: " + body.id());
            copy.add(body);
        }
        this.time = time;
        this.bodies = Collections.unmodifiableList(copy);
    }

    public double time() { return time; }
    public List<MassPoint> bodies() { return bodies; }

    public GravityState at(double newTime, List<MassPoint> newBodies) {
        return new GravityState(newTime, newBodies);
    }
}
