const fs = require('node:fs');
const vm = require('node:vm');
const path = require('node:path');
const htmlPath = path.join(__dirname, '..', 'matrixgame_collective_rts_lab_v0_8.html');
const html = fs.readFileSync(htmlPath, 'utf8');
const match = html.match(/<script>([\s\S]*?)<\/script>/);
if (!match) throw new Error('Inline game script missing');
const source = match[1];
const noop = () => {};
function makeHarness() {
  const win = {}, canvasEvents = {};
  const ctx = new Proxy({}, {get(_t,k){if(k==='measureText')return()=>({width:0});if(k==='createLinearGradient'||k==='createRadialGradient')return()=>({addColorStop:noop});return noop;},set(){return true;}});
  class El {
    constructor(id){this.id=id;this.style={};this.classList={toggle:noop,add:noop,remove:noop,contains:()=>false};this.dataset={};this.disabled=false;this.textContent='';this.innerHTML='';this.value='';this.onclick=null;this.width=1400;this.height=900;}
    getContext(){return ctx;} getBoundingClientRect(){return{left:0,top:0,width:1400,height:900};}
    addEventListener(t,f){(canvasEvents[t]??=[]).push(f);} setPointerCapture(){} focus(){} closest(){return null;}
  }
  const canvas=new El('world'), els=new Map([['world',canvas]]);
  const document={getElementById(id){if(!els.has(id))els.set(id,new El(id));return els.get(id);},querySelectorAll(){return[];}};
  const window={devicePixelRatio:1,innerWidth:1400,innerHeight:900,addEventListener(t,f){(win[t]??=[]).push(f);}};
  vm.runInNewContext(source,{window,document,console,Math,JSON,Date,Set,Map,Array,Object,Number,String,Boolean,Infinity,NaN,requestAnimationFrame:noop,Blob:function(){},URL:{createObjectURL:()=>'',revokeObjectURL:noop}},{timeout:10000});
  const api=window.MatrixgameRTS;
  const emit=(list,e)=>(list||[]).forEach(f=>f(e));
  const down=(x,y,m={})=>emit(canvasEvents.pointerdown,{button:0,pointerId:1,clientX:x,clientY:y,shiftKey:!!m.shiftKey,ctrlKey:!!m.ctrlKey,metaKey:!!m.metaKey});
  const move=(x,y)=>emit(canvasEvents.pointermove,{button:0,pointerId:1,clientX:x,clientY:y});
  const up=(x,y)=>emit(win.pointerup,{button:0,pointerId:1,clientX:x,clientY:y});
  const click=(x,y,m={})=>{down(x,y,m);up(x,y);};
  const keyDown=key=>emit(win.keydown,{key,repeat:false,target:null,preventDefault:noop});
  const keyUp=key=>emit(win.keyup,{key,target:null});
  const right=(x,y)=>emit(canvasEvents.contextmenu,{clientX:x,clientY:y,preventDefault:noop});
  return{api,click,down,move,up,keyDown,keyUp,right};
}
const checks=[];
function ok(name,condition,detail={}){checks.push({name,passed:!!condition,...detail});}
const h=makeHarness(); let s=h.api.getSnapshot();
const blue=s.units.filter(u=>u.faction==='blue');
const guard=blue.find(u=>u.role==='Guard'), ranger=blue.find(u=>u.role==='Ranger'), builder=blue.find(u=>u.role==='Builder');
const enemyGuard=s.units.find(u=>u.faction==='red'&&u.role==='Guard');
const barracks=s.buildings.find(b=>b.faction==='red'&&b.kind==='Barracks');

h.api.selectUnit(guard.id);s=h.api.getSnapshot();
ok('single_guard_selects_as_pilot',s.controller.unitId===guard.id&&s.selection.unitIds.includes(guard.id));
let shots=s.manualCombat.shotsFired;
h.down(enemyGuard.x,enemyGuard.y);h.api.advanceTicks(22);h.up(builder.x,builder.y);s=h.api.getSnapshot();
ok('enemy_aim_release_over_friendly_keeps_pilot',s.controller.unitId===guard.id&&s.selection.count===1&&s.selection.unitIds[0]===guard.id&&s.manualCombat.shotsFired>shots);
h.api.selectUnits([guard.id,ranger.id]);s=h.api.getSnapshot();
ok('select_units_api_selects_combat_group',s.selection.count===2&&s.manualCombat.selectedCombatUnitIds.length===2&&s.controller.unitId===guard.id);
h.api.advanceTicks(35);shots=h.api.getSnapshot().manualCombat.shotsFired;h.click(900,450);s=h.api.getSnapshot();
ok('single_click_fires_coordinated_group_volley',s.manualCombat.shotsFired-shots===2,{shotsAdded:s.manualCombat.shotsFired-shots});
shots=s.manualCombat.shotsFired;h.down(900,450);h.api.advanceTicks(24);h.up(900,450);s=h.api.getSnapshot();
ok('hold_mouse_repeats_group_fire_on_individual_cooldowns',s.manualCombat.shotsFired-shots>=2,{shotsAdded:s.manualCombat.shotsFired-shots});
h.api.selectUnits([guard.id,ranger.id]);s=h.api.getSnapshot();
const before=new Map(s.units.filter(u=>[guard.id,ranger.id].includes(u.id)).map(u=>[u.id,u]));
h.keyDown('w');h.api.advanceTicks(25);h.keyUp('w');s=h.api.getSnapshot();
const after=new Map(s.units.filter(u=>[guard.id,ranger.id].includes(u.id)).map(u=>[u.id,u]));
ok('wasd_moves_entire_selected_group',[guard.id,ranger.id].every(id=>after.get(id).y<before.get(id).y-8));
ok('wasd_claims_manual_override_for_every_group_member',[guard.id,ranger.id].every(id=>after.get(id).manualOverrideActive));
h.right(720,230);s=h.api.getSnapshot();let group=s.units.filter(u=>[guard.id,ranger.id].includes(u.id));
ok('right_click_ground_orders_all_selected_units',group.length===2&&group.every(u=>u.order==='move'&&u.moveTarget));
h.right(barracks.x,barracks.y);s=h.api.getSnapshot();group=s.units.filter(u=>[guard.id,ranger.id].includes(u.id));
ok('right_click_enemy_building_orders_all_selected_combat_units',group.length===2&&group.every(u=>u.order==='attackBuilding'&&u.targetBuildingId===barracks.id));
h.right(enemyGuard.x,enemyGuard.y);s=h.api.getSnapshot();group=s.units.filter(u=>[guard.id,ranger.id].includes(u.id));
ok('right_click_enemy_unit_orders_all_selected_combat_units',group.length===2&&group.every(u=>u.order==='attack'&&u.targetId===enemyGuard.id));
h.api.selectUnits([guard.id,ranger.id]);s=h.api.getSnapshot();let swingCount=s.manualCombat.swordSwings;
h.keyDown(' ');h.api.advanceTicks(1);h.keyUp(' ');s=h.api.getSnapshot();
const pilot=s.units.find(u=>u.id===guard.id),other=s.units.find(u=>u.id===ranger.id);
ok('space_melee_is_single_pilot_and_animated',s.manualCombat.swordSwings-swingCount===1&&pilot.swingRemaining>0&&other.swingRemaining===0);
h.keyDown('Escape');s=h.api.getSnapshot();ok('escape_clears_group_and_pilot',s.selection.count===0&&s.controller.unitId===null);
h.api.selectUnit(ranger.id);s=h.api.getSnapshot();ok('single_ranger_still_selectable',s.selection.count===1&&s.controller.unitId===ranger.id);
h.api.resetWorld();h.keyDown('Escape');h.down(230,390);h.move(310,470);h.up(310,470);s=h.api.getSnapshot();
const rectRoles=s.units.filter(u=>s.selection.unitIds.includes(u.id)).map(u=>u.role);
ok('rectangle_selection_still_selects_group',s.selection.count===2&&rectRoles.includes('Guard')&&rectRoles.includes('Ranger'));
h.keyDown('Escape');const collector=s.units.find(u=>u.faction==='blue'&&u.role==='Collector');h.click(collector.x,collector.y);h.click(collector.x,collector.y);s=h.api.getSnapshot();
const doubleRoles=s.units.filter(u=>s.selection.unitIds.includes(u.id)).map(u=>u.role);
ok('double_click_still_selects_all_units_of_type',s.selection.count===3&&doubleRoles.every(r=>r==='Collector'));
ok('version_and_snapshot_are_0_8',h.api.version==='0.8.0'&&h.api.getSnapshot().version==='0.8.0');
ok('sword_swing_animation_is_rendered',source.includes('ctx.arc(u.x,u.y,u.r+27')&&source.includes('u._swing>0'));
const result={checks:checks.length,passed:checks.filter(c=>c.passed).length,failed:checks.filter(c=>!c.passed).length,allPassed:checks.every(c=>c.passed),checks};
process.stdout.write(JSON.stringify(result,null,2)+'\n');
if(!result.allPassed)process.exit(1);
