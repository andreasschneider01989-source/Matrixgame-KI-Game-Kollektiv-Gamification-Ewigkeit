/* Embedded Life3D engine: single-file distribution */
(function (root, factory) {
  const api = factory();
  if (typeof module !== "undefined" && module.exports) module.exports = api;
  if (root) root.MatrixgameLife3D = api;
})(typeof globalThis !== "undefined" ? globalThis : this, function () {
  "use strict";
  const VERSION = "0.1.0";
  const SCHEMA = "matrixgame.life3d.world/0.1.0";
  const STAGES = Object.freeze([
    { id: "zygote", label: "Zygote", expectedCells: 1, note: "Eine befruchtete Zelle; elterliche Vorkerne sind im Detailmodell nicht dargestellt." },
    { id: "two-cell", label: "2 Zellen", expectedCells: 2, note: "Erste Furchungsteilung. Die Tochterzellen sind im Lehrmodell gleich groß." },
    { id: "four-cell", label: "4 Zellen · Tetraeder", expectedCells: 4, note: "Vier Blastomeren in idealisierter tetraedrischer Anordnung." },
    { id: "eight-cell", label: "8 Zellen", expectedCells: 8, note: "Weitere Furchung; die Darstellung ist eine räumliche Lehrgeometrie." },
    { id: "morula", label: "Morula", expectedCells: 16, note: "Kompakter Zellverband; 16 repräsentative Kugeln, nicht die reale Zellzahl." },
    { id: "blastocyst", label: "Blastozyste", expectedCells: 24, note: "Synthetische Darstellung von Trophektoderm und innerer Zellmasse." }
  ]);
  function clone(v) { return JSON.parse(JSON.stringify(v)); }
  function finite(n) { return Number.isFinite(n); }
  function clamp(n, lo, hi) { return Math.max(lo, Math.min(hi, n)); }
  function vec(x=0, y=0, z=0) { return {x, y, z}; }
  function add(a,b) { return vec(a.x+b.x,a.y+b.y,a.z+b.z); }
  function sub(a,b) { return vec(a.x-b.x,a.y-b.y,a.z-b.z); }
  function scale(a,s) { return vec(a.x*s,a.y*s,a.z*s); }
  function length(a) { return Math.hypot(a.x,a.y,a.z); }
  function normalize(a) { const l=length(a); return l>1e-10?scale(a,1/l):vec(0,0,0); }
  function volume(r) { return (4/3)*Math.PI*r*r*r; }
  function seeded(seed) {
    let x = (Number(seed) >>> 0) || 1;
    return function () { x ^= x << 13; x ^= x >>> 17; x ^= x << 5; return (x >>> 0) / 4294967296; };
  }
  function goldenSphere(count, radius, seed=42) {
    const random = seeded(seed), points = [], golden = Math.PI * (3 - Math.sqrt(5));
    const offset = random() * Math.PI * 2;
    for (let i=0;i<count;i++) {
      const y = 1 - (2*(i+0.5))/count;
      const r = Math.sqrt(Math.max(0,1-y*y));
      const theta = golden*i + offset;
      points.push(vec(radius*r*Math.cos(theta), radius*r*Math.sin(theta), radius*y));
    }
    return points;
  }
  function rotateZ(p, angle) { const c=Math.cos(angle),s=Math.sin(angle); return vec(c*p.x-s*p.y,s*p.x+c*p.y,p.z); }
  function makeCell(id, parentIds, position, radius, lineage="uncommitted", location="unresolved") {
    return { id, kind:"blastomere", parentIds:parentIds.slice(), position:clone(position), velocity:vec(0,0,0), radius,
      lineage, location, state:"present", modelTags:["synthetic-visual-entity"] };
  }
  function getParents(previous, index) {
    if (!previous || !previous.cells.length) return [];
    const parent = previous.cells[index % previous.cells.length];
    return parent ? [parent.id] : [];
  }
  function createCells(stageId, seed=42, previous=null) {
    const baseRadius = 14, cells = [], angle = (seeded(seed)()*2-1)*Math.PI*0.2;
    let positions=[], radii=[], lineages=[], locations=[];
    if (stageId === "zygote") {
      positions=[vec(0,0,0)]; radii=[baseRadius]; lineages=["uncommitted"]; locations=["single-cell"];
    } else if (stageId === "two-cell") {
      const r=baseRadius/Math.cbrt(2);
      positions=[vec(-r,0,0),vec(r,0,0)]; radii=[r,r];
      lineages=["uncommitted","uncommitted"]; locations=["outer_candidate","outer_candidate"];
    } else if (stageId === "four-cell") {
      const r=baseRadius/Math.cbrt(4), k=r/Math.sqrt(2);
      const signs=[[1,1,1],[1,-1,-1],[-1,1,-1],[-1,-1,1]];
      positions=signs.map(s=>rotateZ(vec(s[0]*k,s[1]*k,s[2]*k),angle));
      radii=positions.map(()=>r); lineages=positions.map(()=>"uncommitted"); locations=positions.map(()=>"unresolved");
    } else if (stageId === "eight-cell") {
      const r=baseRadius/Math.cbrt(8);
      for (const x of [-1,1]) for (const y of [-1,1]) for (const z of [-1,1]) {
        positions.push(rotateZ(vec(x*r,y*r,z*r),angle)); radii.push(r);
        lineages.push("uncommitted"); locations.push("unresolved");
      }
    } else if (stageId === "morula") {
      const r=baseRadius/Math.cbrt(16);
      positions=goldenSphere(16, 15.2, seed+19).map(p=>rotateZ(p,angle));
      radii=positions.map(()=>r*0.96); lineages=positions.map(()=>"uncommitted");
      locations=positions.map(p=>length(p)>10.5?"outer_candidate":"inner_candidate");
    } else if (stageId === "blastocyst") {
      // Synthetic display fixture: 18 outer TE cells + 6 ICM cells.
      // Counts and positions are illustrative, not a measured embryo reconstruction.
      const outer=goldenSphere(18,26,seed+31).map(p=>rotateZ(p,angle));
      const outerR=4.8, innerR=4.0;
      positions=outer.concat([vec(-13,-4,-2),vec(-13,4,-2),vec(-17,0,3),vec(-9,0,4),vec(-17,-2,-5),vec(-9,3,-4)]);
      radii=positions.map((_,i)=>i<18?outerR:innerR);
      lineages=positions.map((_,i)=>i<18?"trophectoderm":(i<22?"epiblast":"primitive_endoderm"));
      locations=positions.map((_,i)=>i<18?"outer":"inner_cell_mass");
    } else throw new Error("Unknown developmental stage: "+stageId);
    for (let i=0;i<positions.length;i++) {
      const id=stageId+"-cell-"+String(i+1).padStart(2,"0");
      cells.push(makeCell(id,getParents(previous,i),positions[i],radii[i],lineages[i],locations[i]));
    }
    return cells;
  }
  function makeEvent(world, type, summary, data={}) {
    const event={eventId:world.runId+"-event-"+String(world.events.length+1).padStart(4,"0"),tick:world.tick,type,
      epistemicStatus:"MODEL",summary,data:clone(data)};
    world.events.push(event); return event;
  }
  function createWorld(options={}) {
    const seed=Number.isInteger(options.seed)?options.seed:42042;
    const stageId=STAGES.some(s=>s.id===options.stageId)?options.stageId:"four-cell";
    const world={
      schemaVersion:SCHEMA,engineVersion:VERSION,runId:"life3d-seed-"+seed+"-"+stageId,
      scenarioId:"omni-first-four-cells-teaching-scenario",title:"OMNI · The First Four Cells — 3D teaching model",
      stageId,tick:0,seed,timeConvention:"model-ticks; not embryo hours or days",speciesReference:"human-preimplantation-development",
      geometry:{coordinateSystem:"right-handed Cartesian",unit:"display-model-units",zoneRadius:46,cavity:null,zoneVisible:true,zoneHatched:false,
        note:"Display units are arbitrary. No micrometre calibration is implied."},
      parameters:{repulsion:2.4,adhesion:0.20,damping:0.84,boundaryStiffness:3.0,adhesionRange:1.6,dt:0.12,groupContext:0.65},
      cells:[],events:[],provenance:{sourceIds:["OMNI-FIRST-FOUR-CELLS","VAN-DE-VELDE-2008","TETRAHEDRAL-2014","HUMAN-CELL-ATLAS-2016","NATURE-TE-2020"],
        modelStatus:"MODEL",evidenceBoundary:"Schematic geometric teaching model; not a validated biophysical or clinical model."}
    };
    world.cells=createCells(stageId,seed,null);
    if(stageId==="blastocyst") world.geometry.cavity={center:vec(3,0,0),radius:16.5,kind:"illustrative-blastocoel"};
    makeEvent(world,"WORLD_CREATED","3D-Life-Modell initialisiert.",{stageId,seed,cellCount:world.cells.length});
    validateWorld(world); return world;
  }
  function validateWorld(world) {
    if(!world || world.schemaVersion!==SCHEMA) throw new Error("Unsupported Life3D schema.");
    if(!Array.isArray(world.cells)||!Array.isArray(world.events)) throw new Error("cells/events must be arrays.");
    const seen=new Set();
    for(const c of world.cells) {
      if(!c.id||seen.has(c.id)) throw new Error("Cell IDs must be unique."); seen.add(c.id);
      if(!c.position||!["x","y","z"].every(k=>finite(c.position[k]))) throw new Error("Cell position must be finite 3D.");
      if(!finite(c.radius)||c.radius<=0) throw new Error("Cell radius must be positive.");
      if(!Array.isArray(c.parentIds)) throw new Error("parentIds must be an array.");
      if(!["uncommitted","outer_candidate","inner_candidate","trophectoderm","epiblast","primitive_endoderm"].includes(c.lineage)) throw new Error("Unknown lineage.");
    }
    if(!finite(world.geometry.zoneRadius)||world.geometry.zoneRadius<=0) throw new Error("zoneRadius must be positive.");
    for(const k of ["repulsion","adhesion","damping","boundaryStiffness","adhesionRange","dt","groupContext"]) if(!finite(world.parameters[k])) throw new Error("Invalid parameter: "+k);
    return true;
  }
  function stageIndex(stageId) { return STAGES.findIndex(s=>s.id===stageId); }
  function setStage(input, stageId) {
    validateWorld(input); if(stageIndex(stageId)<0) throw new Error("Unknown stage.");
    const world=clone(input), oldStage=world.stageId;
    world.stageId=stageId; world.tick++; world.cells=createCells(stageId,world.seed+world.tick,input);
    world.geometry.cavity=stageId==="blastocyst"?{center:vec(3,0,0),radius:16.5,kind:"illustrative-blastocoel"}:null;
    world.runId="life3d-seed-"+world.seed+"-"+stageId+"-t"+world.tick;
    makeEvent(world,"STAGE_CHANGED","Entwicklungsansicht gewechselt.",{from:oldStage,to:stageId,cellCount:world.cells.length});
    validateWorld(world); return world;
  }
  function nextStage(input,direction=1) { const i=stageIndex(input.stageId); return setStage(input,STAGES[clamp(i+direction,0,STAGES.length-1)].id); }
  function removeCell(input,cellId) {
    validateWorld(input); const world=clone(input),index=world.cells.findIndex(c=>c.id===cellId);
    if(index<0) throw new Error("Selected cell not found.");
    const [removed]=world.cells.splice(index,1); world.tick++;
    makeEvent(world,"CELL_REMOVED","Eine Zelle wurde im Szenario entfernt (Perturbationsexperiment).",{cellId:removed.id,lineage:removed.lineage});
    validateWorld(world); return world;
  }
  function setParameter(input,key,value) {
    validateWorld(input);
    const allowed={repulsion:[0,8],adhesion:[0,2],damping:[0.5,0.99],boundaryStiffness:[0,8],adhesionRange:[0,6],dt:[0.01,0.25],groupContext:[0,1]};
    if(!allowed[key]||!finite(value)) throw new Error("Unknown or non-finite model parameter.");
    const world=clone(input); world.parameters[key]=clamp(value,allowed[key][0],allowed[key][1]); return world;
  }
  function contactGraph(world,tolerance=1.5) {
    validateWorld(world); const edges=[];
    for(let i=0;i<world.cells.length;i++) for(let j=i+1;j<world.cells.length;j++) {
      const a=world.cells[i],b=world.cells[j],d=length(sub(a.position,b.position)),gap=d-(a.radius+b.radius);
      if(gap<=tolerance) edges.push({from:a.id,to:b.id,kind:"geometric-contact",gap:Number(gap.toFixed(4))});
    }
    return edges;
  }
  function geometryMetrics(world) {
    const edges=contactGraph(world); let overlaps=0,minDistance=Infinity,outside=0,totalCellVolume=0;
    for(let i=0;i<world.cells.length;i++) {
      const c=world.cells[i]; totalCellVolume+=volume(c.radius);
      if(length(c.position)+c.radius>world.geometry.zoneRadius+1e-6) outside++;
      for(let j=i+1;j<world.cells.length;j++) {
        const d=length(sub(c.position,world.cells[j].position)); minDistance=Math.min(minDistance,d);
        if(d<c.radius+world.cells[j].radius-0.1) overlaps++;
      }
    }
    const counts={}; for(const c of world.cells) counts[c.lineage]=(counts[c.lineage]||0)+1;
    return {cellCount:world.cells.length,contactCount:edges.length,overlapPairs:overlaps,
      minCenterDistance:finite(minDistance)?Number(minDistance.toFixed(3)):null,boundaryViolations:outside,
      totalCellVolume:Number(totalCellVolume.toFixed(3)),lineageCounts:counts};
  }
  function mechanicsStep(input) {
    validateWorld(input); const world=clone(input),cells=world.cells,p=world.parameters,forces=cells.map(()=>vec(0,0,0));
    // Pairwise soft-sphere contact/adhesion. Dimensionless toy forces only.
    for(let i=0;i<cells.length;i++) for(let j=i+1;j<cells.length;j++) {
      const a=cells[i],b=cells[j],delta=sub(b.position,a.position),d=length(delta); if(d<1e-8) continue;
      const n=scale(delta,1/d),gap=d-(a.radius+b.radius); let magnitude=0;
      if(gap<0) magnitude=p.repulsion*(-gap);
      else if(gap<p.adhesionRange) magnitude=-p.adhesion*(p.adhesionRange-gap)*p.groupContext;
      const f=scale(n,magnitude); forces[i]=sub(forces[i],f); forces[j]=add(forces[j],f);
    }
    for(let i=0;i<cells.length;i++) {
      const c=cells[i],radius=length(c.position),over=radius+c.radius-world.geometry.zoneRadius;
      if(over>0&&radius>1e-8) forces[i]=sub(forces[i],scale(normalize(c.position),p.boundaryStiffness*over));
      // Radius cubed is only a relative mass proxy in this illustrative mechanics model.
      const massProxy=Math.max(0.08,Math.pow(c.radius/14,3));
      const acceleration=scale(forces[i],1/massProxy);
      c.velocity=scale(add(c.velocity,scale(acceleration,p.dt)),p.damping);
      const speed=length(c.velocity); if(speed>3.5) c.velocity=scale(c.velocity,3.5/speed);
      c.position=add(c.position,scale(c.velocity,p.dt));
      const r=length(c.position),max=world.geometry.zoneRadius-c.radius;
      if(r>max&&r>1e-8) c.position=scale(normalize(c.position),max);
    }
    world.tick++;
    makeEvent(world,"MECHANICS_STEP","Ein Schritt des dimensionslosen 3D-Packungsmodells wurde ausgeführt.",{parameters:clone(p),metrics:geometryMetrics(world),
      caveat:"Mechanik-Demonstrator, keine gemessenen Zellkräfte oder echte Embryonalmechanik."});
    validateWorld(world); return world;
  }
  function relax(input,steps=10) { let world=clone(input); const n=clamp(Math.floor(steps),1,100); for(let i=0;i<n;i++) world=mechanicsStep(world); return world; }
  function toWorldSnapshot(world) {
    validateWorld(world);
    return {schemaVersion:"matrixgame.world-snapshot/0.1",domainModel:SCHEMA,runId:world.runId,scenarioId:world.scenarioId,
      tick:world.tick,stageId:world.stageId,seed:world.seed,coordinateSystem:world.geometry.coordinateSystem,unit:world.geometry.unit,
      entities:world.cells.map(c=>({entityId:c.id,kind:c.kind,parentIds:c.parentIds.slice(),position:clone(c.position),radius:c.radius,
        lineage:c.lineage,location:c.location,state:c.state,epistemicStatus:"MODEL"})),
      relations:contactGraph(world).concat(world.cells.flatMap(c=>c.parentIds.map(parentId=>({from:parentId,to:c.id,kind:"cell-lineage"})))),
      geometry:clone(world.geometry),parameters:clone(world.parameters),metrics:geometryMetrics(world),events:clone(world.events),provenance:clone(world.provenance)};
  }
  function toInfinityCanvasSnapshot(world) {
    const snap=toWorldSnapshot(world);
    return {adapterVersion:"matrixgame.infinity-zoom-3d-adapter/0.1.0",sourceEngine:"MatrixgameLife3D/0.1.0",tick:snap.tick,seed:snap.seed,
      entities:snap.entities.map(e=>({id:e.entityId,position:{x:e.position.x,y:e.position.y,z:e.position.z},radius:e.radius,type:e.lineage,
        label:e.entityId,parentIds:e.parentIds,state:e.state,epistemicStatus:e.epistemicStatus})),
      edges:snap.relations,bounds:{radius:snap.geometry.zoneRadius},metadata:{stageId:snap.stageId,unit:snap.unit,readOnlyProjection:true}};
  }
  function exportEventsJSONL(world) {
    validateWorld(world);
    return world.events.map(e=>JSON.stringify({schemaVersion:"matrixgame.life3d.event/0.1.0",runId:world.runId,scenarioId:world.scenarioId,
      seed:world.seed,tick:e.tick,eventId:e.eventId,type:e.type,epistemicStatus:e.epistemicStatus,summary:e.summary,data:e.data})).join("\n")+(world.events.length?"\n":"");
  }
  function importWorld(raw) { const world=typeof raw==="string"?JSON.parse(raw):clone(raw); validateWorld(world); return world; }
  function lineageTree(world) { validateWorld(world); return world.cells.map(c=>({id:c.id,parents:c.parentIds.slice(),lineage:c.lineage,location:c.location})); }
  return Object.freeze({VERSION,SCHEMA,STAGES,clone,vec,add,sub,scale,length,normalize,volume,createWorld,validateWorld,setStage,nextStage,removeCell,setParameter,
    contactGraph,geometryMetrics,mechanicsStep,relax,toWorldSnapshot,toInfinityCanvasSnapshot,exportEventsJSONL,importWorld,lineageTree});
});