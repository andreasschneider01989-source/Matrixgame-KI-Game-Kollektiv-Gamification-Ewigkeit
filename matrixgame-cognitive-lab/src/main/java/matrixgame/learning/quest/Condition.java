package matrixgame.learning.quest;

import java.util.List;
import java.util.Objects;

/** Declarative, composable condition tree over an immutable game snapshot. */
public sealed interface Condition permits Condition.Atom, Condition.AllOf, Condition.AnyOf, Condition.Negation {
    enum Operator { EXISTS, NOT_EXISTS, EQ, NE, GT, GTE, LT, LTE }

    boolean matches(GameSnapshot snapshot);

    static Condition exists(String factKey) { return new Atom(factKey, Operator.EXISTS, null); }
    static Condition eq(String factKey, Object expected) { return new Atom(factKey, Operator.EQ, expected); }
    static Condition ne(String factKey, Object expected) { return new Atom(factKey, Operator.NE, expected); }
    static Condition gt(String factKey, Number expected) { return new Atom(factKey, Operator.GT, expected); }
    static Condition gte(String factKey, Number expected) { return new Atom(factKey, Operator.GTE, expected); }
    static Condition lt(String factKey, Number expected) { return new Atom(factKey, Operator.LT, expected); }
    static Condition lte(String factKey, Number expected) { return new Atom(factKey, Operator.LTE, expected); }
    static Condition all(Condition... conditions) { return new AllOf(List.of(conditions)); }
    static Condition any(Condition... conditions) { return new AnyOf(List.of(conditions)); }
    static Condition not(Condition condition) { return new Negation(condition); }

    record Atom(String factKey, Operator operator, Object expected) implements Condition {
        public Atom {
            if (factKey == null || factKey.isBlank()) throw new IllegalArgumentException("factKey must not be blank");
            Objects.requireNonNull(operator, "operator");
            if (operator != Operator.EXISTS && operator != Operator.NOT_EXISTS) validateScalar(expected);
        }

        @Override public boolean matches(GameSnapshot snapshot) {
            Object actual = snapshot.facts().get(factKey);
            if (operator == Operator.EXISTS) return actual != null;
            if (operator == Operator.NOT_EXISTS) return actual == null;
            if (actual == null) return false;
            if (operator == Operator.EQ) return equivalent(actual, expected);
            if (operator == Operator.NE) return !equivalent(actual, expected);
            if (!(actual instanceof Number left) || !(expected instanceof Number right)) return false;
            int comparison = Double.compare(left.doubleValue(), right.doubleValue());
            return switch (operator) {
                case GT -> comparison > 0;
                case GTE -> comparison >= 0;
                case LT -> comparison < 0;
                case LTE -> comparison <= 0;
                default -> false;
            };
        }

        private static boolean equivalent(Object left, Object right) {
            if (left instanceof Number leftNumber && right instanceof Number rightNumber) {
                return Double.compare(leftNumber.doubleValue(), rightNumber.doubleValue()) == 0;
            }
            return Objects.equals(left, right);
        }

        private static void validateScalar(Object value) {
            if (!(value instanceof Boolean || value instanceof Number || value instanceof String)) {
                throw new IllegalArgumentException("Condition values must be Boolean, Number or String");
            }
            if (value instanceof Number number && !Double.isFinite(number.doubleValue())) {
                throw new IllegalArgumentException("Condition numbers must be finite");
            }
        }
    }

    record AllOf(List<Condition> conditions) implements Condition {
        public AllOf {
            conditions = List.copyOf(conditions);
            if (conditions.isEmpty()) throw new IllegalArgumentException("AllOf needs at least one condition");
        }
        @Override public boolean matches(GameSnapshot snapshot) {
            return conditions.stream().allMatch(condition -> condition.matches(snapshot));
        }
    }

    record AnyOf(List<Condition> conditions) implements Condition {
        public AnyOf {
            conditions = List.copyOf(conditions);
            if (conditions.isEmpty()) throw new IllegalArgumentException("AnyOf needs at least one condition");
        }
        @Override public boolean matches(GameSnapshot snapshot) {
            return conditions.stream().anyMatch(condition -> condition.matches(snapshot));
        }
    }

    record Negation(Condition condition) implements Condition {
        public Negation { Objects.requireNonNull(condition, "condition"); }
        @Override public boolean matches(GameSnapshot snapshot) { return !condition.matches(snapshot); }
    }
}
