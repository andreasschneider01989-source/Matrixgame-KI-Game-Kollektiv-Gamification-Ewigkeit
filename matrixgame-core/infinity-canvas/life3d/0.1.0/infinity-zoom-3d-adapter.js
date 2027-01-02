(function (root, factory) {
  const api=factory();
  if(typeof module!=="undefined"&&module.exports) module.exports=api;
  if(root) root.MatrixgameInfinityZoom3D=api;
})(typeof globalThis!=="undefined"?globalThis:this,function(){
  "use strict";
  const clamp=(n,a,b)=>Math.max(a,Math.min(b,n));
  function camera(overrides={}) {
    return {target:{x:0,y:0,z:0},yaw:0.62,pitch:0.32,distance:170,focalLength:190,zoom:3.8,pan:{x:0,y:0},...overrides,
      target:{x:0,y:0,z:0,...(overrides.target||{})},pan:{x:0,y:0,...(overrides.pan||{})}};
  }
  function transform(point,cam) {
    const dx=point.x-cam.target.x,dy=point.y-cam.target.y,dz=point.z-cam.target.z;
    const cy=Math.cos(cam.yaw),sy=Math.sin(cam.yaw),x1=cy*dx-sy*dz,z1=sy*dx+cy*dz;
    const cp=Math.cos(cam.pitch),sp=Math.sin(cam.pitch),y2=cp*dy-sp*z1,z2=sp*dy+cp*z1;
    return {x:x1,y:y2,depth:cam.distance-z2};
  }
  function project(point,cam,viewport,radius=0) {
    const p=transform(point,cam),safeDepth=Math.max(20,p.depth),scale=(cam.focalLength/safeDepth)*cam.zoom;
    return {x:viewport.width/2+cam.pan.x+p.x*scale,y:viewport.height/2+cam.pan.y-p.y*scale,depth:p.depth,scale,radius:radius*scale};
  }
  function orbit(cam,dx,dy) { return {...cam,pan:{...cam.pan},target:{...cam.target},yaw:cam.yaw+dx*0.008,pitch:clamp(cam.pitch+dy*0.008,-1.35,1.35)}; }
  function pan(cam,dx,dy) { return {...cam,pan:{x:cam.pan.x+dx,y:cam.pan.y+dy},target:{...cam.target}}; }
  function zoomAt(cam,delta) { return {...cam,zoom:clamp(cam.zoom*Math.exp(-delta*0.001),0.18,7.5),pan:{...cam.pan},target:{...cam.target}}; }
  function fit(cam) { return {...cam,target:{x:0,y:0,z:0},yaw:0.62,pitch:0.32,distance:170,focalLength:190,zoom:3.8,pan:{x:0,y:0}}; }
  function pick(points,mouse,cam,viewport) {
    let selected=null,best=Infinity;
    for(const item of points) { const p=project(item.position,cam,viewport,item.radius),d=Math.hypot(mouse.x-p.x,mouse.y-p.y),limit=Math.max(7,p.radius);
      if(d<=limit&&d<best){best=d;selected=item;} }
    return selected;
  }
  return Object.freeze({camera,transform,project,orbit,pan,zoomAt,fit,pick});
});
