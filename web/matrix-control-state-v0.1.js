'use strict';

/*
 * Matrix Control state adapter v0.1.0
 * UI-only deterministic toy graph for the Matrixgame Control Deck.
 * It is NOT a canonical world model, physical simulator, or human metric.
 */
const REGION_IDS = Object.freeze(['numeria','gravitas','lumen','gaia','noema','astra','harmonia']);
const DEFAULT_MATRIX_CONTROL = Object.freeze({
  version:'0.1.0', tick:0, rho:0.25, coupling:0.4, resourceBudget:100, selectedNode:'numeria',
  nodes:Object.freeze({numeria:64,gravitas:52,lumen:70,gaia:60,noema:48,astra:45,harmonia:55})
});
const MATRIX_EDGES = Object.freeze([
  Object.freeze(['numeria','gravitas',0.65]),Object.freeze(['numeria','lumen',0.8]),
  Object.freeze(['numeria','harmonia',0.35]),Object.freeze(['gravitas','gaia',0.55]),
  Object.freeze(['gravitas','astra',0.35]),Object.freeze(['lumen','gaia',0.8]),
  Object.freeze(['lumen','astra',0.7]),Object.freeze(['gaia','noema',0.55]),
  Object.freeze(['noema','harmonia',0.85]),Object.freeze(['astra','harmonia',0.45]),
  Object.freeze(['gaia','harmonia',0.3])
]);
function clone(value){return JSON.parse(JSON.stringify(value));}
function normalizeMatrixControl(raw){
  const state=clone(DEFAULT_MATRIX_CONTROL);
  if(!raw||typeof raw!=='object')return state;
  const nodes=raw.nodes&&typeof raw.nodes==='object'?raw.nodes:{};
  state.tick=Number.isInteger(raw.tick)?Math.max(0,raw.tick):0;
  state.rho=Number.isFinite(raw.rho)?Math.max(0,Math.min(1,raw.rho)):state.rho;
  state.coupling=Number.isFinite(raw.coupling)?Math.max(0,Math.min(1,raw.coupling)):state.coupling;
  state.resourceBudget=Number.isFinite(raw.resourceBudget)?Math.max(0,Math.min(100,raw.resourceBudget)):state.resourceBudget;
  state.selectedNode=REGION_IDS.includes(raw.selectedNode)?raw.selectedNode:state.selectedNode;
  for(const id of REGION_IDS){const value=Number(nodes[id]);state.nodes[id]=Number.isFinite(value)?Math.max(0,Math.min(100,Math.round(value))):state.nodes[id];}
  return state;
}
function validateMatrixControl(state){
  if(!state||state.version!=='0.1.0'||!Number.isInteger(state.tick)||state.tick<0)throw new Error('Matrix-Control-State: Version/Tick ungültig.');
  for(const key of ['rho','coupling','resourceBudget']){
    const max=key==='resourceBudget'?100:1;
    if(!Number.isFinite(state[key])||state[key]<0||state[key]>max)throw new Error('Matrix-Control-State: '+key+' außerhalb des Bereichs.');
  }
  if(!REGION_IDS.includes(state.selectedNode))throw new Error('Matrix-Control-State: selectedNode ungültig.');
  for(const id of REGION_IDS){if(!Number.isInteger(state.nodes?.[id])||state.nodes[id]<0||state.nodes[id]>100)throw new Error('Matrix-Control-State: Knotensignal '+id+' ungültig.');}
  return true;
}
function simulateMatrixStep(input){
  const current=normalizeMatrixControl(input);const next=clone(current);const prior=current.nodes;
  const gain=current.coupling*(1-current.rho)*(current.resourceBudget/100);
  for(const id of REGION_IDS){
    const neighbours=MATRIX_EDGES.filter(([a,b])=>a===id||b===id).map(([a,b,weight])=>({id:a===id?b:a,weight}));
    if(!neighbours.length||gain===0)continue;
    const weightSum=neighbours.reduce((sum,item)=>sum+item.weight,0);
    const weightedMean=neighbours.reduce((sum,item)=>sum+prior[item.id]*item.weight,0)/weightSum;
    const delta=(weightedMean-prior[id])*gain*0.28;
    next.nodes[id]=Math.max(0,Math.min(100,Math.round(prior[id]+delta)));
  }
  next.tick=current.tick+1;validateMatrixControl(next);return next;
}
function matrixMean(state){
  validateMatrixControl(state);
  return Math.round(REGION_IDS.reduce((sum,id)=>sum+state.nodes[id],0)/REGION_IDS.length*10)/10;
}
const api=Object.freeze({REGION_IDS,DEFAULT_MATRIX_CONTROL,MATRIX_EDGES,normalizeMatrixControl,validateMatrixControl,simulateMatrixStep,matrixMean});
if(typeof module!=='undefined'&&module.exports)module.exports=api;
if(typeof globalThis!=='undefined')globalThis.MatrixgameMatrixControl=api;
