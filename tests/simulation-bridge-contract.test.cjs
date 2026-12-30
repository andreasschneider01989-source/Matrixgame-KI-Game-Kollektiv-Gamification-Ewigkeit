'use strict';
const test = require('node:test');
const assert = require('node:assert/strict');
const Bridge = require('../matrixgame-protocol/simulation-bridge.js');

function makeEngine() {
  let tick=0,run=1,paused=false,mode='arena';
  const accepted=[];
  function snapshot() {
    return {schema_version:'0.1.0',snapshot_type:'matrixgame.simulation.world',engine_id:'test-engine',
      run_id:'test-'+run,tick:tick,simulation_time_seconds:tick/120,mode:mode,status:paused?'paused':'running',
      world_bounds:{width:1200,height:760,unit:'game_unit'},
      units:[{id:1,faction:'blue',type:'player',position:{x:100,y:100}}]};
  }
  return {
    engine_id:'test-engine',getSnapshot:snapshot,
    advanceTicks:function(n){tick+=n;},resetWorld:function(){tick=0;run+=1;},
    setPaused:function(value){paused=value;return paused;},
    setMode:function(value){mode=value;tick=0;run+=1;},
    dispatchAction:function(envelope){accepted.push(envelope.action_id);return {
      schema_version:'0.1.0',action_id:envelope.action_id,actor_id:envelope.actor_id,
      accepted:true,code:'ACCEPTED',accepted_at_tick:tick,run_id:'test-'+run};},
    accepted:accepted
  };
}

test('snapshot is validated and returned as a defensive copy',function(){
  const native=makeEngine(),bridge=Bridge.createBridge(native),first=bridge.getSnapshot();
  first.units[0].position.x=-999;
  assert.equal(bridge.getSnapshot().units[0].position.x,100);
  assert.equal(bridge.engine_id,'test-engine');
  assert.ok(bridge.capabilities.includes('snapshot.read'));
});

test('advancement is bounded and deterministic at the contract boundary',function(){
  const bridge=Bridge.createBridge(makeEngine());
  assert.equal(bridge.advanceTicks(120).tick,120);
  assert.equal(bridge.getSnapshot().simulation_time_seconds,1);
  assert.throws(function(){bridge.advanceTicks(-1);},RangeError);
  assert.throws(function(){bridge.advanceTicks(10001);},RangeError);
  assert.throws(function(){bridge.advanceTicks(1.5);},RangeError);
});

test('action dispatch rejects stale ticks, invalid vectors and duplicate IDs',function(){
  const native=makeEngine(),bridge=Bridge.createBridge(native);
  const envelope={schema_version:'0.1.0',action_id:'move-1',actor_id:'agent',expected_tick:0,action:{type:'move',dx:1,dy:0}};
  assert.equal(bridge.dispatchAction({...envelope,expected_tick:1}).accepted,false);
  assert.equal(bridge.dispatchAction({...envelope,action:{type:'move',dx:2,dy:0}}).accepted,false);
  assert.equal(bridge.dispatchAction(envelope).accepted,true);
  assert.equal(bridge.dispatchAction(envelope).code,'DUPLICATE_ACTION_ID');
  assert.deepEqual(native.accepted,['move-1']);
});

test('reset clears the action idempotency window and changes run identity',function(){
  const bridge=Bridge.createBridge(makeEngine());
  const envelope={schema_version:'0.1.0',action_id:'start-1',actor_id:'agent',expected_tick:0,action:{type:'start'}};
  assert.equal(bridge.dispatchAction(envelope).accepted,true);
  assert.equal(bridge.dispatchAction(envelope).accepted,false);
  assert.match(bridge.resetWorld().run_id,/test-2/);
  assert.equal(bridge.dispatchAction(envelope).accepted,true);
});

test('pause setter requires a boolean and mode selection is exposed when supported',function(){
  const bridge=Bridge.createBridge(makeEngine());
  assert.throws(function(){bridge.setPaused('yes');},TypeError);
  assert.equal(bridge.setPaused(true),true);
  assert.equal(bridge.setMode('micro').mode,'micro');
});