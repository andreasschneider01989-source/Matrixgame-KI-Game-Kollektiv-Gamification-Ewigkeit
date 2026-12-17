package de.matrixgame.gravity;

/** A point mass. Mass is positive; position and velocity use caller-declared units. */
public final class MassPoint {
    private final String id;
    private final double mass;
    private final Vec3 position;
    private final Vec3 velocity;

    public MassPoint(String id, double mass, Vec3 position, Vec3 velocity) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        if (!Double.isFinite(mass) || mass <= 0.0) {
            throw new IllegalArgumentException("mass must be finite and positive");
        }
        if (position == null || velocity == null) {
            throw new IllegalArgumentException("position and velocity are required");
        }
        this.id = id;
        this.mass = mass;
        this.position = position;
        this.velocity = velocity;
    }

    public String id() { return id; }
    public double mass() { return mass; }
    public Vec3 position() { return position; }
    public Vec3 velocity() { return velocity; }

    public MassPoint withKinematics(Vec3 newPosition, Vec3 newVelocity) {
        return new MassPoint(id, mass, newPosition, newVelocity);
    }
}
