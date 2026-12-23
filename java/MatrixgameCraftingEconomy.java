import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

/**
 * Standalone Java 17+ reference economy for Matrixgame Infinite Explorer.
 * Copy this file into Eclipse as MatrixgameCraftingEconomy.java and run main().
 * Quantities are game inventory units (ME), not SI mass or energy.
 */
public final class MatrixgameCraftingEconomy {
    public enum Material { BIOMASS, ORE, CRYSTAL, TIMBER, METAL, TOOL, ENERGY, PULSE_CHARGES }
    public enum Building { GROVE, SOLAR_FIELD, SAWMILL, SMELTER, WORKSHOP }
    public enum Technology { METALLURGY }
    public enum RecipeId { SAW_TIMBER, SMELT_METAL, MECHANICAL_TOOL, RESEARCH_METALLURGY, PULSE_CUTTER }
    public record Recipe(Building station, Map<Material,Integer> inputs, Map<Material,Integer> outputs,
                         Technology required, Technology unlock) {
        public Recipe {
            inputs = immutable(inputs);
            outputs = immutable(outputs);
            if (inputs.isEmpty() || (outputs.isEmpty() && unlock == null))
                throw new IllegalArgumentException("Recipe needs inputs and an output or technology unlock.");
        }
    }
    public record Event(long tick, String action, Map<Material,Integer> consumed,
                        Map<Material,Integer> produced) {
        public Event {
            consumed = immutable(consumed);
            produced = immutable(produced);
        }
    }

    private static final Map<Building,Map<Material,Integer>> BUILD_COSTS = Map.of(
        Building.GROVE, costs(Material.BIOMASS,8, Material.ORE,2),
        Building.SOLAR_FIELD, costs(Material.BIOMASS,4, Material.ORE,2, Material.CRYSTAL,1),
        Building.SAWMILL, costs(Material.BIOMASS,4, Material.ORE,2),
        Building.SMELTER, costs(Material.BIOMASS,4, Material.ORE,3, Material.CRYSTAL,1),
        Building.WORKSHOP, costs(Material.BIOMASS,4, Material.ORE,2, Material.CRYSTAL,1));

    private static final Map<RecipeId,Recipe> RECIPES = Map.of(
        RecipeId.SAW_TIMBER, new Recipe(Building.SAWMILL, costs(Material.BIOMASS,3), costs(Material.TIMBER,2), null, null),
        RecipeId.SMELT_METAL, new Recipe(Building.SMELTER, costs(Material.ORE,3,Material.ENERGY,2), costs(Material.METAL,1), null, null),
        RecipeId.MECHANICAL_TOOL, new Recipe(Building.WORKSHOP, costs(Material.TIMBER,2,Material.METAL,1), costs(Material.TOOL,1), null, null),
        RecipeId.RESEARCH_METALLURGY, new Recipe(Building.WORKSHOP, costs(Material.CRYSTAL,2,Material.METAL,1), Map.of(), null, Technology.METALLURGY),
        RecipeId.PULSE_CUTTER, new Recipe(Building.WORKSHOP, costs(Material.TOOL,1,Material.METAL,1,Material.CRYSTAL,1), costs(Material.PULSE_CHARGES,2), Technology.METALLURGY, null));

    private final EnumMap<Material,Integer> stock = new EnumMap<>(Material.class);
    private final EnumMap<Building,Integer> built = new EnumMap<>(Building.class);
    private final EnumSet<Technology> tech = EnumSet.noneOf(Technology.class);
    private final List<Event> ledger = new ArrayList<>();
    private long tick;

    public MatrixgameCraftingEconomy() {
        for (Material m : Material.values()) stock.put(m,0);
        for (Building b : Building.values()) built.put(b,0);
    }

    /** Tutorial inventory used by the browser game's opening economy. */
    public static MatrixgameCraftingEconomy tutorialStart() {
        MatrixgameCraftingEconomy e = new MatrixgameCraftingEconomy();
        e.add(Material.BIOMASS,21); e.add(Material.ORE,16);
        e.add(Material.CRYSTAL,6); e.add(Material.ENERGY,6);
        return e;
    }

    /** Add gathered material and record its delivery in the event ledger. */
    public void add(Material material, int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive.");
        stock.merge(material,amount,Math::addExact);
        ledger.add(new Event(tick,"Gather "+material,Map.of(),Map.of(material,amount)));
    }

    /** Build only when all inputs exist. A failed operation spends nothing. */
    public boolean build(Building building) {
        Map<Material,Integer> cost = BUILD_COSTS.get(building);
        if (!canPay(cost)) return false;
        spend(cost);
        built.merge(building,1,Math::addExact);
        ledger.add(new Event(tick,"Build "+building,cost,Map.of()));
        return true;
    }

    /** Apply a recipe atomically after station, research and inventory checks. */
    public boolean craft(RecipeId id) {
        Recipe r = RECIPES.get(id);
        if (built.get(r.station()) < 1) return false;
        if (r.required() != null && !tech.contains(r.required())) return false;
        if (r.unlock() != null && tech.contains(r.unlock())) return false;
        if (!canPay(r.inputs())) return false;
        EnumMap<Material,Integer> next = new EnumMap<>(stock);
        r.inputs().forEach((m,n) -> next.put(m,next.get(m)-n));
        r.outputs().forEach((m,n) -> next.put(m,Math.addExact(next.get(m),n)));
        stock.clear(); stock.putAll(next);
        if (r.unlock() != null) tech.add(r.unlock());
        ledger.add(new Event(tick,"Craft "+id,r.inputs(),r.outputs()));
        return true;
    }

    /** Solar field: +2 Energy per building every 6 ticks. Grove: +1 Biomass every 12 ticks. */
    public void advanceTicks(int count) {
        if (count < 0) throw new IllegalArgumentException("Ticks cannot be negative.");
        for (int i=0;i<count;i++) {
            tick++;
            if (tick%6==0 && built.get(Building.SOLAR_FIELD)>0) {
                int amount=2*built.get(Building.SOLAR_FIELD);
                stock.merge(Material.ENERGY,amount,Math::addExact);
                ledger.add(new Event(tick,"Solar production",Map.of(),Map.of(Material.ENERGY,amount)));
            }
            if (tick%12==0 && built.get(Building.GROVE)>0) {
                int amount=built.get(Building.GROVE);
                stock.merge(Material.BIOMASS,amount,Math::addExact);
                ledger.add(new Event(tick,"Grove regeneration",Map.of(),Map.of(Material.BIOMASS,amount)));
            }
        }
    }

    public int stock(Material m) { return stock.get(m); }
    public int count(Building b) { return built.get(b); }
    public boolean researched(Technology t) { return tech.contains(t); }
    public long tick() { return tick; }
    public Map<Material,Integer> inventory() { return Collections.unmodifiableMap(new EnumMap<>(stock)); }
    public Map<Building,Integer> buildings() { return Collections.unmodifiableMap(new EnumMap<>(built)); }
    public List<Event> ledger() { return List.copyOf(ledger); }
    public static Map<Building,Map<Material,Integer>> buildingCosts() { return BUILD_COSTS; }
    public static Recipe recipe(RecipeId id) { return RECIPES.get(id); }

    private boolean canPay(Map<Material,Integer> cost) {
        return cost.entrySet().stream().allMatch(e -> stock.get(e.getKey()) >= e.getValue());
    }
    private void spend(Map<Material,Integer> cost) {
        cost.forEach((m,n) -> stock.put(m,stock.get(m)-n));
    }
    private static Map<Material,Integer> costs(Object... pairs) {
        EnumMap<Material,Integer> m=new EnumMap<>(Material.class);
        for(int i=0;i<pairs.length;i+=2){Material key=(Material)pairs[i];int n=(Integer)pairs[i+1];if(n<=0)throw new IllegalArgumentException("Cost must be positive.");m.put(key,n);}
        return Collections.unmodifiableMap(m);
    }
    private static Map<Material,Integer> immutable(Map<Material,Integer> source) {
        EnumMap<Material,Integer> copy=new EnumMap<>(Material.class);
        source.forEach((m,n)->{if(n<=0)throw new IllegalArgumentException("Amount must be positive.");copy.put(m,n);});
        return Collections.unmodifiableMap(copy);
    }

    public static void main(String[] args) {
        recipeChainTest(); transactionalFailureTest(); timedProductionTest();
        System.out.println("MatrixgameCraftingEconomy: PASS — 3 test groups.");
    }
    private static void recipeChainTest() {
        MatrixgameCraftingEconomy e=tutorialStart();
        check(e.build(Building.SAWMILL)&&e.build(Building.SMELTER)&&e.build(Building.SOLAR_FIELD)&&e.build(Building.WORKSHOP),"Production buildings");
        e.add(Material.BIOMASS,3);e.add(Material.ORE,3);e.add(Material.CRYSTAL,3);
        check(e.craft(RecipeId.SAW_TIMBER),"Timber");
        check(e.craft(RecipeId.SMELT_METAL)&&e.craft(RecipeId.SMELT_METAL)&&e.craft(RecipeId.SMELT_METAL),"Three metal batches");
        check(e.craft(RecipeId.MECHANICAL_TOOL),"Mechanical tool");
        check(e.craft(RecipeId.RESEARCH_METALLURGY)&&e.researched(Technology.METALLURGY),"Metallurgy");
        check(e.craft(RecipeId.PULSE_CUTTER)&&e.stock(Material.PULSE_CHARGES)==2,"Pulse Cutter");
    }
    private static void transactionalFailureTest() {
        MatrixgameCraftingEconomy e=new MatrixgameCraftingEconomy();
        check(!e.build(Building.SAWMILL)&&e.stock(Material.BIOMASS)==0&&e.ledger().isEmpty(),"Failed build must be atomic");
        check(!e.craft(RecipeId.SAW_TIMBER)&&e.ledger().isEmpty(),"Crafting without station must be atomic");
    }
    private static void timedProductionTest() {
        MatrixgameCraftingEconomy e=tutorialStart();
        check(e.build(Building.SOLAR_FIELD)&&e.build(Building.GROVE),"Solar and Grove construction");
        int energy=e.stock(Material.ENERGY),biomass=e.stock(Material.BIOMASS);
        e.advanceTicks(12);
        check(e.stock(Material.ENERGY)==energy+4,"Two solar pulses");
        check(e.stock(Material.BIOMASS)==biomass+1&&e.tick()==12,"Grove regeneration and tick");
    }
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
}
