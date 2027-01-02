package matrixgame.infinitycanvas;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;

/**
 * Logarithmic 2D orthographic camera for arbitrary variable-to-screen mapping.
 * World XYZ remains untouched. BigDecimal camera centres preserve tiny pan
 * increments at deep zoom; zoomPower has no min/max state clamp.
 */
public final class InfinityZoomCamera2D {
    private static final MathContext MC= MathContext.DECIMAL128;
    public CanvasField axisX=CanvasField.X,axisY=CanvasField.Y,depthAxis=CanvasField.Z;
    public double zoomPower=1.5,depthGain=.62,scaleX=1,scaleY=1;
    public BigDecimal centerX=BigDecimal.ZERO,centerY=BigDecimal.ZERO;

    public BigDecimal scaleDecimal(){
        int whole=(int)Math.floor(zoomPower);double fraction=zoomPower-whole;
        BigDecimal mantissa=BigDecimal.valueOf(Math.pow(2.0,fraction)),two=BigDecimal.valueOf(2);
        if(whole>=0)return mantissa.multiply(two.pow(whole),MC);
        return mantissa.divide(two.pow(-whole),MC);
    }
    public BigDecimal worldUnitsPerPixelDecimal(){return BigDecimal.ONE.divide(scaleDecimal(),MC);}
    public double worldUnitsPerPixel(){return worldUnitsPerPixelDecimal().doubleValue();}
    public double renderScale(){return scaleDecimal().doubleValue();}
    public void zoomBy(double deltaPower){zoomPower+=deltaPower;}
    public void panPixels(double dx,double dy){BigDecimal u=worldUnitsPerPixelDecimal();centerX=centerX.subtract(BigDecimal.valueOf(dx).multiply(u,MC),MC);centerY=centerY.add(BigDecimal.valueOf(dy).multiply(u,MC),MC);}
    public void panWorld(double dx,double dy){centerX=centerX.add(BigDecimal.valueOf(dx),MC);centerY=centerY.add(BigDecimal.valueOf(dy),MC);}
    public void zoomAt(double wheelDelta,double sx,double sy,int width,int height){
        BigDecimal oldU=worldUnitsPerPixelDecimal();
        BigDecimal anchorX=centerX.add(BigDecimal.valueOf(sx-width/2.0).multiply(oldU,MC),MC);
        BigDecimal anchorY=centerY.subtract(BigDecimal.valueOf(sy-height/2.0).multiply(oldU,MC),MC);
        zoomBy(-wheelDelta*.0015);BigDecimal newU=worldUnitsPerPixelDecimal();
        centerX=anchorX.subtract(BigDecimal.valueOf(sx-width/2.0).multiply(newU,MC),MC);
        centerY=anchorY.add(BigDecimal.valueOf(sy-height/2.0).multiply(newU,MC),MC);
    }
    public void setAxes(CanvasField x,CanvasField y,CanvasField depth){if(x==y)throw new IllegalArgumentException("Bildschirm-X und Bildschirm-Y müssen unterschiedlich sein.");axisX=x;axisY=y;depthAxis=depth;centerX=BigDecimal.ZERO;centerY=BigDecimal.ZERO;}
    public void fit(List<WorldEntity3D> entities,int width,int height){
        if(entities.isEmpty()){centerX=BigDecimal.ZERO;centerY=BigDecimal.ZERO;zoomPower=0;return;}
        double minX=Double.POSITIVE_INFINITY,maxX=Double.NEGATIVE_INFINITY,minY=Double.POSITIVE_INFINITY,maxY=Double.NEGATIVE_INFINITY;
        for(WorldEntity3D e:entities){double x=e.value(axisX),y=e.value(axisY);minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);}
        double spanX=Math.max(1e-9,maxX-minX),spanY=Math.max(1e-9,maxY-minY);double target=Math.min((width-120.0)/spanX,(height-120.0)/spanY);
        zoomPower=Math.log(target)/Math.log(2.0);centerX=BigDecimal.valueOf((minX+maxX)/2.0);centerY=BigDecimal.valueOf((minY+maxY)/2.0);
    }
    public void focus(WorldEntity3D entity){if(entity==null)return;centerX=BigDecimal.valueOf(entity.value(axisX));centerY=BigDecimal.valueOf(entity.value(axisY));}
    public ScreenProjection project(WorldEntity3D entity,int width,int height,double depthMin,double depthMax){
        BigDecimal dx=BigDecimal.valueOf(entity.value(axisX)).subtract(centerX,MC),dy=BigDecimal.valueOf(entity.value(axisY)).subtract(centerY,MC);
        BigDecimal scale=scaleDecimal();double px=width/2.0+dx.multiply(scale,MC).multiply(BigDecimal.valueOf(scaleX),MC).doubleValue();
        double py=height/2.0-dy.multiply(scale,MC).multiply(BigDecimal.valueOf(scaleY),MC).doubleValue();
        double d=entity.value(depthAxis),span=depthMax-depthMin,norm=span>1e-12?Math.max(0,Math.min(1,(d-depthMin)/span)):.5;
        double r=Math.max(1.6,Math.min(24,entity.radius*renderScale()))*(1+depthGain*(norm-.5));
        return new ScreenProjection(px,py,d,norm,r,.52+.43*norm,Double.isFinite(px)&&Double.isFinite(py));
    }
    public void reset(){axisX=CanvasField.X;axisY=CanvasField.Y;depthAxis=CanvasField.Z;zoomPower=1.5;depthGain=.62;scaleX=1;scaleY=1;centerX=BigDecimal.ZERO;centerY=BigDecimal.ZERO;}
}