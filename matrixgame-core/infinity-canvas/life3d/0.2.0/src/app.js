if(b&&d){b.style.display='block';d.textContent=(e.message||'Unbekannter JS-Fehler')+' · '+(e.filename||'')+':'+(e.lineno||'');}});
(() => {
  'use strict';
  const M=window.MatrixgameLife3D, P=window.MatrixgameInfinityZoom3D, F=window.MatrixgameLifeFlow;
  if(!M||!P||!F) throw new Error('Engine oder Infinity-Zoom-Adapter fehlt.');
  const $=id=>document.getElementById(id);
  const canvas=$('scene'),ctx=canvas.getContext('2d');
  let mode='embryo', embryo=M.createWorld({seed:42042,stageId:'four-cell'}), flow=F.create(42042);
  let camera=P.camera(), selectedId=embryo.cells[0]?.id||null, selectedGroupId='gut';
  let view={width:800,height:600,dpr:1},drag=null,last=null,dragStart=null,playTimer=null;
  const stageNames={zygote:'Zygote', 'two-cell':'2 Zellen','four-cell':'4 Zellen · Tetraeder','eight-cell':'8 Zellen',morula:'Morula',blastocyst:'Blastozyste'};
  const stageIds=M.STAGES.map(s=>s.id);
  const colors={uncommitted:'#60d7ff',outer_candidate:'#4ee0b6',inner_candidate:'#ffcf73',trophectoderm:'#00dc8b',epiblast:'#e9a35a',primitive_endoderm:'#c39aff'};
  let xpToastShown=false;
  function download(name,text,type='application/json'){
    const blob=new Blob([text],{type}),url=URL.createObjectURL(blob),a=document.createElement('a');a.href=url;a.download=name;a.click();setTimeout(()=>URL.revokeObjectURL(url),1200);
  }
  function stageButtons(){
    $('stages').innerHTML='';
    M.STAGES.forEach(s=>{const b=document.createElement('button');b.className='stage-btn'+(embryo.stageId===s.id?' active':'');b.innerHTML=`<b>${s.label}</b><span>${s.expectedCells} Modellobjekte</span>`;b.onclick=()=>{stopPlay();embryo=M.setStage(embryo,s.id);selectedId=embryo.cells[0]?.id||null;camera=P.fit(camera,'embryo');render();};$('stages').appendChild(b);});
  }
  function groupButtons(){
    $('groups').innerHTML='';
    flow.groups.forEach(g=>{const b=document.createElement('button');b.className='group-btn'+(selectedGroupId===g.id?' active':'');b.innerHTML=`<span class="swatch" style="background:${g.color}"></span><span><b>${g.short}</b><small>${g.rateLabel}</small></span>`;b.onclick=()=>focusGroup(g.id);$('groups').appendChild(b);});
  }
  function focusGroup(id){
    selectedGroupId=id;const g=flow.groups.find(x=>x.id===id);if(!g)return;
    camera={...camera,target:{...g.center},zoomPower:Math.max(camera.zoomPower,1.3)};groupButtons();render();
  }
  function activeEmbryoCell(){return embryo.cells.find(c=>c.id===selectedId)||null;}
  function activeFlowGroup(){return flow.groups.find(g=>g.id===selectedGroupId)||flow.groups[0];}
  function canvasResize(){const r=canvas.getBoundingClientRect(),dpr=Math.max(1,Math.min(2,window.devicePixelRatio||1));view={width:Math.max(1,r.width),height:Math.max(1,r.height),dpr};canvas.width=Math.floor(view.width*dpr);canvas.height=Math.floor(view.height*dpr);ctx.setTransform(dpr,0,0,dpr,0,0);draw();}
  function project(p,r=0){return P.project(p,camera,view,r);}
  function background(){
    const g=ctx.createRadialGradient(view.width*.52,view.height*.43,20,view.width*.52,view.height*.5,Math.max(view.width,view.height));g.addColorStop(0,'#102b21');g.addColorStop(1,'#04100c');ctx.fillStyle=g;ctx.fillRect(0,0,view.width,view.height);
  }
  function drawGrid(){
    ctx.save();ctx.strokeStyle='rgba(87,180,139,.10)';ctx.lineWidth=1;
    for(let i=-100;i<=100;i+=10){ctx.beginPath();let a=project({x:i,y:-45,z:-90}),b=project({x:i,y:-45,z:90});ctx.moveTo(a.x,a.y);ctx.lineTo(b.x,b.y);a=project({x:-90,y:-45,z:i});b=project({x:90,y:-45,z:i});ctx.moveTo(a.x,a.y);ctx.lineTo(b.x,b.y);ctx.stroke();}ctx.restore();
  }
  function drawSphereWire(radius,color,alpha=.3){
    ctx.save();ctx.strokeStyle=color;ctx.globalAlpha=alpha;ctx.lineWidth=1;ctx.setLineDash([5,6]);
    for(let axis=0;axis<3;axis++){ctx.beginPath();for(let i=0;i<=100;i++){const a=i/100*Math.PI*2;let p;if(axis===0)p={x:0,y:radius*Math.cos(a),z:radius*Math.sin(a)};else if(axis===1)p={x:radius*Math.cos(a),y:0,z:radius*Math.sin(a)};else p={x:radius*Math.cos(a),y:radius*Math.sin(a),z:0};const q=project(p);if(i===0)ctx.moveTo(q.x,q.y);else ctx.lineTo(q.x,q.y);}ctx.stroke();}ctx.restore();
  }
  function drawCells(){
    const arr=embryo.cells.map(c=>({cell:c,p:project(c.position,c.radius)})).sort((a,b)=>a.p.depth-b.p.depth);
    for(const item of arr){const c=item.cell,p=item.p,r=Math.max(2,Math.abs(p.radius));ctx.save();
      const g=ctx.createRadialGradient(p.x-r*.34,p.y-r*.4,Math.max(1,r*.05),p.x,p.y,r);const color=colors[c.lineage]||colors.uncommitted;g.addColorStop(0,'#f3fff9');g.addColorStop(.18,color);g.addColorStop(1,'#063b2a');ctx.fillStyle=g;ctx.strokeStyle='rgba(215,255,236,.65)';ctx.lineWidth=1;ctx.beginPath();ctx.arc(p.x,p.y,r,0,Math.PI*2);ctx.fill();ctx.stroke();
      if(c.id===selectedId){ctx.strokeStyle='#fff4a8';ctx.lineWidth=2.5;ctx.beginPath();ctx.arc(p.x,p.y,r+4,0,Math.PI*2);ctx.stroke();}
      if(camera.zoomPower<5&&r>8){ctx.fillStyle='#06150f';ctx.font='10px system-ui';ctx.textAlign='center';ctx.fillText(c.id.split('-').slice(-1)[0],p.x,p.y+3);}ctx.restore();
    }
  }
  function flowPoints(){
    const pts=[];
    for(const g of flow.groups){
      const n=g.cells.length, golden=Math.PI*(3-Math.sqrt(5));
      for(let i=0;i<n;i++){
        const y=1-2*(i+.5)/n,r=Math.sqrt(Math.max(0,1-y*y)),a=golden*i;
        const pos={x:g.center.x+Math.cos(a)*r*7.2,y:g.center.y+y*7.2,z:g.center.z+Math.sin(a)*r*7.2};
        pts.push({id:g.cells[i].id,group:g,cell:g.cells[i],position:pos,radius:3.3});
      }
    }
    return pts;
  }
  function drawFlow(){
    drawGrid();drawSphereWire(125,'#62cfa3',.20);
    const points=flowPoints(),byGroup=new Map();
    for(const p of points){if(!byGroup.has(p.group.id))byGroup.set(p.group.id,[]);byGroup.get(p.group.id).push(p);}
    for(const g of flow.groups){
      const center=project(g.center,7),r=Math.max(8,project({x:g.center.x+13,y:g.center.y,z:g.center.z},7).x-center.x);
      ctx.save();ctx.strokeStyle=g.color;ctx.globalAlpha=.35;ctx.lineWidth=1.1;ctx.setLineDash([3,5]);ctx.beginPath();ctx.arc(center.x,center.y,Math.abs(r),0,Math.PI*2);ctx.stroke();ctx.restore();
    }
    for(const item of points){const p=project(item.position,item.radius),r=Math.max(2.5,Math.abs(p.radius));ctx.save();ctx.globalAlpha=.94;ctx.fillStyle=item.group.color;ctx.shadowColor=item.group.color;ctx.shadowBlur=6;ctx.beginPath();ctx.arc(p.x,p.y,r,0,Math.PI*2);ctx.fill();ctx.shadowBlur=0;
      if(item.cell.id===selectedId){ctx.strokeStyle='#fff5b2';ctx.lineWidth=2.3;ctx.beginPath();ctx.arc(p.x,p.y,r+4,0,Math.PI*2);ctx.stroke();}ctx.restore();
    }
    for(const g of flow.groups){const p=project(g.center,8);ctx.save();ctx.font='12px system-ui';ctx.textAlign='center';ctx.fillStyle='#e7fff3';ctx.shadowColor='#04100c';ctx.shadowBlur=5;ctx.fillText(g.short,p.x,p.y-15);ctx.font='10px system-ui';ctx.fillStyle=g.color;ctx.fillText(g.rateLabel,p.x,p.y+2);ctx.restore();}
    if(points.length===0)return;
  }
  function drawMacroLOD(){
    const cx=view.width/2,cy=view.height/2;ctx.save();
    const levels=[['ORGANISM',0],['ORGANE',1],['ZELLPOPULATION',2],['KOMPONENTEN',3]];
    for(let i=0;i<4;i++){const r=75+i*52;ctx.strokeStyle=['#7fffc1','#69d9c5','#70bbef','#d0b1ff'][i];ctx.globalAlpha=.58-i*.09;ctx.lineWidth=1.5;ctx.setLineDash(i%2?[3,5]:[]);ctx.beginPath();ctx.arc(cx,cy,r,0,Math.PI*2);ctx.stroke();ctx.setLineDash([]);ctx.fillStyle='#dfffee';ctx.font='11px system-ui';ctx.textAlign='center';ctx.fillText(levels[i][0],cx,cy-r+17);}
    ctx.globalAlpha=1;ctx.fillStyle='#00dc8b';ctx.beginPath();ctx.arc(cx,cy,12,0,Math.PI*2);ctx.fill();ctx.fillStyle='#effff7';ctx.font='bold 14px system-ui';ctx.fillText(mode==='flow'?'MENSCHLICHER KÖRPER':'ENTWICKLUNG',cx,cy+164);
    ctx.fillStyle='#a7caba';ctx.font='12px system-ui';ctx.fillText('Makro-LOD · Maßstab wechselt, Zoom läuft weiter',cx,cy+187);ctx.restore();
  }
  function drawMicroLOD(){
    const cx=view.width/2,cy=view.height/2;ctx.save();
    const circles=[['ZELLKONTEXT',150,'#6fe2b4'],['MEMBRAN / MATRIX',112,'#83c8ff'],['PROTEIN-KOMPONENTEN',74,'#c5a5ff'],['DNA / KOHLENSTOFF-MARKE',35,'#ffc76e']];
    circles.forEach(([label,r,col],i)=>{ctx.strokeStyle=col;ctx.globalAlpha=.75-i*.1;ctx.lineWidth=2;ctx.beginPath();ctx.arc(cx,cy,r,0,Math.PI*2);ctx.stroke();ctx.fillStyle=col;ctx.font='11px system-ui';ctx.textAlign='center';ctx.fillText(label,cx,cy-r+17);});
    ctx.globalAlpha=1;ctx.fillStyle='#effff7';ctx.font='bold 13px system-ui';ctx.fillText('MIKRO-LOD · SCHEMATISCH',cx,cy+181);ctx.fillStyle='#a7caba';ctx.font='11px system-ui';ctx.fillText('Keine molekulare Messskala / keine Atomauflösung',cx,cy+201);ctx.restore();
  }
  function draw(){
    if(!canvas.width)return;ctx.clearRect(0,0,view.width,view.height);background();
    const lod=P.lodLevel(camera.zoomPower);
    if(lod==='macro')drawMacroLOD();else if(lod==='micro')drawMicroLOD();else if(mode==='embryo'){drawGrid();drawSphereWire(embryo.geometry.zoneRadius,'#62cfa3',.40);drawSphereWire(embryo.geometry.zoneRadius*.67,'#3f9979',.14);drawCells();}else drawFlow();
    const depth=P.formatDepth(camera.zoomPower);
    $('cameraInfo').textContent=`Log-Zoom: ${depth} · LOD: ${lod.toUpperCase()} · Pan-Feinheit: ${P.worldUnitsPerPixel(camera).toExponential(2)} WU/px`;
    $('zoomDepth').textContent=`2^${camera.zoomPower.toFixed(2)}`;
  }
  function updateInspector(){
    if(mode==='embryo'){
      const c=activeEmbryoCell(),m=M.geometryMetrics(embryo);$('objectCount').textContent=m.cellCount;$('replacementCount').textContent=m.contactCount;$('elapsed').textContent=embryo.tick;$('objectLabel').textContent='Zellen';$('flowMetricLabel').textContent='Kontakte';
      $('inspector').textContent=c?`ID: ${c.id}\nEltern: ${c.parentIds.join(', ')||'—'}\nPosition: (${c.position.x.toFixed(2)}, ${c.position.y.toFixed(2)}, ${c.position.z.toFixed(2)})\nRadius: ${c.radius.toFixed(2)} Modell-Einheiten\nLineage: ${c.lineage}\nEpistemik: MODEL`:'Keine Zelle ausgewählt.';
      $('canvasTitle').textContent=stageNames[embryo.stageId];
      $('groupDetail').textContent='Die Embryo-Ansicht bleibt eine idealisierte Geometrie-Demonstration. Wechsle zu „Körperfluss“, um die unterschiedlichen Erneuerungszeiten zu simulieren.';
      $('eventLog').textContent=embryo.events.slice(-7).reverse().map(e=>`T${e.tick} · ${e.type}\n${e.summary}`).join('\n\n');
      $('timeLabel').textContent=`Modell-Tick ${embryo.tick}`;$('questStatus').textContent='Quest: Geometrie-Stadien erkunden';
    }else{
      const m=F.metrics(flow),g=activeFlowGroup();$('objectCount').textContent=m.representedObjects;$('replacementCount').textContent=m.replacements;$('elapsed').textContent=`${m.elapsedYears.toFixed(2)} J`;$('objectLabel').textContent='Objekte';$('flowMetricLabel').textContent='Ersetzungen';
      $('inspector').textContent=g?`${g.name}\nTyp: ${g.kind==='cell'?'Zellpopulation':'Zellbestandteil'}\nPopulation: ${g.cells.length} repräsentative Objekte\nErneuerung: ${g.rateLabel}\nMittleres Objektalter: ${F.metrics(flow).groups.find(x=>x.id===g.id).meanAgeDays} Tage\nStatus: ${g.status}\n\n${g.note}`:'Wähle eine Zellgruppe.';
      $('groupDetail').textContent=flow.groups.map(x=>`${x.short}: ${x.rateLabel}`).join('  ·  ');
      $('eventLog').textContent=flow.events.slice(-8).reverse().map(e=>`T${e.tick} · Tag ${e.day.toFixed(1)} · ${e.type}\n${e.summary}`).join('\n\n');
      $('timeLabel').textContent=`Tag ${m.elapsedDays.toFixed(0)} · Jahr ${m.elapsedYears.toFixed(2)} · Tick ${m.tick}`;
      $('questStatus').textContent=flow.elapsedDays>=F.DAYS_PER_YEAR?'✓ Quest erfüllt: 1 Simulationsjahr · +100 XP':'Quest: Simuliere ein Jahr und beobachte den unterschiedlichen Austausch.';
      $('xp').textContent=`${m.xp} XP`;
    }
  }
  function render(){updateInspector();draw();}
  function switchMode(next){stopPlay();mode=next;selectedId=null;
    $('embryoControls').hidden=mode!=='embryo';$('flowControls').hidden=mode!=='flow';$('embryoTab').classList.toggle('active',mode==='embryo');$('flowTab').classList.toggle('active',mode==='flow');
    $('canvasTitle').textContent=mode==='embryo'?stageNames[embryo.stageId]:'Körperfluss · Zellpopulationen und persistente Komponenten';
    camera=P.fit(camera,mode);if(mode==='flow'){selectedGroupId='gut';groupButtons();}stageButtons();render();
  }
  function stopPlay(){if(playTimer){clearInterval(playTimer);playTimer=null;}$('play').textContent='▶ Start';$('play').classList.remove('active');}
  function stepTime(days){flow=F.step(flow,days);if(flow.questCompleted&&!xpToastShown){xpToastShown=true;$('toast').textContent='Quest abgeschlossen · +100 XP';$('toast').classList.add('show');setTimeout(()=>$('toast').classList.remove('show'),2600);}render();}
  function startPlay(){if(playTimer){stopPlay();return;}if(mode!=='flow')switchMode('flow');$('play').textContent='Ⅱ Pause';$('play').classList.add('active');playTimer=setInterval(()=>{const speed=Number($('speed').value)||1,days=Number($('stepSize').value)||1;for(let i=0;i<speed;i++)stepTime(days);},550);}
  function canvasPoint(e){const r=canvas.getBoundingClientRect();return {x:e.clientX-r.left,y:e.clientY-r.top};}
  canvas.addEventListener('pointerdown',e=>{canvas.setPointerCapture(e.pointerId);last=canvasPoint(e);dragStart={...last};drag={pan:e.button===2||e.button===1||e.shiftKey};});
  canvas.addEventListener('pointermove',e=>{if(!drag||!last)return;const p=canvasPoint(e),dx=p.x-last.x,dy=p.y-last.y;camera=drag.pan?P.pan(camera,dx,dy):P.orbit(camera,dx,dy);last=p;draw();});
  canvas.addEventListener('pointerup',e=>{if(drag&&dragStart){const end=canvasPoint(e),moved=Math.hypot(end.x-dragStart.x,end.y-dragStart.y);if(moved<5&&!drag.pan&&P.lodLevel(camera.zoomPower)==='world'){
      if(mode==='embryo'){const items=embryo.cells.map(c=>({id:c.id,position:c.position,radius:c.radius})),hit=P.pick(items,end,camera,view);if(hit)selectedId=hit.id;}
      else{const hit=P.pick(flowPoints(),end,camera,view);if(hit){selectedId=hit.id;selectedGroupId=hit.group.id;groupButtons();}}
      render();}}drag=null;last=null;dragStart=null;});
  canvas.addEventListener('contextmenu',e=>e.preventDefault());
  canvas.addEventListener('wheel',e=>{e.preventDefault();camera=P.zoomAt(camera,e.deltaY,canvasPoint(e),view);draw();},{passive:false});
  $('embryoTab').onclick=()=>switchMode('embryo');$('flowTab').onclick=()=>switchMode('flow');
  $('prev').onclick=()=>{stopPlay();embryo=M.nextStage(embryo,-1);selectedId=embryo.cells[0]?.id||null;stageButtons();render();};
  $('next').onclick=()=>{stopPlay();embryo=M.nextStage(embryo,1);selectedId=embryo.cells[0]?.id||null;stageButtons();render();};
  $('fit').onclick=()=>{camera=P.fit(camera,mode);draw();};
  $('zoomIn').onclick=()=>{camera=P.zoomBy(camera,.5);draw();};$('zoomOut').onclick=()=>{camera=P.zoomBy(camera,-.5);draw();};
  $('panLeft').onclick=()=>{camera=P.panByWorld(camera,-P.worldUnitsPerPixel(camera)*50,0);draw();};$('panRight').onclick=()=>{camera=P.panByWorld(camera,P.worldUnitsPerPixel(camera)*50,0);draw();};$('panUp').onclick=()=>{camera=P.panByWorld(camera,0,P.worldUnitsPerPixel(camera)*50);draw();};$('panDown').onclick=()=>{camera=P.panByWorld(camera,0,-P.worldUnitsPerPixel(camera)*50);draw();};
  $('stepEmbryo').onclick=()=>{embryo=M.mechanicsStep(embryo);render();};$('stepFlow').onclick=()=>stepTime(Number($('stepSize').value));
  $('stepDay').onclick=()=>stepTime(1);$('stepWeek').onclick=()=>stepTime(7);$('stepMonth').onclick=()=>stepTime(30);$('stepYear').onclick=()=>stepTime(F.DAYS_PER_YEAR);
  $('play').onclick=startPlay;$('resetFlow').onclick=()=>{stopPlay();flow=F.create(flow.seed);selectedGroupId='gut';xpToastShown=false;groupButtons();render();};
  $('relax').onclick=()=>{embryo=M.relax(embryo,12);render();};$('removeCell').onclick=()=>{const c=activeEmbryoCell();if(!c)return;embryo=M.removeCell(embryo,c.id);selectedId=embryo.cells[0]?.id||null;render();};$('resetEmbryo').onclick=()=>{embryo=M.createWorld({seed:embryo.seed,stageId:embryo.stageId});selectedId=embryo.cells[0]?.id||null;render();};
  $('export').onclick=()=>download('matrixgame-life-flow-world-v0.2.0.json',JSON.stringify({schemaVersion:'matrixgame.life-flow-and-life3d/0.2.0',mode,embryo,flow,camera},null,2));
  $('exportEvents').onclick=()=>download('matrixgame-life-flow-events-v0.2.0.jsonl',F.exportJSONL(flow),'application/x-ndjson');
  $('buildHandoff').onclick=()=>{$('handoff').value=`MATRIXGAME LIFE FLOW / INFINITY ZOOM HANDOFF · v0.2.0\n\nMode: ${mode}\nFlow tick: ${flow.tick}\nElapsed days: ${flow.elapsedDays.toFixed(2)}\nGroups: ${flow.groups.length}\nXP: ${flow.xp}\nCamera zoomPower: ${camera.zoomPower}\nLOD: ${P.lodLevel(camera.zoomPower)}\n\nCore: logarithmic zoomPower without a min/max stop; pan step is inverse to zoom depth.\nCore loop: Observation → decide → Action → Resource update → Feedback → learn.\nModel boundary: representative synthetic objects only; not a medical model.\nHippocampal neurogenesis: OPEN / debated; excluded from baseline.\nMyelin component turnover: qualitative, no invented numeric rate.\n\nExport events as JSONL for reproducible inspection.`;};
  $('speak').onclick=()=>{if(!('speechSynthesis'in window))return;const text=mode==='flow'?`Körperfluss. ${flow.groups.map(g=>g.name+': '+g.rateLabel).join('. ')}. Simulationszeit ${flow.elapsedDays.toFixed(0)} Tage.`:`Embryonalentwicklung. ${stageNames[embryo.stageId]}.` ;speechSynthesis.cancel();const u=new SpeechSynthesisUtterance(text);u.lang='de-DE';u.rate=.95;speechSynthesis.speak(u);};$('stopSpeak').onclick=()=>{if('speechSynthesis'in window)speechSynthesis.cancel();};
  window.addEventListener('keydown',e=>{if(['ArrowLeft','ArrowRight','ArrowUp','ArrowDown'].includes(e.key)&&!['INPUT','SELECT','TEXTAREA'].includes(document.activeElement.tagName)){const d=P.worldUnitsPerPixel(camera)*48;const v={ArrowLeft:[-d,0],ArrowRight:[d,0],ArrowUp:[0,d],ArrowDown:[0,-d]}[e.key];camera=P.panByWorld(camera,v[0],v[1]);draw();e.preventDefault();}});
  window.addEventListener('resize',canvasResize);
  ['repulsion','adhesion','damping'].forEach(id=>$(id).addEventListener('input',e=>{embryo=M.setParameter(embryo,id,Number(e.target.value));$(id+'Val').textContent=Number(e.target.value).toFixed(2);render();}));
  groupButtons();stageButtons();render();canvasResize();
  window.MatrixgameLifeFlowApp={getState:()=>({mode,embryo,flow,camera}),stepTime,stopPlay,switchMode};
})();