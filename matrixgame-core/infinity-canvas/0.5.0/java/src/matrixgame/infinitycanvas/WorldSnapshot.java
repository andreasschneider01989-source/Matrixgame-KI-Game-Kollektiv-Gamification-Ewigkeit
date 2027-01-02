package matrixgame.infinitycanvas;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Canonical, renderer-independent world snapshot for the v0.5.0 adapter.
 * Entity positions, velocities, radii and masses are stored in 3D. A 2D view
 * is only a projection of this state; it is not the world representation.
 */
public final class WorldSnapshot {
    public static final String SCHEMA = "matrixgame.world-snapshot/0.5.0";
    public static final double DAYS_PER_YEAR = 365.2425;

    public final String schemaVersion = SCHEMA;
    public final long seed;
    public final List<WorldEntity3D> entities = new ArrayList<WorldEntity3D>();
    public final List<String> events = new ArrayList<String>();
    public long tick = 0;
    public double elapsedDays = 0;
    public long serial = 1000;
    public int xp = 0;
    public boolean questDone = false;
    public boolean flowMode = false;
    public String stage = "four-cell";

    private static final class GroupDef {
        final String id,name,shortName,rateLabel,note;
        final Color color;
        final int count;
        final double x,y,z,meanLifeDays,annualRate;
        GroupDef(String id,String name,String shortName,String rateLabel,String note,Color color,int count,
                 double x,double y,double z,double meanLifeDays,double annualRate) {
            this.id=id;this.name=name;this.shortName=shortName;this.rateLabel=rateLabel;this.note=note;
            this.color=color;this.count=count;this.x=x;this.y=y;this.z=z;this.meanLifeDays=meanLifeDays;this.annualRate=annualRate;
        }
    }

    private static final GroupDef[] GROUPS = new GroupDef[] {
        new GroupDef("gut","Darmepithel","Darm","wenige Tage","Didaktischer Mittelwert 4,5 Tage; Gewebeabschnitte unterscheiden sich.",new Color(111,226,180),22,-62,15,12,4.5,0),
        new GroupDef("blood","Rote Blutkörperchen","Blut","ca. 120 Tage","Lehrwert für rund 3–4 Monate.",new Color(255,133,133),22,0,-4,0,120,0),
        new GroupDef("fat","Fettzellen","Fett","ca. 10 % / Jahr","Die repräsentierte Gesamtzahl bleibt konstant.",new Color(255,199,110),18,-34,-55,-10,0,.10),
        new GroupDef("heart","Herzmuskelzellen","Herz","ca. 1 % / Jahr (jung)","Junger-Erwachsenen-Basiswert; real altersabhängig.",new Color(255,155,114),16,18,8,6,0,.01),
        new GroupDef("cortex","Neokortikale Neuronen","Kortex","kein Austausch im Basismodell","Adulte Kortex-Neuronen werden hier nicht ersetzt.",new Color(131,200,255),16,10,63,4,0,0),
        new GroupDef("oligo","Oligodendrozyten","Oligo","ca. 1 von 300 / Jahr","Sehr langlebige Zellpopulation.",new Color(197,165,255),14,42,54,-8,0,1.0/300.0),
        new GroupDef("myelin","Myelin-Komponenten","Myelin","hoher Austausch · Rate offen","Qualitativ dynamisch; keine Rate erfunden.",new Color(139,226,255),14,62,42,10,0,0),
        new GroupDef("lens","Linsenkern-Kristalline","Linse","sehr persistent","Kernproteine überwiegend früh angelegt.",new Color(231,228,255),10,8,92,14,0,0),
        new GroupDef("tendon","Achillessehnen-Kern","Sehne","nahezu kein Austausch","Zentraler Bereich wird nach Wachstum kaum erneuert.",new Color(215,198,165),10,60,-40,-12,0,0),
        new GroupDef("cartilage","Gelenkknorpel-Kollagen","Knorpel","nahezu kein Austausch","Zentrales Knorpelkollagen wird kaum ersetzt.",new Color(168,193,173),10,-8,-86,2,0,0)
    };

    private WorldSnapshot(long seed) { this.seed=seed; }

    public static WorldSnapshot createEmbryo(long seed,int count) {
        WorldSnapshot world=new WorldSnapshot(seed);world.createEmbryo(count);return world;
    }
    public static WorldSnapshot createLifeFlow(long seed) {
        WorldSnapshot world=new WorldSnapshot(seed);world.createLifeFlow();return world;
    }

    private void createEmbryo(int count) {
        entities.clear();flowMode=false;
        stage=count==1?"zygote":count==2?"two-cell":count==4?"four-cell":count==8?"eight-cell":count==16?"morula":"blastocyst";
        Random random=new Random(seed+count);
        for(int i=0;i<count;i++){
            WorldEntity3D e=new WorldEntity3D();e.id="embryo-cell-"+String.format(Locale.ROOT,"%03d",i+1);e.label="Blastomere";e.groupId="embryo";e.color=new Color(96,210,239);e.radius=14.0/Math.cbrt(count);e.mass=1.0/count;
            if(count==1)e.position=new Vec3(0,0,0);
            else if(count==2)e.position=new Vec3(i==0?-e.radius:e.radius,0,0);
            else if(count==4){double k=e.radius/Math.sqrt(2);int[][] signs={{1,1,1},{1,-1,-1},{-1,1,-1},{-1,-1,1}};e.position=new Vec3(signs[i%4][0]*k,signs[i%4][1]*k,signs[i%4][2]*k);}
            else {double golden=Math.PI*(3-Math.sqrt(5));double y=1-2*(i+.5)/count;double r=Math.sqrt(Math.max(0,1-y*y));double a=golden*i;e.position=new Vec3(18*r*Math.cos(a),18*y,18*r*Math.sin(a));}
            e.position.x+=(random.nextDouble()-.5)*.05;e.position.y+=(random.nextDouble()-.5)*.05;entities.add(e);
        }
        log("Embryo-Welt erstellt · "+stage+" · 3D-Koordinaten / 2D-Ansicht");
    }

    private void createLifeFlow() {
        entities.clear();flowMode=true;Random rng=new Random(seed);
        for(GroupDef def:GROUPS){
            for(int i=0;i<def.count;i++){
                double yy=1-2*(i+.5)/def.count,rr=Math.sqrt(Math.max(0,1-yy*yy)),a=i*Math.PI*(3-Math.sqrt(5));
                WorldEntity3D e=new WorldEntity3D();e.id=def.id+"-"+String.format(Locale.ROOT,"%03d",i+1);e.label=def.shortName;e.groupId=def.id;e.color=def.color;
                e.position=new Vec3(def.x+Math.cos(a)*rr*7.2,def.y+yy*7.2,def.z+Math.sin(a)*rr*7.2);e.velocity=new Vec3();e.radius=3.3;e.mass=1;
                e.ageDays=rng.nextDouble()*Math.max(1,def.meanLifeDays>0?def.meanLifeDays:DAYS_PER_YEAR*12);e.meanLifeDays=def.meanLifeDays;e.annualRate=def.annualRate;entities.add(e);
            }
        }
        log("Körperfluss-Welt erstellt · 10 Populationen · "+entities.size()+" repräsentative 3D-Objekte");
    }

    public void setEmbryoStage(int count) { if(flowMode)flowMode=false;createEmbryo(count); }
    public void switchToLifeFlow() { tick=0;elapsedDays=0;serial=1000;xp=0;questDone=false;events.clear();createLifeFlow(); }
    public void reset() { tick=0;elapsedDays=0;serial=1000;xp=0;questDone=false;events.clear();if(flowMode)createLifeFlow();else createEmbryo(4); }

    public void stepTime(double days) {
        if(!(days>0&&days<=3650))throw new IllegalArgumentException("Zeitschritt muss 0 < Tage <= 3650 sein.");
        tick++;elapsedDays+=days;Random random=new Random(seed^(tick*0x9E3779B97F4A7C15L));int replaced=0;
        if(flowMode){
            for(int i=0;i<entities.size();i++){
                WorldEntity3D e=entities.get(i);e.ageDays+=days;
                double probability=e.meanLifeDays>0?1-Math.exp(-days/e.meanLifeDays):e.annualRate>0?1-Math.pow(1-e.annualRate,days/DAYS_PER_YEAR):0;
                if(probability>0&&random.nextDouble()<probability){WorldEntity3D n=e.copy();n.id=e.groupId+"-"+serial++;n.ageDays=0;n.generation=e.generation+1;entities.set(i,n);replaced++;}
            }
        } else applyMechanics();
        log("Zeitschritt +"+String.format(Locale.ROOT,"%.2f",days)+" Tage · "+replaced+" Objekte ersetzt");
        if(!questDone&&elapsedDays>=DAYS_PER_YEAR){questDone=true;xp+=100;log("QUEST ERFÜLLT: Muster bleibt – Material wechselt · +100 XP");}
    }

    /** Dimensionless 3D soft-contact solver used by the embryo teaching scenario. */
    public void mechanicsStep() {
        applyMechanics();tick++;log("3D-Mechanik-Tick · alle Positionen XYZ aktualisiert");
    }
    private void applyMechanics() {
        int n=entities.size();Vec3[] force=new Vec3[n];for(int i=0;i<n;i++)force[i]=new Vec3();
        for(int i=0;i<n;i++)for(int j=i+1;j<n;j++){
            WorldEntity3D a=entities.get(i),b=entities.get(j);double dx=b.position.x-a.position.x,dy=b.position.y-a.position.y,dz=b.position.z-a.position.z;double d=Math.sqrt(dx*dx+dy*dy+dz*dz)+1e-9;double overlap=a.radius+b.radius-d;
            if(overlap>0){double f=overlap*.025/d;force[i].x-=dx*f;force[i].y-=dy*f;force[i].z-=dz*f;force[j].x+=dx*f;force[j].y+=dy*f;force[j].z+=dz*f;}
        }
        for(int i=0;i<n;i++){WorldEntity3D e=entities.get(i);e.velocity.x=(e.velocity.x+force[i].x)*.82;e.velocity.y=(e.velocity.y+force[i].y)*.82;e.velocity.z=(e.velocity.z+force[i].z)*.82;e.position.x+=e.velocity.x;e.position.y+=e.velocity.y;e.position.z+=e.velocity.z;}
    }

    public int countGeneration(){int n=0;for(WorldEntity3D e:entities)if(e.generation>0)n++;return n;}
    public void log(String message){events.add("T"+tick+" · Tag "+String.format(Locale.ROOT,"%.1f",elapsedDays)+" · "+message);if(events.size()>400)events.remove(0);}
    public void validate(){if(!SCHEMA.equals(schemaVersion))throw new IllegalStateException("WorldSnapshot-Schema nicht unterstützt.");for(WorldEntity3D e:entities){if(e.position==null||e.velocity==null||!Double.isFinite(e.position.x)||!Double.isFinite(e.position.y)||!Double.isFinite(e.position.z))throw new IllegalStateException("Ungültige 3D-Koordinate: "+e.id);}}
    public List<WorldEntity3D> readOnlyEntities(){return Collections.unmodifiableList(entities);}
}