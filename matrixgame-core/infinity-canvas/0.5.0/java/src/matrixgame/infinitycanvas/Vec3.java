package matrixgame.infinitycanvas;

/** Three-dimensional vector used by world state and physics; never a screen coordinate. */
public final class Vec3 {
    public double x, y, z;
    public Vec3() { this(0,0,0); }
    public Vec3(double x,double y,double z) { this.x=x;this.y=y;this.z=z; }
    public Vec3 copy() { return new Vec3(x,y,z); }
    public double length() { return Math.sqrt(x*x+y*y+z*z); }
    public double distance(Vec3 other) { double dx=x-other.x,dy=y-other.y,dz=z-other.z;return Math.sqrt(dx*dx+dy*dy+dz*dz); }
    public void add(Vec3 other) { x+=other.x;y+=other.y;z+=other.z; }
    public void scale(double factor) { x*=factor;y*=factor;z*=factor; }
    public double get(CanvasField field) {
        switch(field){case X:return x;case Y:return y;case Z:return z;default:return 0;}
    }
    public void set(CanvasField field,double value) {
        switch(field){case X:x=value;break;case Y:y=value;break;case Z:z=value;break;default:break;}
    }
}