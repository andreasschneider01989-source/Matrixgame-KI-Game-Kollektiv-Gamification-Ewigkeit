package matrixgame.infinitycanvas;

/** Screen-space projection record. It contains pixels and depth metadata, never world geometry. */
public final class ScreenProjection {
    public final double x,y,depth,depthNorm,radius,alpha;
    public final boolean visible;
    public ScreenProjection(double x,double y,double depth,double depthNorm,double radius,double alpha,boolean visible){
        this.x=x;this.y=y;this.depth=depth;this.depthNorm=depthNorm;this.radius=radius;this.alpha=alpha;this.visible=visible;
    }
}