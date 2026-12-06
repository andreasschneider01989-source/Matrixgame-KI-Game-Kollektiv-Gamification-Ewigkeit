package matrixgame.scenecore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

/** Immutable scene contract plus read-only 2D, isometric and voxel projections. */
public final class MatrixgameSceneCore {
    public static final String SCHEMA = "matrixgame.world-snapshot/0.1";
    private static final double COS30 = Math.sqrt(3.0) / 2.0;
    private static final Pattern BLOCK_ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");
    private static int assertions;

    private MatrixgameSceneCore() { }

    public enum Kind { UNIT, RESOURCE, BUILDING, TERRAIN, QUEST, KNOWLEDGE, LOCATION, GENERIC }
    public enum Evidence { FACT, MODEL, HYPOTHESIS, OPEN, FICTION }
    public enum Domain { LEARNING, SOFTWARE_BUILD, COMMUNITY, ECOLOGY, MOVEMENT, SLEEP, RECOVERY, SOURCE_LITERACY }

    public record Vec3(double x, double y, double z) {
        public Vec3 { finite(x,"x"); finite(y,"y"); finite(z,"z"); }
    }

    public record Node(String id, Kind kind, String label, Vec3 position,
                       Map<String,Double> values, Map<String,String> labels) {
        public Node {
            id=required(id,"id"); Objects.requireNonNull(kind); label=required(label,"label");
            Objects.requireNonNull(position);
            values=Map.copyOf(new TreeMap<>(Objects.requireNonNull(values)));
            labels=Map.copyOf(new TreeMap<>(Objects.requireNonNull(labels)));
            values.forEach((k,v)->{required(k,"value key");finite(Objects.requireNonNull(v),"value");});
            labels.forEach((k,v)->{required(k,"label key");required(v,"label value");});
        }
    }

    public record Edge(String id,String from,String to,String relation) {
        public Edge {
            id=required(id,"edge id");from=required(from,"from");to=required(to,"to");
            relation=required(relation,"relation");
        }
    }

    /** Canonical world state: immutable collections, unique IDs and valid edge references. */
    public record Snapshot(String schema,String runId,long tick,double timeSeconds,List<Node> nodes,List<Edge> edges) {
        public Snapshot {
            if(!SCHEMA.equals(schema)) throw new IllegalArgumentException("Unsupported schema: "+schema);
            runId=required(runId,"runId");
            if(tick<0||!Double.isFinite(timeSeconds)||timeSeconds<0) throw new IllegalArgumentException("Invalid time");
            nodes=List.copyOf(Objects.requireNonNull(nodes));edges=List.copyOf(Objects.requireNonNull(edges));
            Set<String> ids=new HashSet<>();
            for(Node node:nodes) if(!ids.add(Objects.requireNonNull(node).id()))
                throw new IllegalArgumentException("Duplicate node ID: "+node.id());
            Set<String> edgeIds=new HashSet<>();
            for(Edge edge:edges){
                Objects.requireNonNull(edge);
                if(!edgeIds.add(edge.id())) throw new IllegalArgumentException("Duplicate edge ID: "+edge.id());
                if(!ids.contains(edge.from())||!ids.contains(edge.to())) throw new IllegalArgumentException("Dangling edge: "+edge.id());
            }
        }
        public String toJson(){return json(this);}
    }

    /** Camera and projection are view state; changing them never mutates a snapshot. */
    public record Camera(int width,int height,double zoom,double focusX,double focusY,double focusZ) {
        public Camera {
            if(width<=0||height<=0) throw new IllegalArgumentException("Viewport must be positive");
            finite(zoom,"zoom");finite(focusX,"focusX");finite(focusY,"focusY");finite(focusZ,"focusZ");
            if(zoom<=0) throw new IllegalArgumentException("Zoom must be positive");
        }
    }
    public record ScreenPoint(double x,double y,double depth) {
        public ScreenPoint { finite(x,"screenX");finite(y,"screenY");finite(depth,"depth"); }
    }

    public static ScreenPoint project2D(Vec3 p,Camera c) {
        return new ScreenPoint(c.width()*.5+(p.x()-c.focusX())*c.zoom(),
                c.height()*.5-(p.y()-c.focusY())*c.zoom(),p.z()-c.focusZ());
    }

    /** Isometric projection of the same XYZ scene; this is not a physics engine. */
    public static ScreenPoint projectIsometric(Vec3 p,Camera c) {
        double x=p.x()-c.focusX(),y=p.y()-c.focusY(),z=p.z()-c.focusZ();
        return new ScreenPoint(c.width()*.5+(x-y)*COS30*c.zoom(),
                c.height()*.5+((x+y)*.5-z)*c.zoom(),x+y+z);
    }

    public record Axis(String variableId,String label,String unit,double min,double max) {
        public Axis {
            variableId=required(variableId,"variableId");label=required(label,"axis label");
            unit=required(unit,"axis unit");finite(min,"axis min");finite(max,"axis max");
            if(min>=max) throw new IllegalArgumentException("Axis min must be below max");
        }
    }
    public static ScreenPoint projectVariables(Node node,Axis x,Axis y,int width,int height,int padding) {
        if(width<=padding*2||height<=padding*2||padding<0) throw new IllegalArgumentException("Invalid plot viewport");
        Double xv=node.values().get(x.variableId()),yv=node.values().get(y.variableId());
        if(xv==null||yv==null) throw new IllegalArgumentException("Missing axis variable on "+node.id());
        double sx=padding+(xv-x.min())/(x.max()-x.min())*(width-2.0*padding);
        double sy=height-padding-(yv-y.min())/(y.max()-y.min())*(height-2.0*padding);
        return new ScreenPoint(sx,sy,0);
    }

    /** Static quest definition; contains no personal check-in or clinical data. */
    public record Quest(String id,String title,Domain domain,String causeHypothesis,Evidence evidence,
                        int durationSeconds,boolean voluntary,boolean pauseAllowed,String finishCondition) {
        public Quest {
            id=required(id,"quest id");title=required(title,"quest title");Objects.requireNonNull(domain);
            causeHypothesis=required(causeHypothesis,"hypothesis");Objects.requireNonNull(evidence);
            finishCondition=required(finishCondition,"finish condition");
            if(durationSeconds<=0||!voluntary||!pauseAllowed)
                throw new IllegalArgumentException("Quests must be timed, voluntary and pausable");
        }
        public Node asNode(Vec3 position) {
            return new Node(id,Kind.QUEST,title,position,Map.of("duration_s",(double)durationSeconds),
                    Map.of("domain",domain.name(),"evidence",evidence.name(),"cause_hypothesis",causeHypothesis,
                           "finish_condition",finishCondition,"voluntary","true","pause_allowed","true"));
        }
        public String consoleLine(){return "["+id+"] "+title+" | "+durationSeconds+"s | voluntary | pause allowed | "+evidence;}
    }

    public record Voxel(String nodeId,int x,int y,int z,String blockId) { }

    /** Inert Minecraft placement plan only; it performs no server connection or world mutation. */
    public static List<Voxel> minecraftPlan(Snapshot snapshot,Map<Kind,String> palette) {
        List<Voxel> plan=new ArrayList<>();Set<String> occupied=new HashSet<>();
        for(Node node:snapshot.nodes()){
            String block=palette.get(node.kind());if(block==null)continue;
            if(!BLOCK_ID.matcher(block).matches()) throw new IllegalArgumentException("Invalid block ID: "+block);
            int x=voxel(node.position().x()),y=voxel(node.position().y()),z=voxel(node.position().z());
            String key=x+","+y+","+z;
            if(!occupied.add(key)) throw new IllegalArgumentException("Voxel collision at "+key);
            plan.add(new Voxel(node.id(),x,y,z,block));
        }
        return List.copyOf(plan);
    }

    private static String json(Snapshot s) {
        StringBuilder b=new StringBuilder();
        b.append("{\n  \"schemaVersion\": ").append(q(s.schema())).append(",\n")
         .append("  \"runId\": ").append(q(s.runId())).append(",\n")
         .append("  \"tick\": ").append(s.tick()).append(",\n")
         .append("  \"simulationTimeSeconds\": ").append(s.timeSeconds()).append(",\n  \"nodes\": [");
        for(int i=0;i<s.nodes().size();i++){
            Node n=s.nodes().get(i);if(i>0)b.append(',');
            b.append("\n    {\"id\":").append(q(n.id())).append(",\"kind\":").append(q(n.kind().name()))
             .append(",\"label\":").append(q(n.label())).append(",\"position\":{\"x\":").append(n.position().x())
             .append(",\"y\":").append(n.position().y()).append(",\"z\":").append(n.position().z()).append("},\"numericValues\":{");
            int k=0;for(var e:new TreeMap<>(n.values()).entrySet()){if(k++>0)b.append(',');b.append(q(e.getKey())).append(':').append(e.getValue());}
            b.append("},\"labels\":{");k=0;for(var e:new TreeMap<>(n.labels()).entrySet()){if(k++>0)b.append(',');b.append(q(e.getKey())).append(':').append(q(e.getValue()));}
            b.append("}}");
        }
        b.append("\n  ],\n  \"edges\": [");
        for(int i=0;i<s.edges().size();i++){Edge e=s.edges().get(i);if(i>0)b.append(',');
            b.append("\n    {\"id\":").append(q(e.id())).append(",\"from\":").append(q(e.from()))
             .append(",\"to\":").append(q(e.to())).append(",\"relation\":").append(q(e.relation())).append("}");}
        return b.append("\n  ]\n}\n").toString();
    }
    private static String q(String s){return "\""+s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r").replace("\t","\\t")+"\"";}
    private static String required(String s,String name){if(s==null||s.isBlank())throw new IllegalArgumentException(name+" must not be blank");return s;}
    private static void finite(double v,String name){if(!Double.isFinite(v))throw new IllegalArgumentException(name+" must be finite");}
    private static int voxel(double v){if(v<Integer.MIN_VALUE||v>Integer.MAX_VALUE||!Double.isFinite(v))throw new IllegalArgumentException("Voxel coordinate out of range");return (int)Math.round(v);}

    private static Snapshot sample(){
        Node unit=new Node("agent-01",Kind.UNIT,"Explorer",new Vec3(2,1,0),Map.of("energy",.8),Map.of("team","AZUR"));
        Node tree=new Node("tree-01",Kind.TERRAIN,"Oak",new Vec3(4,3,0),Map.of("growth",.6),Map.of("world","SYNTHETIC"));
        Quest q=new Quest("Q-SCENE-001","Make one concept visible",Domain.LEARNING,
                "A named, sourced concept can be inspected as a scene node.",Evidence.MODEL,600,true,true,
                "One labelled node appears in the inspector.");
        return new Snapshot(SCHEMA,"synthetic-seed-42",0,0,List.of(unit,tree,q.asNode(new Vec3(1,4,0))),
                List.of(new Edge("rel-01","agent-01","tree-01","OBSERVES")));
    }
    public static void main(String[] args){
        if(args.length>0&&"--test".equals(args[0])){tests();return;}
        Snapshot s=sample();System.out.print(s.toJson());Camera c=new Camera(1000,700,32,0,0,0);
        for(Node n:s.nodes())System.err.println(n.id()+" | grid="+project2D(n.position(),c)+" | iso="+projectIsometric(n.position(),c));
    }
    private static void tests(){
        assertions=0;Snapshot s=sample();check(s.nodes().size()==3,"three snapshot nodes");check(s.edges().size()==1,"one relationship edge");
        expect(IllegalArgumentException.class,()->new Vec3(Double.NaN,0,0),"reject NaN position");
        expect(IllegalArgumentException.class,()->new Snapshot(SCHEMA,"dup",0,0,List.of(s.nodes().get(0),s.nodes().get(0)),List.of()),"reject duplicate node IDs");
        expect(IllegalArgumentException.class,()->new Snapshot(SCHEMA,"dangling",0,0,List.of(s.nodes().get(0)),List.of(new Edge("e","agent-01","unknown","LINK"))),"reject dangling edge");
        Camera c=new Camera(800,600,10,0,0,0);ScreenPoint p=project2D(new Vec3(2,3,4),c);
        check(close(p.x(),420)&&close(p.y(),270),"2D camera transform");
        Camera iso=new Camera(800,600,2,0,0,0);ScreenPoint ground=projectIsometric(new Vec3(0,0,0),iso);
        ScreenPoint raised=projectIsometric(new Vec3(2,0,2),iso);
        check(close(ground.x(),400)&&close(ground.y(),300),"isometric origin");check(raised.y()<ground.y(),"isometric elevation");
        Node plotted=new Node("plot",Kind.UNIT,"Plot",new Vec3(0,0,0),Map.of("speed",2.0,"energy",.5),Map.of());
        ScreenPoint axis=projectVariables(plotted,new Axis("speed","Speed","m/s",0,4),new Axis("energy","Energy","ratio",0,1),800,600,40);
        check(close(axis.x(),400)&&close(axis.y(),300),"variable axis projection");
        expect(IllegalArgumentException.class,()->projectVariables(plotted,new Axis("missing","Missing","1",0,1),new Axis("energy","Energy","ratio",0,1),800,600,40),"reject missing axis variable");
        check(s.toJson().equals(s.toJson())&&s.toJson().contains(SCHEMA),"deterministic versioned JSON");
        List<Voxel> voxels=minecraftPlan(s,Map.of(Kind.TERRAIN,"minecraft:oak_log"));
        check(voxels.size()==1&&voxels.get(0).blockId().equals("minecraft:oak_log"),"voxel palette mapping");
        check(voxels.get(0).x()==4&&voxels.get(0).y()==3,"voxel coordinate mapping");
        expect(IllegalArgumentException.class,()->minecraftPlan(s,Map.of(Kind.TERRAIN,"../unsafe")),"reject invalid namespaced block ID");
        Snapshot clash=new Snapshot(SCHEMA,"clash",0,0,List.of(new Node("a",Kind.TERRAIN,"A",new Vec3(1.1,1,1),Map.of(),Map.of()),
                new Node("b",Kind.TERRAIN,"B",new Vec3(1.2,1,1),Map.of(),Map.of())),List.of());
        expect(IllegalArgumentException.class,()->minecraftPlan(clash,Map.of(Kind.TERRAIN,"minecraft:stone")),"reject voxel collisions");
        Quest q=new Quest("Q1","Learn",Domain.LEARNING,"Test one small explanation.",Evidence.MODEL,300,true,true,"One note saved.");
        check(q.asNode(new Vec3(0,0,0)).kind()==Kind.QUEST,"quest maps to scene node");check(q.consoleLine().contains("voluntary"),"quest summary is explicit");
        expect(IllegalArgumentException.class,()->new Quest("Q","Forced",Domain.MOVEMENT,"x",Evidence.MODEL,300,false,true,"done"),"reject non-voluntary quest");
        expect(IllegalArgumentException.class,()->new Quest("Q","No pause",Domain.SLEEP,"x",Evidence.MODEL,300,true,false,"done"),"reject non-pausable quest");
        check(s.nodes().stream().anyMatch(n->n.kind()==Kind.QUEST),"snapshot includes quest card");
        System.out.println(assertions+" assertions passed.");
    }
    private static void check(boolean ok,String name){if(!ok)throw new AssertionError("FAILED: "+name);assertions++;System.out.println("PASS "+name);}
    private static void expect(Class<? extends Throwable> type,Runnable f,String name){try{f.run();}catch(Throwable ex){if(type.isInstance(ex)){check(true,name);return;}throw new AssertionError("FAILED: "+name,ex);}throw new AssertionError("FAILED: "+name+" (no exception)");}
    private static boolean close(double a,double b){return Math.abs(a-b)<1e-9;}
}
