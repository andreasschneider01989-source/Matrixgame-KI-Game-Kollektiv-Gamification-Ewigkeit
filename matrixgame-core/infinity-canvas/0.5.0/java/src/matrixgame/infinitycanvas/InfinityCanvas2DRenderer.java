package matrixgame.infinitycanvas;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.InputEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseWheelListener;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Flat 2D orthographic renderer for WorldSnapshot's true 3D entities.
 * It intentionally has no perspective transform, rotation matrix or orbit input.
 */
public final class InfinityCanvas2DRenderer extends JPanel {
    private static final long serialVersionUID=1L;
    private static final MathContext MC=MathContext.DECIMAL128;
    public interface SelectionListener { void selected(WorldEntity3D entity); }

    private WorldSnapshot world;
    private final InfinityZoomCamera2D camera;
    private WorldEntity3D selected;
    private SelectionListener selectionListener;
    private Point last;
    private boolean panDrag=false,moveDrag=false;

    public InfinityCanvas2DRenderer(WorldSnapshot world,InfinityZoomCamera2D camera){
        this.world=world;this.camera=camera;setBackground(new Color(4,14,10));setFocusable(true);setPreferredSize(new java.awt.Dimension(850,700));
        addMouseListener(new MouseAdapter(){
            @Override public void mousePressed(MouseEvent e){
                requestFocusInWindow();last=e.getPoint();
                panDrag=SwingUtilities.isRightMouseButton(e)||SwingUtilities.isMiddleMouseButton(e)||(e.getModifiersEx()&InputEvent.SHIFT_DOWN_MASK)!=0;
                moveDrag=!panDrag&&(e.getModifiersEx()&InputEvent.ALT_DOWN_MASK)!=0&&selected!=null;
            }
            @Override public void mouseReleased(MouseEvent e){
                if(last!=null&&!panDrag&&!moveDrag&&SwingUtilities.isLeftMouseButton(e)){selected=hit(e.getPoint());if(selectionListener!=null)selectionListener.selected(selected);}
                last=null;panDrag=false;moveDrag=false;repaint();
            }
        });
        addMouseMotionListener(new MouseMotionAdapter(){
            @Override public void mouseDragged(MouseEvent e){
                if(last==null)return;int dx=e.getX()-last.x,dy=e.getY()-last.y;
                if(panDrag){camera.panPixels(dx,dy);repaint();}
                else if(moveDrag&&selected!=null){
                    BigDecimal sx=camera.scaleDecimal().multiply(BigDecimal.valueOf(camera.scaleX),MC);
                    BigDecimal sy=camera.scaleDecimal().multiply(BigDecimal.valueOf(camera.scaleY),MC);
                    BigDecimal wx=BigDecimal.valueOf(e.getX()-getWidth()/2.0).divide(sx,MC).add(camera.centerX,MC);
                    BigDecimal wy=BigDecimal.valueOf(-(e.getY()-getHeight()/2.0)).divide(sy,MC).add(camera.centerY,MC);
                    selected.setValue(camera.axisX,wx.doubleValue());selected.setValue(camera.axisY,wy.doubleValue());repaint();
                }
                last=e.getPoint();
            }
        });
        addMouseWheelListener(new MouseWheelListener(){@Override public void mouseWheelMoved(java.awt.event.MouseWheelEvent e){camera.zoomAt(e.getPreciseWheelRotation(),e.getX(),e.getY(),getWidth(),getHeight());repaint();}});
    }

    public void setWorld(WorldSnapshot world){
        this.world=world;
        if(selected!=null){
            boolean found=false;
            for(WorldEntity3D e:world.entities)if(e.id.equals(selected.id)){selected=e;found=true;break;}
            if(!found)selected=world.entities.isEmpty()?null:world.entities.get(0);
        } else if(!world.entities.isEmpty()) selected=world.entities.get(0);
        if(selectionListener!=null)selectionListener.selected(selected);
        repaint();
    }
    public WorldSnapshot getWorld(){return world;}
    public InfinityZoomCamera2D getCamera(){return camera;}
    public WorldEntity3D getSelected(){return selected;}
    public void setSelected(WorldEntity3D entity){selected=entity;if(selectionListener!=null)selectionListener.selected(entity);repaint();}
    public void setSelectionListener(SelectionListener listener){selectionListener=listener;}

    private double[] depthRange(){double min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY;for(WorldEntity3D e:world.entities){double d=e.value(camera.depthAxis);min=Math.min(min,d);max=Math.max(max,d);}return new double[]{min,max};}
    private WorldEntity3D hit(Point point){
        double[] r=depthRange();WorldEntity3D hit=null;double best=Double.POSITIVE_INFINITY;
        for(WorldEntity3D e:world.entities){ScreenProjection p=camera.project(e,getWidth(),getHeight(),r[0],r[1]);if(!p.visible)continue;double d=Point.distance(point.x,point.y,p.x,p.y);if(d<Math.max(8,p.radius+4)&&d<best){best=d;hit=e;}}
        return hit;
    }

    @Override protected void paintComponent(Graphics graphics){
        super.paintComponent(graphics);Graphics2D g=(Graphics2D)graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0,0,new Color(12,39,27),getWidth(),getHeight(),new Color(3,11,8)));g.fillRect(0,0,getWidth(),getHeight());
        drawGrid(g);
        final double[] range=depthRange();List<WorldEntity3D> ordered=new ArrayList<WorldEntity3D>(world.entities);
        Collections.sort(ordered,new Comparator<WorldEntity3D>(){@Override public int compare(WorldEntity3D a,WorldEntity3D b){return Double.compare(a.value(camera.depthAxis),b.value(camera.depthAxis));}});
        for(WorldEntity3D entity:ordered)drawEntity(g,entity,range);
        drawOverlay(g,range);g.dispose();
    }

    private void drawEntity(Graphics2D g,WorldEntity3D entity,double[] range){
        ScreenProjection p=camera.project(entity,getWidth(),getHeight(),range[0],range[1]);
        if(!p.visible||p.x<-70||p.y<-70||p.x>getWidth()+70||p.y>getHeight()+70)return;
        int radius=(int)Math.max(2,Math.min(28,p.radius));
        int alpha=(int)Math.max(45,Math.min(255,p.alpha*255));
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,alpha/255f));g.setColor(entity.color);
        g.fillOval((int)p.x-radius,(int)p.y-radius,radius*2,radius*2);
        g.setComposite(AlphaComposite.SrcOver);g.setColor(entity==selected?new Color(255,241,165):new Color(220,255,237,150));
        g.setStroke(new BasicStroke(entity==selected?2.5f:1f));g.drawOval((int)p.x-radius-2,(int)p.y-radius-2,radius*2+4,radius*2+4);
        if(entity==selected){g.setColor(Color.WHITE);g.drawString(entity.id,(int)p.x+10,(int)p.y-9);}
    }

    private void drawGrid(Graphics2D g){
        double scale=camera.renderScale();if(!Double.isFinite(scale)||scale<=0)return;
        g.setColor(new Color(93,169,129,28));
        for(int x=0;x<=getWidth();x+=70)g.drawLine(x,0,x,getHeight());
        for(int y=0;y<=getHeight();y+=70)g.drawLine(0,y,getWidth(),y);
        g.setColor(new Color(150,216,180,90));g.drawLine(getWidth()/2,0,getWidth()/2,getHeight());g.drawLine(0,getHeight()/2,getWidth(),getHeight()/2);
    }

    private void drawOverlay(Graphics2D g,double[] depth){
        g.setColor(new Color(205,245,224));g.drawString("2D ORTHOGRAPHIC VIEW · 3D WORLD DATA · "+camera.axisX+" / "+camera.axisY+" · DEPTH="+camera.depthAxis,14,18);
        g.setColor(new Color(145,199,169));g.drawString("Tiefe: "+String.format(java.util.Locale.ROOT,"%.3g",depth[0])+" → "+String.format(java.util.Locale.ROOT,"%.3g",depth[1]),14,36);
        if(camera.zoomPower < -12 || camera.zoomPower > 12){g.setColor(new Color(205,245,224));g.drawString(camera.zoomPower < -12 ? "MACRO SCALE · log zoom continues" : "DETAIL SCALE · no finer source data loaded",14,54);}
    }
}