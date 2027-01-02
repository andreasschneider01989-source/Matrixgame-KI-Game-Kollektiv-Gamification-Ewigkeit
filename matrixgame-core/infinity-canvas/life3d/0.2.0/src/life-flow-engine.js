/* Didactic model of heterogeneous cellular/component turnover. Not a medical simulator. */
(function(root,factory){
  const api=factory();
  if(typeof module!=="undefined"&&module.exports) module.exports=api;
  if(root) root.MatrixgameLifeFlow=api;
})(typeof globalThis!=="undefined"?globalThis:this,function(){
  "use strict";
  const VERSION="0.2.0";
  const DAYS_PER_YEAR=365.2425;
  const GROUPS=Object.freeze([
    {id:"gut",name:"Darmepithel",short:"Darm",color:"#6fe2b4",count:22,kind:"cell",meanLifeDays:4.5,rateLabel:"wenige Tage",status:"MODEL·approx",note:"Didaktischer Mittelwert 4,5 Tage; reale Zelltypen und Darmabschnitte unterscheiden sich."},
    {id:"blood",name:"Rote Blutkörperchen",short:"Blut",color:"#ff8585",count:22,kind:"cell",meanLifeDays:120,rateLabel:"ca. 120 Tage",status:"SOURCE·approx",note:"Rund 3–4 Monate Lebensdauer als Lehrwert."},
    {id:"fat",name:"Fettzellen",short:"Fett",color:"#ffc76e",count:18,kind:"cell",annualRate:.10,rateLabel:"ca. 10 % / Jahr",status:"SOURCE",note:"Erwachsene Gesamtzahl bleibt im Mittel relativ stabil; etwa ein Zehntel wird jährlich ersetzt."},
    {id:"heart",name:"Herzmuskelzellen",short:"Herzmuskel",color:"#ff9b72",count:16,kind:"cell",annualRate:.01,rateLabel:"ca. 1 % / Jahr (junges Erw.)",status:"SOURCE·age-dependent",note:"Etwa 1 % jährlich bei jungen Erwachsenen; die Rate nimmt mit dem Alter ab. Dieses Modell hält den jungen Erwachsenen-Basiswert konstant."},
    {id:"cortex",name:"Neokortikale Neuronen",short:"Kortex",color:"#83c8ff",count:16,kind:"cell",annualRate:0,rateLabel:"kein nachweisbarer Austausch",status:"SOURCE·adult",note:"Die hier gezeigte adulte Kortex-Neuronenpopulation wird im Standardmodell nicht erneuert; Stützzellen sind eine andere Population."},
    {id:"oligo",name:"Oligodendrozyten",short:"Oligo",color:"#c5a5ff",count:14,kind:"cell",annualRate:1/300,rateLabel:"ca. 1 von 300 / Jahr",status:"SOURCE",note:"Zellpopulation sehr langlebig; jährliche Erneuerung ungefähr 1/300."},
    {id:"myelin",name:"Myelin-Komponenten",short:"Myelin",color:"#8be2ff",count:14,kind:"component",qualitative:"high",rateLabel:"hoher Austausch · Rate offen",status:"SOURCE·qualitative",note:"Myelin wird dynamisch erneuert, obwohl die produzierenden Zellen meist bleiben. Keine numerische Rate im Transkript angegeben; deshalb nur qualitative Darstellung."},
    {id:"lens",name:"Linsenkern-Kristalline",short:"Linse",color:"#e7e4ff",count:10,kind:"component",annualRate:0,rateLabel:"sehr persistent",status:"SOURCE·core",note:"Kernproteine werden überwiegend früh im Leben angelegt und kaum ersetzt. Nicht auf alle löslichen Linsenproteine verallgemeinern."},
    {id:"tendon",name:"Achillessehnen-Kern",short:"Sehne",color:"#d7c6a5",count:10,kind:"component",annualRate:0,rateLabel:"nahezu kein Austausch",status:"SOURCE·core",note:"Der zentrale Sehnenbereich wird nach dem Wachstum kaum erneuert; Muskelgewebe daneben verhält sich anders."},
    {id:"cartilage",name:"Gelenkknorpel-Kollagen",short:"Knorpel",color:"#a8c1ad",count:10,kind:"component",annualRate:0,rateLabel:"nahezu kein Austausch",status:"SOURCE·core",note:"Zentrales Knorpelkollagen wird nach dem Skelettwachstum praktisch kaum erneuert."}
  ]);
  const POSITIONS={gut:{x:-62,y:15,z:12},blood:{x:0,y:-4,z:0},fat:{x:-34,y:-55,z:-10},heart:{x:18,y:8,z:6},cortex:{x:10,y:63,z:4},oligo:{x:42,y:54,z:-8},myelin:{x:62,y:42,z:10},lens:{x:8,y:92,z:14},tendon:{x:60,y:-40,z:-12},cartilage:{x:-8,y:-86,z:2}};
  function clone(v){return JSON.parse(JSON.stringify(v));}
  function rng(seed){let x=(Number(seed)>>>0)||1;return ()=>{x^=x<<13;x^=x>>>17;x^=x<<5;return (x>>>0)/4294967296;};}
  function create(seed=42042){
    const random=rng(seed),groups=GROUPS.map(g=>({...clone(g),center:clone(POSITIONS[g.id]),cells:Array.from({length:g.count},(_,i)=>({id:`${g.id}-${String(i+1).padStart(3,"0")}`,ageDays:Math.round(random()*Math.max(1,g.meanLifeDays||DAYS_PER_YEAR*12)),generation:0}))}));
    const world={schemaVersion:"matrixgame.life-flow.world/0.2.0",version:VERSION,seed,tick:0,elapsedDays:0,groups,events:[],nextCellSerial:1000,xp:0,questCompleted:false,hippocampusScenario:"OPEN_DEBATED_NOT_SIMULATED"};
    event(world,"WORLD_CREATED","Life-Flow-Modell initialisiert",{seed,representativeObjects:groups.reduce((n,g)=>n+g.cells.length,0)});
    return world;
  }
  function event(world,type,summary,data={}){const e={id:`lf-${String(world.events.length+1).padStart(5,"0")}`,tick:world.tick,day:world.elapsedDays,type,epistemicStatus:"MODEL",summary,data:clone(data)};world.events.push(e);return e;}
  function replacementProbability(group,days){
    if(group.meanLifeDays>0)return 1-Math.exp(-days/group.meanLifeDays);
    if(Number.isFinite(group.annualRate)&&group.annualRate>0)return 1-Math.pow(1-group.annualRate,days/DAYS_PER_YEAR);
    if(group.qualitative==="high")return 0; // qualitative flow is visualized, not assigned an invented numerical rate
    return 0;
  }
  function step(input,days=1){
    if(!Number.isFinite(days)||days<=0||days>3650)throw new Error("Step must be 0 < days <= 3650.");
    const w=clone(input),random=rng((w.seed+1)^(w.tick*2654435761));
    w.tick++;w.elapsedDays+=days;
    const replaced=[];
    for(const g of w.groups){
      const p=replacementProbability(g,days);
      for(let i=0;i<g.cells.length;i++){
        const c=g.cells[i];c.ageDays+=days;
        if(p>0&&random()<p){
          const old={id:c.id,ageDays:Number(c.ageDays.toFixed(2))};
          const newId=`${g.id}-${String(w.nextCellSerial++).padStart(4,"0")}`;
          g.cells[i]={id:newId,ageDays:0,generation:c.generation+1};
          replaced.push({groupId:g.id,oldCellId:old.id,newCellId:newId,ageDays:old.ageDays});
        }
      }
    }
    event(w,"TIME_STEP",`Simulationszeit +${days} Tage`,{days,replaced:replaced.length,groups:Object.fromEntries(w.groups.map(g=>[g.id,g.cells.length]))});
    if(replaced.length)event(w,"CELL_RENEWAL",`${replaced.length} repräsentierte Objekte wurden ersetzt`,{replacements:replaced.slice(0,100)});
    if(!w.questCompleted&&w.elapsedDays>=DAYS_PER_YEAR){w.questCompleted=true;w.xp+=100;event(w,"QUEST_COMPLETE","Quest abgeschlossen: Muster bleibt – Material wechselt",{xpAwarded:100,totalXp:w.xp});}
    return w;
  }
  function stepMany(input,daysPerStep,count){let w=input;for(let i=0;i<count;i++)w=step(w,daysPerStep);return w;}
  function groupMetrics(g){const replaced=g.cells.filter(c=>c.generation>0).length;return {id:g.id,name:g.name,count:g.cells.length,meanAgeDays:Number((g.cells.reduce((s,c)=>s+c.ageDays,0)/Math.max(1,g.cells.length)).toFixed(1)),replacedThisRun:replaced,rateLabel:g.rateLabel,status:g.status,kind:g.kind};}
  function metrics(w){return {tick:w.tick,elapsedDays:Number(w.elapsedDays.toFixed(2)),elapsedYears:Number((w.elapsedDays/DAYS_PER_YEAR).toFixed(2)),representedObjects:w.groups.reduce((n,g)=>n+g.cells.length,0),replacements:w.groups.reduce((n,g)=>n+g.cells.filter(c=>c.generation>0).length,0),xp:w.xp,groups:w.groups.map(groupMetrics)};}
  function validate(w){if(w.schemaVersion!=="matrixgame.life-flow.world/0.2.0"||!Array.isArray(w.groups)||!Array.isArray(w.events))throw new Error("Invalid Life-Flow world");for(const g of w.groups){if(g.cells.length!==g.count)throw new Error(`Population invariant failed for ${g.id}`);}return true;}
  function exportJSONL(w){return w.events.map(e=>JSON.stringify({schemaVersion:"matrixgame.life-flow.event/0.2.0",seed:w.seed,...e})).join("\n")+"\n";}
  return Object.freeze({VERSION,DAYS_PER_YEAR,GROUPS,create,step,stepMany,replacementProbability,metrics,validate,exportJSONL,clone});
});