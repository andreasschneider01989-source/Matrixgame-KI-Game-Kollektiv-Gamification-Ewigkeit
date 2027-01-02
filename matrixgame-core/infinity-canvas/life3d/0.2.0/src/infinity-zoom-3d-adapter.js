/* Matrixgame logarithmic Infinity Zoom camera.
 * Camera depth is unbounded state; rendering switches LOD outside the ordinary viewport band.
 * Pan is world-space and inversely proportional to zoom depth, matching the legacy Java camera.
 */
(function(root,factory){
  const api=factory();
  if(typeof module!=="undefined"&&module.exports) module.exports=api;
  if(root) root.MatrixgameInfinityZoom3D=api;
})(typeof globalThis!=="undefined"?globalThis:this,function(){
  "use strict";
  const clamp=(n,a,b)=>Math.max(a,Math.min(b,n));
  const renderExponent=p=>clamp(p,-12,12);
  function camera(overrides={}){
    const base={target:{x:0,y:0,z:0},targetResidual:{x:0,y:0,z:0},yaw:0.62,pitch:0.32,distance:170,focalLength:190,zoomPower:1.925,pan:{x:0,y:0}};
    const c={...base,...overrides};
    c.target={...base.target,...(overrides.target||{})};
    c.targetResidual={...base.targetResidual,...(overrides.targetResidual||{})};
    c.pan={...base.pan,...(overrides.pan||{})};
    return c;
  }
  // Error-free two-sum keeps sub-pixel pan deltas when the camera centre is large.
  function addSplit(hi,lo,delta){
    const sum=hi+delta, virtual=sum-hi;
    const error=(hi-(sum-virtual))+(delta-virtual);
    const tail=lo+error, result=sum+tail, residual=tail-(result-sum);
    return [result,residual];
  }
  function addTarget(cam,axis,delta){
    const [hi,lo]=addSplit(cam.target[axis],cam.targetResidual[axis]||0,delta);
    const target={...cam.target,[axis]:hi},targetResidual={...cam.targetResidual,[axis]:lo};
    return {...cam,target,targetResidual,pan:{...cam.pan}};
  }
  function relativeCoordinate(value,cam,axis){return (value-cam.target[axis])-(cam.targetResidual[axis]||0);}
  function zoomScale(cam){return Math.pow(2,renderExponent(cam.zoomPower));}
  function worldUnitsPerPixel(cam){
    const depth=Math.max(1,cam.distance);
    const exponent=clamp(-cam.zoomPower,-900,900);
    return (depth/cam.focalLength)*Math.pow(2,exponent);
  }
  function transform(point,cam){
    const dx=relativeCoordinate(point.x,cam,"x"),dy=relativeCoordinate(point.y,cam,"y"),dz=relativeCoordinate(point.z,cam,"z");
    const cy=Math.cos(cam.yaw),sy=Math.sin(cam.yaw),x1=cy*dx-sy*dz,z1=sy*dx+cy*dz;
    const cp=Math.cos(cam.pitch),sp=Math.sin(cam.pitch),y2=cp*dy-sp*z1,z2=sp*dy+cp*z1;
    return {x:x1,y:y2,depth:cam.distance-z2};
  }
  function project(point,cam,viewport,radius=0){
    const p=transform(point,cam),safeDepth=Math.max(20,p.depth);
    const scale=(cam.focalLength/safeDepth)*zoomScale(cam);
    const x=viewport.width/2+cam.pan.x+p.x*scale;
    const y=viewport.height/2+cam.pan.y-p.y*scale;
    return {x,y,depth:p.depth,scale,radius:radius*scale};
  }
  function orbit(cam,dx,dy){return {...cam,target:{...cam.target},pan:{...cam.pan},yaw:cam.yaw+dx*.008,pitch:clamp(cam.pitch+dy*.008,-1.45,1.45)};}
  function pan(cam,dx,dy){
    const step=worldUnitsPerPixel(cam);
    return addTarget(addTarget(cam,"x",-dx*step),"y",dy*step);
  }
  function panByWorld(cam,dx,dy){return addTarget(addTarget(cam,"x",dx),"y",dy);}
  function zoomAt(cam,delta,pointer=null,viewport=null){
    const next={...cam,target:{...cam.target},pan:{...cam.pan},zoomPower:cam.zoomPower-delta*.0015};
    if(pointer&&viewport){
      const x=pointer.x-viewport.width/2-cam.pan.x;
      const y=pointer.y-viewport.height/2-cam.pan.y;
      const depth=Math.max(20,cam.distance);
      const base=depth/cam.focalLength;
      const oldScale=base*zoomScale(cam),newScale=base*zoomScale(next);
      if(Number.isFinite(oldScale)&&Number.isFinite(newScale)&&oldScale>0&&newScale>0){
        return addTarget(addTarget(next,"x",x*(1/oldScale-1/newScale)),"y",-y*(1/oldScale-1/newScale));
      }
    }
    return next;
  }
  function zoomBy(cam,deltaPower){return {...cam,target:{...cam.target},targetResidual:{...cam.targetResidual},pan:{...cam.pan},zoomPower:cam.zoomPower+deltaPower};}
  function fit(cam,mode="embryo"){
    return {...cam,target:{x:0,y:0,z:0},yaw:.62,pitch:.32,distance:170,focalLength:190,zoomPower:mode==="flow"?-.35:1.925,pan:{x:0,y:0}};
  }
  function lodLevel(power){
    if(power<=-8)return "macro";
    if(power>=8)return "micro";
    return "world";
  }
  function formatDepth(power){
    const exponent=Math.floor(power);
    const mantissa=Math.pow(2,power-exponent);
    return `${mantissa.toFixed(2)} × 2^${exponent}`;
  }
  function pick(points,mouse,cam,viewport){
    let selected=null,best=Infinity;
    for(const item of points){const p=project(item.position,cam,viewport,item.radius),d=Math.hypot(mouse.x-p.x,mouse.y-p.y),limit=Math.max(7,Math.abs(p.radius));
      if(d<=limit&&d<best){best=d;selected=item;}}
    return selected;
  }
  return Object.freeze({camera,transform,project,orbit,pan,panByWorld,zoomAt,zoomBy,fit,lodLevel,formatDepth,worldUnitsPerPixel,pick,zoomScale});
});