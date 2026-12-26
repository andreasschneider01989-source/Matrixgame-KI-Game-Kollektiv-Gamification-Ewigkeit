(function (root, factory) {
  'use strict';
  const api = factory();
  if (typeof module === 'object' && module.exports) module.exports = api;
  if (root) root.MatrixgameBridge = api;
})(typeof globalThis !== 'undefined' ? globalThis : this, function () {
  'use strict';
  const CONTRACT_VERSION = '0.1.0';
  const ACTION_TYPES = new Set(['start','reset','set_mode','pause','move','stop','block','attack','fire','place_trap','interact']);
  const MAX_TICKS_PER_CALL = 10000;
  const MAX_ACTION_IDS = 512;

  function cloneJson(value) { return JSON.parse(JSON.stringify(value)); }
  function isFiniteNumber(value) { return typeof value === 'number' && Number.isFinite(value); }

  function validateWorldSnapshot(snapshot) {
    const errors = [];
    if (!snapshot || typeof snapshot !== 'object' || Array.isArray(snapshot)) return {valid:false,errors:['snapshot must be an object']};
    if (snapshot.schema_version !== CONTRACT_VERSION) errors.push('schema_version must be 0.1.0');
    if (snapshot.snapshot_type !== 'matrixgame.simulation.world') errors.push('unsupported snapshot_type');
    if (typeof snapshot.engine_id !== 'string' || !snapshot.engine_id) errors.push('engine_id is required');
    if (typeof snapshot.run_id !== 'string' || !snapshot.run_id) errors.push('run_id is required');
    if (!Number.isInteger(snapshot.tick) || snapshot.tick < 0) errors.push('tick must be a non-negative integer');
    if (!isFiniteNumber(snapshot.simulation_time_seconds) || snapshot.simulation_time_seconds < 0) errors.push('simulation_time_seconds must be non-negative');
    if (!snapshot.world_bounds || !isFiniteNumber(snapshot.world_bounds.width) || snapshot.world_bounds.width <= 0 || !isFiniteNumber(snapshot.world_bounds.height) || snapshot.world_bounds.height <= 0 || snapshot.world_bounds.unit !== 'game_unit') errors.push('world_bounds must contain positive width/height and unit=game_unit');
    if (!Array.isArray(snapshot.units)) errors.push('units must be an array');
    return {valid:errors.length===0,errors:errors};
  }

  function validateActionEnvelope(envelope, expectedTick) {
    const errors = [];
    if (!envelope || typeof envelope !== 'object' || Array.isArray(envelope)) return {valid:false,errors:['envelope must be an object']};
    if (envelope.schema_version !== CONTRACT_VERSION) errors.push('unsupported schema_version');
    if (typeof envelope.action_id !== 'string' || !envelope.action_id || envelope.action_id.length > 96) errors.push('invalid action_id');
    if (typeof envelope.actor_id !== 'string' || !envelope.actor_id || envelope.actor_id.length > 64) errors.push('invalid actor_id');
    if (!Number.isInteger(envelope.expected_tick) || envelope.expected_tick < 0) errors.push('expected_tick must be a non-negative integer');
    else if (Number.isInteger(expectedTick) && envelope.expected_tick !== expectedTick) errors.push('stale expected_tick');
    const action = envelope.action;
    if (!action || typeof action !== 'object' || Array.isArray(action) || !ACTION_TYPES.has(action.type)) errors.push('unsupported action type');
    else {
      const inRange = function(v,min,max){return isFiniteNumber(v)&&v>=min&&v<=max;};
      if (action.type === 'move' && (!inRange(action.dx,-1,1)||!inRange(action.dy,-1,1))) errors.push('move vector must be in [-1,1]');
      if (action.type === 'pause' && typeof action.paused !== 'boolean') errors.push('pause.paused must be boolean');
      if (action.type === 'block' && typeof action.enabled !== 'boolean') errors.push('block.enabled must be boolean');
      if (action.type === 'set_mode' && !['arena','survival','macro','micro'].includes(action.mode)) errors.push('unsupported mode');
      if (action.type === 'attack' && !['slash','thrust'].includes(action.style)) errors.push('unsupported attack style');
      if (action.type === 'fire' && (!['bolt','arrow'].includes(action.weapon)||!action.target||!inRange(action.target.x,0,1200)||!inRange(action.target.y,0,760))) errors.push('invalid fire target');
    }
    return {valid:errors.length===0,errors:errors};
  }

  function createBridge(engine) {
    if (!engine || typeof engine.getSnapshot !== 'function') throw new TypeError('engine.getSnapshot is required');
    if (typeof engine.engine_id !== 'string' || !engine.engine_id) throw new TypeError('engine.engine_id is required');
    const seenActionIds = new Set();
    let lastRunId = null;
    const capabilities = ['snapshot.read'];
    if (typeof engine.advanceTicks === 'function') capabilities.push('simulation.advance');
    if (typeof engine.resetWorld === 'function') capabilities.push('session.reset');
    if (typeof engine.setPaused === 'function') capabilities.push('pause.set');
    if (typeof engine.setMode === 'function') capabilities.push('mode.select');
    if (typeof engine.dispatchAction === 'function') capabilities.push('action.dispatch');

    function getSnapshot() {
      const snapshot = cloneJson(engine.getSnapshot());
      const check = validateWorldSnapshot(snapshot);
      if (!check.valid) throw new TypeError('Invalid Matrixgame snapshot: ' + check.errors.join('; '));
      if (lastRunId !== null && snapshot.run_id !== lastRunId) seenActionIds.clear();
      lastRunId = snapshot.run_id;
      return snapshot;
    }
    function advanceTicks(count) {
      if (typeof engine.advanceTicks !== 'function') throw new Error('simulation.advance is not supported');
      if (!Number.isInteger(count) || count < 0 || count > MAX_TICKS_PER_CALL) throw new RangeError('count must be an integer from 0 to ' + MAX_TICKS_PER_CALL);
      engine.advanceTicks(count);
      return getSnapshot();
    }
    function resetWorld() {
      if (typeof engine.resetWorld !== 'function') throw new Error('session.reset is not supported');
      seenActionIds.clear();
      engine.resetWorld.apply(engine, arguments);
      return getSnapshot();
    }
    function setPaused(value) {
      if (typeof engine.setPaused !== 'function') throw new Error('pause.set is not supported');
      if (typeof value !== 'boolean') throw new TypeError('paused value must be boolean');
      return engine.setPaused(value);
    }
    function setMode(mode) {
      if (typeof engine.setMode !== 'function') throw new Error('mode.select is not supported');
      if (typeof mode !== 'string' || !mode) throw new TypeError('mode must be a non-empty string');
      seenActionIds.clear();
      engine.setMode(mode);
      return getSnapshot();
    }
    function dispatchAction(envelope) {
      const snapshot = getSnapshot();
      const check = validateActionEnvelope(envelope, snapshot.tick);
      const actionId = envelope && typeof envelope.action_id === 'string' ? envelope.action_id : 'unknown';
      const actorId = envelope && typeof envelope.actor_id === 'string' ? envelope.actor_id : 'unknown';
      const receipt = function(accepted,code) {
        return {schema_version:CONTRACT_VERSION,action_id:actionId,actor_id:actorId,accepted:accepted,code:code,accepted_at_tick:snapshot.tick,run_id:snapshot.run_id};
      };
      if (!check.valid) return receipt(false,check.errors[0].toUpperCase().replace(/[^A-Z0-9]+/g,'_'));
      if (seenActionIds.has(envelope.action_id)) return receipt(false,'DUPLICATE_ACTION_ID');
      if (typeof engine.dispatchAction !== 'function') return receipt(false,'ACTION_DISPATCH_UNSUPPORTED');
      const result = engine.dispatchAction(cloneJson(envelope));
      if (result && result.accepted === true) {
        seenActionIds.add(envelope.action_id);
        if (seenActionIds.size > MAX_ACTION_IDS) seenActionIds.delete(seenActionIds.values().next().value);
      }
      return result ? cloneJson(result) : receipt(false,'ENGINE_RETURNED_NO_RECEIPT');
    }
    return Object.freeze({
      contract_version:CONTRACT_VERSION,engine_id:engine.engine_id,capabilities:Object.freeze(capabilities.slice()),
      getSnapshot:getSnapshot,advanceTicks:advanceTicks,resetWorld:resetWorld,setPaused:setPaused,setMode:setMode,dispatchAction:dispatchAction
    });
  }

  return Object.freeze({
    CONTRACT_VERSION:CONTRACT_VERSION,ACTION_TYPES:Object.freeze(Array.from(ACTION_TYPES)),
    validateWorldSnapshot:validateWorldSnapshot,validateActionEnvelope:validateActionEnvelope,createBridge:createBridge
  });
});