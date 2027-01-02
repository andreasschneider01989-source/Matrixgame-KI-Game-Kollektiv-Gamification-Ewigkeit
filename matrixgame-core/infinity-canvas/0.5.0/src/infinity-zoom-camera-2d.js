/*
 * Matrixgame Infinity Canvas v0.5.0 — 2D orthographic camera for 3D world data.
 * No perspective projection, no orbit camera and no zoom min/max state clamp.
 * The world remains XYZ; the viewport chooses two variables for screen axes and
 * one variable for depth ordering / visual encoding.
 */
(function (root, factory) {
  const api = factory();
  if (typeof module !== 'undefined' && module.exports) module.exports = api;
  if (root) root.MatrixgameInfinityZoom2D = api;
})(typeof globalThis !== 'undefined' ? globalThis : this, function () {
  'use strict';
  const VERSION = '0.5.0';
  const FIELDS = Object.freeze([
    { id: 'x', label: 'Position X', group: 'Raum' }, { id: 'y', label: 'Position Y', group: 'Raum' },
    { id: 'z', label: 'Position Z / Tiefe', group: 'Raum' }, { id: 'vx', label: 'Geschwindigkeit X', group: 'Bewegung' },
    { id: 'vy', label: 'Geschwindigkeit Y', group: 'Bewegung' }, { id: 'vz', label: 'Geschwindigkeit Z', group: 'Bewegung' },
    { id: 'radius', label: 'Radius', group: 'Eigenschaften' }, { id: 'mass', label: 'Masse', group: 'Eigenschaften' },
    { id: 'energy', label: 'Energie', group: 'Eigenschaften' }, { id: 'ageDays', label: 'Alter (Tage)', group: 'Biologie' },
    { id: 'generation', label: 'Generation', group: 'Biologie' }
  ]);
  const finite = Number.isFinite;
  const clamp = (n, lo, hi) => Math.max(lo, Math.min(hi, n));
  const powerOfTwo = p => Math.pow(2, p);
  function addSplit(hi, lo, delta) {
    const sum = hi + delta, virtual = sum - hi;
    const error = (hi - (sum - virtual)) + (delta - virtual);
    const tail = lo + error, result = sum + tail;
    return [result, tail - (result - sum)];
  }
  function getValue(entity, field) {
    if (!entity) return 0;
    const pos = entity.position || entity.p || entity, vel = entity.velocity || entity.v || {};
    let value;
    switch (field) {
      case 'x': value = pos.x; break; case 'y': value = pos.y; break; case 'z': value = pos.z; break;
      case 'vx': value = vel.x; break; case 'vy': value = vel.y; break; case 'vz': value = vel.z; break;
      case 'radius': value = entity.radius; break; case 'mass': value = entity.mass ?? entity.body?.m ?? entity.baseMass; break;
      case 'energy': value = entity.energy; break; case 'ageDays': value = entity.ageDays ?? entity.cell?.ageDays; break;
      case 'generation': value = entity.generation ?? entity.cell?.generation; break;
      default: value = entity[field];
    }
    return finite(Number(value)) ? Number(value) : 0;
  }
  function setValue(entity, field, value) {
    if (!entity || !finite(value)) return false;
    if (entity.cell) return setValue(entity.cell, field, value);
    const pos = entity.position || entity.p || (entity.position = {x:0,y:0,z:0});
    const vel = entity.velocity || entity.v || (entity.velocity = {x:0,y:0,z:0});
    switch (field) {
      case 'x': pos.x=value; return true; case 'y': pos.y=value; return true; case 'z': pos.z=value; return true;
      case 'vx': vel.x=value; return true; case 'vy': vel.y=value; return true; case 'vz': vel.z=value; return true;
      case 'radius': entity.radius=Math.max(0,value); return true; case 'mass': entity.mass=Math.max(0,value); return true;
      case 'energy': entity.energy=value; return true; case 'ageDays': entity.ageDays=Math.max(0,value); return true;
      case 'generation': entity.generation=Math.max(0,Math.floor(value)); return true; default: return false;
    }
  }
  function camera(overrides = {}) {
    const base={version:VERSION,axisX:'x',axisY:'y',depthAxis:'z',centerX:0,centerXResidual:0,centerY:0,centerYResidual:0,zoomPower:1.5,depthGain:.62,scaleX:1,scaleY:1};
    return {...base,...overrides};
  }
  function scaleForPower(power) {
    if (power > 1023) return Infinity;
    if (power < -1074) return 0;
    return powerOfTwo(power);
  }
  function worldUnitsPerPixel(cam,axis='x') {
    const scale=axis==='y'?cam.scaleY:cam.scaleX, inverse=scaleForPower(-cam.zoomPower);
    return inverse/Math.max(1e-300,Math.abs(scale||1));
  }
  function relative(value,hi,lo){return (value-hi)-(lo||0);}
  function worldToScreen(x,y,cam,viewport) {
    const scale=scaleForPower(cam.zoomPower);
    if(!finite(scale)||scale===0)return {x:NaN,y:NaN,visible:false,scale};
    const dx=relative(x,cam.centerX,cam.centerXResidual)*scale*cam.scaleX;
    const dy=relative(y,cam.centerY,cam.centerYResidual)*scale*cam.scaleY;
    const sx=viewport.width/2+dx,sy=viewport.height/2-dy;
    return {x:sx,y:sy,visible:finite(sx)&&finite(sy),scale};
  }
  function project(entity,cam,viewport,depthRange=null) {
    const xv=getValue(entity,cam.axisX),yv=getValue(entity,cam.axisY),dv=getValue(entity,cam.depthAxis);
    const p=worldToScreen(xv,yv,cam,viewport),range=depthRange||{min:dv,max:dv},span=range.max-range.min;
    const depthNorm=span>1e-12?clamp((dv-range.min)/span,0,1):.5;
    const sourceRadius=Math.max(0,Number(entity.radius)||0),rawRadius=sourceRadius*(p.scale||0)*Math.sqrt(Math.abs(cam.scaleX*cam.scaleY));
    const radius=clamp(rawRadius,1.2,34)*(1+cam.depthGain*(depthNorm-.5));
    return {x:p.x,y:p.y,visible:p.visible,depth:dv,depthNorm,radius,alpha:.52+depthNorm*.43,xValue:xv,yValue:yv,scale:p.scale};
  }
  function addCenter(cam,axis,delta) {
    if(!finite(delta))return cam;
    if(axis==='x'){const [centerX,centerXResidual]=addSplit(cam.centerX,cam.centerXResidual,delta);return {...cam,centerX,centerXResidual};}
    const [centerY,centerYResidual]=addSplit(cam.centerY,cam.centerYResidual,delta);return {...cam,centerY,centerYResidual};
  }
  function panPixels(cam,dx,dy){return addCenter(addCenter(cam,'x',-dx*worldUnitsPerPixel(cam,'x')),'y',dy*worldUnitsPerPixel(cam,'y'));}
  function panWorld(cam,dx,dy){return addCenter(addCenter(cam,'x',dx),'y',dy);}
  function screenToWorld(point,cam,viewport) {
    const wx=(point.x-viewport.width/2)*worldUnitsPerPixel(cam,'x'),wy=-(point.y-viewport.height/2)*worldUnitsPerPixel(cam,'y');
    const [x,xResidual]=addSplit(cam.centerX,cam.centerXResidual,wx),[y,yResidual]=addSplit(cam.centerY,cam.centerYResidual,wy);
    return {x,xResidual,y,yResidual};
  }
  function zoomBy(cam,deltaPower){if(!finite(deltaPower))return cam;return {...cam,zoomPower:cam.zoomPower+deltaPower};}
  function zoomAt(cam,wheelDelta,pointer,viewport) {
    if(!pointer||!viewport)return zoomBy(cam,-wheelDelta*.0015);
    const before=screenToWorld(pointer,cam,viewport),next=zoomBy(cam,-wheelDelta*.0015),afterScale=scaleForPower(next.zoomPower);
    if(!finite(afterScale)||afterScale===0)return next;
    const dx=(pointer.x-viewport.width/2)/(afterScale*next.scaleX),dy=-(pointer.y-viewport.height/2)/(afterScale*next.scaleY);
    const [cx,crx]=addSplit(before.x,before.xResidual,-dx),[cy,cry]=addSplit(before.y,before.yResidual,-dy);
    return {...next,centerX:cx,centerXResidual:crx,centerY:cy,centerYResidual:cry};
  }
  function withAxes(cam,axisX,axisY,depthAxis) {
    const allowed=new Set(FIELDS.map(f=>f.id));
    if(!allowed.has(axisX)||!allowed.has(axisY)||!allowed.has(depthAxis))throw new Error('Unbekanntes Variablenfeld in der Achsenzuordnung.');
    return {...cam,axisX,axisY,depthAxis,centerX:0,centerXResidual:0,centerY:0,centerYResidual:0};
  }
  function fit(cam,entities,viewport,margin=72) {
    if(!Array.isArray(entities)||entities.length===0)return camera({...cam,centerX:0,centerY:0,centerXResidual:0,centerYResidual:0});
    let minX=Infinity,maxX=-Infinity,minY=Infinity,maxY=-Infinity;
    for(const e of entities){const x=getValue(e,cam.axisX),y=getValue(e,cam.axisY);if(x<minX)minX=x;if(x>maxX)maxX=x;if(y<minY)minY=y;if(y>maxY)maxY=y;}
    const spanX=Math.max(1e-9,maxX-minX),spanY=Math.max(1e-9,maxY-minY);
    const targetScale=Math.min((viewport.width-margin*2)/spanX,(viewport.height-margin*2)/spanY);
    return {...cam,centerX:(minX+maxX)/2,centerXResidual:0,centerY:(minY+maxY)/2,centerYResidual:0,zoomPower:Math.log2(Math.max(1e-12,targetScale))};
  }
  function focus(cam,entity){if(!entity)return cam;return {...cam,centerX:getValue(entity,cam.axisX),centerXResidual:0,centerY:getValue(entity,cam.axisY),centerYResidual:0};}
  function depthBounds(entities,field) {
    if(!entities.length)return {min:0,max:1};let min=Infinity,max=-Infinity;
    for(const e of entities){const v=getValue(e,field);min=Math.min(min,v);max=Math.max(max,v);}return {min,max};
  }
  function pick(entities,mouse,cam,viewport,depthRange=null) {
    let selected=null,best=Infinity;
    for(const entity of entities){const p=project(entity,cam,viewport,depthRange);if(!p.visible)continue;const d=Math.hypot(mouse.x-p.x,mouse.y-p.y),limit=Math.max(7,p.radius+3);if(d<=limit&&d<best){best=d;selected=entity;}}
    return selected;
  }
  function formatZoom(power){if(!finite(power))return 'nicht endlich';const exponent=Math.floor(power),mantissa=powerOfTwo(power-exponent);return `${mantissa.toFixed(2)} × 2^${exponent}`;}
  return Object.freeze({VERSION,FIELDS,camera,getValue,setValue,scaleForPower,worldUnitsPerPixel,worldToScreen,project,panPixels,panWorld,screenToWorld,zoomBy,zoomAt,withAxes,fit,focus,depthBounds,pick,formatZoom});
});