package matrixgame.infinitycanvas;

import java.awt.Color;

/** Version-neutral 3D entity. Rendering adapters read this object but do not alter its dimensionality. */
public final class WorldEntity3D {
    public String id, groupId, label;
    public Vec3 position = new Vec3();
    public Vec3 velocity = new Vec3();
    public double radius = 3.0, mass = 1.0, energy = 0.0, ageDays = 0.0;
    public int generation = 0;
    public Color color = new Color(100,220,170);
    public double meanLifeDays = 0.0, annualRate = 0.0;

    public double value(CanvasField field) {
        switch(field){
            case X:case Y:case Z:return position.get(field);
            case VX:return velocity.x;case VY:return velocity.y;case VZ:return velocity.z;
            case RADIUS:return radius;case MASS:return mass;case ENERGY:return energy;
            case AGE_DAYS:return ageDays;case GENERATION:return generation;
            default:return 0.0;
        }
    }
    public void setValue(CanvasField field,double value) {
        switch(field){
            case X:case Y:case Z:position.set(field,value);break;
            case VX:velocity.x=value;break;case VY:velocity.y=value;break;case VZ:velocity.z=value;break;
            case RADIUS:radius=Math.max(0,value);break;case MASS:mass=Math.max(0,value);break;
            case ENERGY:energy=value;break;case AGE_DAYS:ageDays=Math.max(0,value);break;
            case GENERATION:generation=(int)Math.max(0,Math.floor(value));break;
            default:break;
        }
    }
    public WorldEntity3D copy() {
        WorldEntity3D e=new WorldEntity3D();e.id=id;e.groupId=groupId;e.label=label;e.position=position.copy();e.velocity=velocity.copy();
        e.radius=radius;e.mass=mass;e.energy=energy;e.ageDays=ageDays;e.generation=generation;e.color=color;e.meanLifeDays=meanLifeDays;e.annualRate=annualRate;return e;
    }
}