package matrixgame.combat;

/**
 * Matrixgame late-game combat reference model.
 * Independent of the legacy Swing simulation; all numeric values are game-model
 * parameters, not empirical weapon data.
 */
public final class BattleDoctrineCore {
    private BattleDoctrineCore() { }

    public enum Doctrine {
        DEFEND_HOME, HOLD_FRONT, RESEARCH_SIEGE, BUILD_SIEGE_FORCE,
        ADVANCE_WITH_SCREEN, SIEGE_TOWERS, ADVANCE
    }

    public record Vec2(double x, double y) {
        public Vec2 {
            requireFinite(x, "x");
            requireFinite(y, "y");
        }
        public Vec2 add(Vec2 other) { return new Vec2(x + other.x, y + other.y); }
        public Vec2 scale(double factor) { return new Vec2(x * factor, y * factor); }
        public double distanceTo(Vec2 other) { return Math.hypot(x - other.x, y - other.y); }
    }

    public record TowerProfile(double structureMass, double range, double damagePerTick) {
        public TowerProfile {
            requirePositive(structureMass, "structureMass");
            requirePositive(range, "range");
            requirePositive(damagePerTick, "damagePerTick");
        }
    }

    /** Mirrors the current 0.4.5 tower formulas for baseline comparison. */
    public static TowerProfile currentTowerProfile(double structureMass) {
        requirePositive(structureMass, "structureMass");
        return new TowerProfile(structureMass, 130.0 + structureMass * 0.5,
                0.035 * structureMass);
    }

    /**
     * Approximate time to enter melee range using the current movement update:
     * acceleration=(desiredVelocity-velocity)*0.15, acceleration cap 0.35,
     * velocity damping 0.985. Gravity and collisions are excluded intentionally.
     */
    public static int ticksToMeleeRange(double startDistance, double meleeRange, double maxSpeed) {
        requireFiniteNonNegative(startDistance, "startDistance");
        requireFiniteNonNegative(meleeRange, "meleeRange");
        requirePositive(maxSpeed, "maxSpeed");
        if (startDistance <= meleeRange) return 0;
        double remaining = startDistance - meleeRange;
        double velocity = 0.0;
        for (int tick = 1; tick <= 100_000; tick++) {
            double acceleration = (maxSpeed - velocity) * 0.15;
            acceleration = Math.max(-0.35, Math.min(0.35, acceleration));
            velocity += acceleration;
            velocity *= 0.985;
            remaining -= velocity;
            if (remaining <= 0.0) return tick;
        }
        throw new IllegalStateException("Melee approach did not converge");
    }

    public static double survivalTicks(double hitPoints, double incomingDamagePerTick,
                                       double healingPerTick) {
        requirePositive(hitPoints, "hitPoints");
        requireFiniteNonNegative(incomingDamagePerTick, "incomingDamagePerTick");
        requireFiniteNonNegative(healingPerTick, "healingPerTick");
        double netDamage = incomingDamagePerTick - healingPerTick;
        return netDamage <= 0.0 ? Double.POSITIVE_INFINITY : hitPoints / netDamage;
    }

    /** Conservative one-tower feasibility check for an unsupported melee assault. */
    public static boolean meleeCanDestroyTowerBeforeDeath(double startDistance, double meleeRange,
            double maxSpeed, double unitHitPoints, double healingPerTick,
            double towerDamagePerTick, double towerHitPoints, double unitDamagePerTick) {
        requirePositive(towerHitPoints, "towerHitPoints");
        requirePositive(unitDamagePerTick, "unitDamagePerTick");
        int approach = ticksToMeleeRange(startDistance, meleeRange, maxSpeed);
        double lifetime = survivalTicks(unitHitPoints, towerDamagePerTick, healingPerTick);
        double totalRequired = approach + towerHitPoints / unitDamagePerTick;
        return totalRequired < lifetime;
    }

    public record ForceSnapshot(double combatPower, int soldiers, int builders,
                                 int siegeUnits, int antiAirUnits) {
        public ForceSnapshot {
            requireFiniteNonNegative(combatPower, "combatPower");
            requireNonNegative(soldiers, "soldiers");
            requireNonNegative(builders, "builders");
            requireNonNegative(siegeUnits, "siegeUnits");
            requireNonNegative(antiAirUnits, "antiAirUnits");
        }
    }

    public record BattleContext(ForceSnapshot ownForce, ForceSnapshot enemyForce,
            int enemyTowersCoveringFront, int enemyUnitsNearHome,
            boolean supplyStable, int siegeResearchLevel) {
        public BattleContext {
            if (ownForce == null || enemyForce == null)
                throw new IllegalArgumentException("Force snapshots are required");
            requireNonNegative(enemyTowersCoveringFront, "enemyTowersCoveringFront");
            requireNonNegative(enemyUnitsNearHome, "enemyUnitsNearHome");
            requireNonNegative(siegeResearchLevel, "siegeResearchLevel");
        }
    }

    public record Plan(Doctrine doctrine, boolean soldiersScreenSiege,
            boolean buildersPrepareForwardOutpost, boolean produceSiegeUnits,
            boolean prioritizeSiegeResearch, String rationale) { }

    /** Explainable doctrine selector; it avoids unsupported melee attacks into tower coverage. */
    public static Plan chooseDoctrine(BattleContext context) {
        ForceSnapshot own = context.ownForce();
        ForceSnapshot enemy = context.enemyForce();
        if (context.enemyUnitsNearHome() > 0) {
            return new Plan(Doctrine.DEFEND_HOME, false, false, false, false,
                    "Enemy units threaten the home area; defend before expanding.");
        }
        if (context.enemyTowersCoveringFront() > 0) {
            if (context.siegeResearchLevel() == 0) {
                return new Plan(Doctrine.RESEARCH_SIEGE, true, true, false, true,
                        "Tower coverage blocks melee; research a finite-range siege option.");
            }
            if (own.siegeUnits() == 0) {
                return new Plan(Doctrine.BUILD_SIEGE_FORCE, true, true, true, false,
                        "Hold the front with soldiers and produce siege units before attacking towers.");
            }
            int requiredScreen = Math.max(2, own.siegeUnits() * 2);
            if (own.soldiers() < requiredScreen || !context.supplyStable()
                    || own.combatPower() < enemy.combatPower() * 0.85) {
                return new Plan(Doctrine.HOLD_FRONT, true, true, false, false,
                        "Siege units exist, but screen, supply or local force ratio is insufficient.");
            }
            return new Plan(Doctrine.SIEGE_TOWERS, true, true, false, false,
                    "Advance siege units behind a soldier screen and suppress tower positions.");
        }
        if (own.combatPower() >= enemy.combatPower() * 1.05 && context.supplyStable()) {
            return new Plan(Doctrine.ADVANCE, false, true, false, false,
                    "No tower barrier is detected; advance while extending controlled territory.");
        }
        return new Plan(Doctrine.HOLD_FRONT, true, false, false, false,
                "Preserve the force and improve production or local strength before advancing.");
    }

    /** Places a forward structure along the home-to-enemy axis with a lateral line offset. */
    public static Vec2 forwardOutpostPosition(Vec2 home, Vec2 enemyHome,
            double frontProgress, double lateralOffset) {
        if (home == null || enemyHome == null)
            throw new IllegalArgumentException("Positions are required");
        if (!(frontProgress >= 0.1 && frontProgress <= 0.9))
            throw new IllegalArgumentException("frontProgress must be in [0.1, 0.9]");
        requireFinite(lateralOffset, "lateralOffset");
        double dx = enemyHome.x() - home.x();
        double dy = enemyHome.y() - home.y();
        double length = Math.hypot(dx, dy);
        if (length < 1e-9) throw new IllegalArgumentException("Home positions must differ");
        double nx = dx / length, ny = dy / length;
        double px = -ny, py = nx;
        return new Vec2(home.x() + dx * frontProgress + px * lateralOffset,
                home.y() + dy * frontProgress + py * lateralOffset);
    }

    public record SiegeWeaponProfile(int researchLevel, double projectileMass,
            double muzzleSpeed, int maxFlightTicks, double maximumRange,
            int fireIntervalTicks, double damagePerHit, double kineticEnergy) { }

    /** Research increases range through muzzle speed and finite flight time. */
    public static SiegeWeaponProfile siegeWeaponProfile(int researchLevel) {
        if (researchLevel < 0 || researchLevel > 5)
            throw new IllegalArgumentException("researchLevel must be in [0, 5]");
        double mass = 0.75 + 0.05 * researchLevel;
        double speed = 6.0 + 0.6 * researchLevel;
        int flightTicks = 35 + 3 * researchLevel;
        double range = speed * flightTicks;
        int fireInterval = Math.max(8, 18 - 2 * researchLevel);
        double kineticEnergy = 0.5 * mass * speed * speed;
        double gameDamageScale = 0.40; // Game balance mapping, not a physical law.
        return new SiegeWeaponProfile(researchLevel, mass, speed, flightTicks, range,
                fireInterval, kineticEnergy * gameDamageScale, kineticEnergy);
    }

    /** Finite-flight, straight-line projectile used by the runtime adapter. */
    public static final class Projectile {
        private final int team;
        private final double mass, vx, vy, maxFlightTicks, kineticEnergy, targetX, targetY;
        private double x, y, ageTicks;
        private boolean active = true;

        public Projectile(int team, Vec2 origin, Vec2 target, SiegeWeaponProfile weapon) {
            if (origin == null || target == null || weapon == null)
                throw new IllegalArgumentException("Origin, target and weapon are required");
            if (team < 0) throw new IllegalArgumentException("team must be non-negative");
            double dx = target.x() - origin.x(), dy = target.y() - origin.y();
            double distance = Math.hypot(dx, dy);
            if (distance < 1e-9 || distance > weapon.maximumRange())
                throw new IllegalArgumentException("Target must be within finite weapon range");
            this.team = team;
            this.mass = weapon.projectileMass();
            this.vx = dx / distance * weapon.muzzleSpeed();
            this.vy = dy / distance * weapon.muzzleSpeed();
            this.maxFlightTicks = weapon.maxFlightTicks();
            this.kineticEnergy = weapon.kineticEnergy();
            this.targetX = target.x();
            this.targetY = target.y();
            this.x = origin.x();
            this.y = origin.y();
        }

        /** Advances one tick; snaps to a target when the projectile reaches it. */
        public boolean advanceOneTick() {
            if (!active) return false;
            double remaining = Math.hypot(targetX - x, targetY - y);
            double stepDistance = Math.hypot(vx, vy);
            if (remaining <= stepDistance) {
                x = targetX;
                y = targetY;
                ageTicks += remaining / stepDistance;
                active = false;
                return false;
            }
            x += vx;
            y += vy;
            ageTicks += 1.0;
            if (ageTicks >= maxFlightTicks) active = false;
            return active;
        }

        public int team() { return team; }
        public double mass() { return mass; }
        public Vec2 position() { return new Vec2(x, y); }
        public double speed() { return Math.hypot(vx, vy); }
        public double ageTicks() { return ageTicks; }
        public double kineticEnergy() { return kineticEnergy; }
        public boolean active() { return active; }
    }

    /** Tracks ammunition mass across stock, flight and debris. */
    public static final class ProjectileMassLedger {
        private double stockMass, inFlightMass, debrisMass;
        private final double initialMass;

        public ProjectileMassLedger(double initialStockMass) {
            requireFiniteNonNegative(initialStockMass, "initialStockMass");
            stockMass = initialStockMass;
            initialMass = initialStockMass;
        }
        public void launch(double mass) {
            requirePositive(mass, "mass");
            if (mass > stockMass + 1e-12)
                throw new IllegalStateException("Insufficient ammunition mass");
            stockMass -= mass;
            inFlightMass += mass;
            audit();
        }
        public void resolveInFlight(double mass) {
            requirePositive(mass, "mass");
            if (mass > inFlightMass + 1e-12)
                throw new IllegalStateException("No such in-flight mass");
            inFlightMass -= mass;
            debrisMass += mass;
            audit();
        }
        public double recoverDebris(double requestedMass) {
            requireFiniteNonNegative(requestedMass, "requestedMass");
            double recovered = Math.min(requestedMass, debrisMass);
            debrisMass -= recovered;
            stockMass += recovered;
            audit();
            return recovered;
        }
        public double totalMass() { return stockMass + inFlightMass + debrisMass; }
        public double stockMass() { return stockMass; }
        public double inFlightMass() { return inFlightMass; }
        public double debrisMass() { return debrisMass; }
        public double drift() { return totalMass() - initialMass; }
        private void audit() {
            if (Math.abs(drift()) > 1e-9)
                throw new IllegalStateException("Projectile mass ledger drift");
        }
    }

    /** Finite-energy laser interception estimate; energy is spent, not created. */
    public static double laserInterceptionEnergyCost(double projectileMass,
            double projectileSpeed, double efficiency) {
        requirePositive(projectileMass, "projectileMass");
        requirePositive(projectileSpeed, "projectileSpeed");
        if (!(efficiency > 0.0 && efficiency <= 1.0))
            throw new IllegalArgumentException("efficiency must be in (0, 1]");
        return (0.5 * projectileMass * projectileSpeed * projectileSpeed) / efficiency;
    }

    public static boolean canInterceptBeforeImpact(double distanceToInterceptor,
            double beamSpeed, double projectileTimeToImpact, double availableEnergy,
            double projectileMass, double projectileSpeed, double efficiency) {
        requireFiniteNonNegative(distanceToInterceptor, "distanceToInterceptor");
        requirePositive(beamSpeed, "beamSpeed");
        requirePositive(projectileTimeToImpact, "projectileTimeToImpact");
        requireFiniteNonNegative(availableEnergy, "availableEnergy");
        double beamTravelTime = distanceToInterceptor / beamSpeed;
        double energyCost = laserInterceptionEnergyCost(projectileMass, projectileSpeed, efficiency);
        return beamTravelTime < projectileTimeToImpact && availableEnergy >= energyCost;
    }

    private static void requireFinite(double value, String name) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException(name + " must be finite");
    }
    private static void requirePositive(double value, String name) {
        requireFinite(value, name);
        if (value <= 0.0) throw new IllegalArgumentException(name + " must be > 0");
    }
    private static void requireFiniteNonNegative(double value, String name) {
        requireFinite(value, name);
        if (value < 0.0) throw new IllegalArgumentException(name + " must be >= 0");
    }
    private static void requireNonNegative(int value, String name) {
        if (value < 0) throw new IllegalArgumentException(name + " must be >= 0");
    }
}
