package matrixgame.infinitycanvas;

import java.math.BigDecimal;

/** Fast deterministic regression checks for the 3D-world / 2D-view core. */
public final class CoreSelfTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        WorldSnapshot world=WorldSnapshot.createLifeFlow(42042L);
        check(world.entities.size()==152,"LifeFlow representative population count");
        world.validate();
        int before=world.entities.size();
        world.stepTime(WorldSnapshot.DAYS_PER_YEAR);
        check(world.entities.size()==before,"Population count must stay stable");
        check(world.xp==100&&world.questDone,"One-year quest must award voluntary XP");
        for(WorldEntity3D e:world.entities)check(Double.isFinite(e.position.x)&&Double.isFinite(e.position.y)&&Double.isFinite(e.position.z),"XYZ must remain finite");

        InfinityZoomCamera2D camera=new InfinityZoomCamera2D();
        camera.setAxes(CanvasField.X,CanvasField.Z,CanvasField.Y);
        double initial=camera.zoomPower;
        camera.zoomBy(-30.0);
        check(camera.zoomPower<initial-29.9,"Zoom state must pass former lower clamp");
        BigDecimal old=camera.centerX;
        camera.panPixels(1.0,0.0);
        check(camera.centerX.compareTo(old)!=0,"Deep zoom pan must retain subpixel world delta");
        camera.zoomBy(60.0);
        check(camera.zoomPower>30.0,"Zoom state must pass former upper clamp");
        ScreenProjection p=camera.project(world.entities.get(0),1000,700,-100,100);
        check(Double.isFinite(p.x)&&Double.isFinite(p.y),"Orthographic projection must be finite");
        System.out.println("Infinity Canvas 0.5.0 core self-test PASS · 3D world / 2D orthographic view / unbounded zoomPower / BigDecimal pan / LifeFlow");
    }
}
