const fs = require('fs');
const vm = require('vm');
const path = require('path');
const htmlPath = path.join(__dirname, '..', 'matrixgame_collective_rts_lab_v0_7.html');
const html = fs.readFileSync(htmlPath, 'utf8');
const scriptMatch = html.match(/<script>([\s\S]*?)<\/script>/);
if (!scriptMatch) throw new Error('Inline game script not found in v0.7 HTML');
const source = scriptMatch[1];
function makeHarness(){
  const winHandlers = {};
  const canvasHandlers = {};
  const noop = () => {};
  const ctx2d = new Proxy({}, {get(_t,k){ if(k==='measureText') return ()=>({width:0}); if(k==='createLinearGradient'||k==='createRadialGradient') return ()=>({addColorStop:noop}); return noop; },set(){return true;}});
  class Element {
    constructor(id){this.id=id;this.style={};this.classList={toggle:noop,add:noop,remove:noop,contains:()=>false};this.dataset={};this.disabled=false;this.textContent='';this.innerHTML='';this.value='';this.onclick=null;this.width=1400;this.height=900;}
    getContext(){return ctx2d;}
    getBoundingClientRect(){return {left:0,top:0,width:1400,height:900};}
    addEventListener(type,fn){(canvasHandlers[type]??=[]).push(fn);}
    setPointerCapture(){}
    focus(){}
    closest(){return null;}
  }
  const canvas = new Element('world');
  const elements = new Map([['world',canvas]]);
  const document = {getElementById(id){if(!elements.has(id))elements.set(id,new Element(id));return elements.get(id);},querySelectorAll(){return []}};
  const window = {devicePixelRatio:1,innerWidth:1400,innerHeight:900,addEventListener(type,fn){(winHandlers[type]??=[]).push(fn);}};
  const context = {window,document,console,Math,JSON,Date,Set,Map,Array,Object,Number,String,Boolean,Infinity,NaN,requestAnimationFrame:noop,Blob:function(){},URL:{createObjectURL:()=>'',revokeObjectURL:noop}};
  vm.runInNewContext(source,context,{timeout:10000});
  const api=window.MatrixgameRTS;
  function emit(list,e){for(const fn of list||[])fn(e);}
  function pointerDown(x,y,mods={}){emit(canvasHandlers.pointerdown,{button:0,pointerId:1,clientX:x,clientY:y,shiftKey:!!mods.shiftKey,ctrlKey:!!mods.ctrlKey,metaKey:!!mods.metaKey});}
  function pointerMove(x,y){emit(canvasHandlers.pointermove,{button:0,pointerId:1,clientX:x,clientY:y});}
  function pointerUp(x,y){emit(winHandlers.pointerup,{button:0,pointerId:1,clientX:x,clientY:y});}
  function click(x,y,mods={}){pointerDown(x,y,mods);pointerUp(x,y);}
  function keyDown(key){emit(winHandlers.keydown,{key,repeat:false,target:null,preventDefault:noop});}
  function keyUp(key){emit(winHandlers.keyup,{key,target:null});}
  function rightClick(x,y){emit(canvasHandlers.contextmenu,{clientX:x,clientY:y,preventDefault:noop});}
  return {api,click,pointerDown,pointerMove,pointerUp,keyDown,keyUp,rightClick};
}
function assert(name,cond,extra={}){return {name,passed:!!cond,...extra};}
const h=makeHarness();
const results=[];
let s=h.api.getSnapshot();
const guard=s.units.find(u=>u.faction==='blue'&&u.role==='Guard');
const hq=s.buildings.find(b=>b.faction==='blue'&&b.kind==='HQ');
const enemyGuard=s.units.find(u=>u.faction==='red'&&u.role==='Guard');
// 1. Select guard and ensure pilot link.
h.click(guard.x,guard.y);s=h.api.getSnapshot();
results.push(assert('friendly_guard_click_selects_and_sets_pilot',s.controller.unitId===guard.id&&s.selection.unitIds.includes(guard.id),{controller:s.controller,selection:s.selection}));
// 2. Fire at an enemy and keep selection.
let shots0=s.manualCombat.shotsFired;
h.pointerDown(enemyGuard.x,enemyGuard.y);h.api.advanceTicks(26);h.pointerUp(enemyGuard.x,enemyGuard.y);s=h.api.getSnapshot();
results.push(assert('enemy_click_hold_fire_does_not_change_selection',s.controller.unitId===guard.id&&s.selection.unitIds.length===1&&s.selection.unitIds[0]===guard.id&&s.manualCombat.shotsFired>shots0,{controller:s.controller,selection:s.selection,shots:s.manualCombat.shotsFired}));
// 2b. Pointer-up over a friendly unit must not select it when the press began on an enemy.
h.pointerDown(enemyGuard.x,enemyGuard.y);h.pointerUp(guard.x,guard.y);s=h.api.getSnapshot();
results.push(assert('release_over_friendly_does_not_retarget_selection',s.controller.unitId===guard.id&&s.selection.unitIds.length===1&&s.selection.unitIds[0]===guard.id,{controller:s.controller,selection:s.selection}));
// 3. Ordinary left-drag from open ground while piloting is aim/fire, never marquee selection.
shots0=s.manualCombat.shotsFired;
h.pointerDown(430,190);h.pointerMove(650,270);h.api.advanceTicks(18);h.pointerUp(650,270);s=h.api.getSnapshot();
results.push(assert('pilot_aim_drag_never_starts_marquee_or_deselects',s.controller.unitId===guard.id&&s.selection.unitIds.length===1&&s.selection.unitIds[0]===guard.id&&s.manualCombat.shotsFired>shots0,{controller:s.controller,selection:s.selection,shots:s.manualCombat.shotsFired}));
// 4. HQ remains selectable while a combat pilot is active.
h.click(hq.x,hq.y);s=h.api.getSnapshot();
results.push(assert('own_hq_selectable_with_active_pilot',s.controller.unitId===null&&s.selection.unitIds.length===1&&s.selection.unitIds[0]===hq.id,{controller:s.controller,selection:s.selection}));
// 5. Clicking the own Guard again restores direct control.
h.click(guard.x,guard.y);s=h.api.getSnapshot();
results.push(assert('friendly_guard_reselects_after_hq',s.controller.unitId===guard.id&&s.selection.unitIds[0]===guard.id,{controller:s.controller,selection:s.selection}));
// 6. Direct WASD takeover cancels stale move intent.
h.rightClick(900,410);h.api.advanceTicks(12);s=h.api.getSnapshot();
let before=s.units.find(u=>u.id===guard.id);
h.keyDown('w');h.api.advanceTicks(30);h.keyUp('w');s=h.api.getSnapshot();
let afterMove=s.units.find(u=>u.id===guard.id);
h.api.advanceTicks(75);s=h.api.getSnapshot();
let afterDamping=s.units.find(u=>u.id===guard.id);
results.push(assert('manual_wasd_cancels_stale_ai_move_and_keeps_control',afterMove.manualOverrideActive&&afterDamping.manualOverrideActive&&afterDamping.order==='idle'&&afterDamping.moveTarget===null&&afterDamping.y<=afterMove.y+1,{before,afterMove,afterDamping}));
// 7. A new right-click command explicitly releases the manual lock.
h.rightClick(700,700);s=h.api.getSnapshot();
let ordered=s.units.find(u=>u.id===guard.id);
results.push(assert('new_rts_order_releases_manual_lock',!ordered.manualOverrideActive&&ordered.order==='move'&&ordered.moveTarget!=null,{unit:ordered}));
// 7b. Space triggers the melee action while the pilot remains selected.
const swings0=s.manualCombat.swordSwings;h.keyDown(' ');h.api.advanceTicks(2);h.keyUp(' ');s=h.api.getSnapshot();
results.push(assert('space_triggers_sword_without_deselecting_pilot',s.manualCombat.swordSwings>swings0&&s.controller.unitId===guard.id&&s.selection.unitIds[0]===guard.id,{manualCombat:s.manualCombat,controller:s.controller}));
// 7c. Right-click on an enemy building is an attack-building order.
const barracks=s.buildings.find(b=>b.faction==='red'&&b.kind==='Barracks');h.rightClick(barracks.x,barracks.y);s=h.api.getSnapshot();
const buildingOrder=s.units.find(u=>u.id===guard.id);
results.push(assert('right_click_enemy_building_sets_attack_building_order',buildingOrder.order==='attackBuilding'&&buildingOrder.targetBuildingId===barracks.id,{unit:buildingOrder,targetBuildingId:barracks.id}));
// 8. Escape explicitly clears selection and the pilot.
h.keyDown('Escape');s=h.api.getSnapshot();
results.push(assert('escape_clears_selection_and_pilot',s.selection.count===0&&s.controller.unitId===null,{selection:s.selection,controller:s.controller}));
// 9. Normal RTS marquee still selects a group when no active combat pilot exists.
const collectors=s.units.filter(u=>u.faction==='blue'&&u.role==='Collector');
const ownUnits=s.units.filter(u=>u.faction==='blue');const minX=Math.min(...ownUnits.map(u=>u.x))-8,maxX=Math.max(...ownUnits.map(u=>u.x))+8,minY=Math.min(...ownUnits.map(u=>u.y))-8,maxY=Math.max(...ownUnits.map(u=>u.y))+8;h.pointerDown(minX,minY);h.pointerMove(maxX,maxY);h.pointerUp(maxX,maxY);s=h.api.getSnapshot();
results.push(assert('normal_rts_marquee_selects_multiple_units',s.selection.count>=2,{selection:s.selection}));
// 10. Ctrl-marquee remains available while a combat pilot is selected.
const guardNow=s.units.find(u=>u.faction==='blue'&&u.role==='Guard');h.click(guardNow.x,guardNow.y);
h.pointerDown(120,450,{shiftKey:true});h.pointerMove(350,555);h.pointerUp(350,555);s=h.api.getSnapshot();
results.push(assert('modified_marquee_works_while_pilot_active',s.selection.count>=2&&s.selection.unitIds.includes(guardNow.id),{selection:s.selection,controller:s.controller}));
// 11. Double-click selects all friendly units of same role (collectors).
h.keyDown('Escape');
const c=s.units.find(u=>u.faction==='blue'&&u.role==='Collector');h.click(c.x,c.y);h.click(c.x,c.y);s=h.api.getSnapshot();
const selectedRoles=s.units.filter(u=>s.selection.unitIds.includes(u.id)).map(u=>u.role);
results.push(assert('double_click_selects_all_friendly_units_of_type',s.selection.count===collectors.length&&selectedRoles.every(r=>r==='Collector'),{selection:s.selection,selectedRoles,expected:collectors.length}));
// 12. Enemy cannot become the selection even with no pilot selected.
h.keyDown('Escape');h.click(enemyGuard.x,enemyGuard.y);s=h.api.getSnapshot();
results.push(assert('enemy_never_becomes_selected',s.selection.count===0&&s.controller.unitId===null,{selection:s.selection,controller:s.controller}));
// 13. Syntax and API version.
results.push(assert('version_and_snapshot_coherent',h.api.version==='0.7.0'&&h.api.getSnapshot().version==='0.7.0',{apiVersion:h.api.version,snapshotVersion:h.api.getSnapshot().version}));
const report={checks:results.length,passed:results.filter(x=>x.passed).length,failed:results.filter(x=>!x.passed).length,allPassed:results.every(x=>x.passed),results};
console.log(JSON.stringify(report,null,2));
if(!report.allPassed)process.exit(1);
