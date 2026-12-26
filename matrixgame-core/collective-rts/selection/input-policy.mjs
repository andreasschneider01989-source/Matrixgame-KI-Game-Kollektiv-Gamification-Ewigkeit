/**
 * Pure pointer-intent and manual-control policy helpers for Matrixgame RTS.
 * These functions are framework- and renderer-independent and can be reused
 * by Canvas, DOM, JavaFX, or other adapters.
 */
const DEFAULT_COMBAT_ROLES = new Set(['Guard', 'Ranger', 'Scout']);

/**
 * Resolve a non-drag left-click using the object captured at pointer-down.
 * Enemy and ground clicks are never selection-clearing actions; Escape owns
 * explicit deselection. Own buildings remain selectable even with a pilot.
 */
export function resolveLeftClickSelection({ originObject = null } = {}) {
  if (originObject?.faction === 'blue'
      && typeof originObject.role === 'string'
      && originObject.alive !== false) {
    return { type: 'select-unit', id: originObject.id, role: originObject.role };
  }
  if (originObject?.faction === 'blue'
      && typeof originObject.kind === 'string'
      && Number(originObject.hp) > 0) {
    return { type: 'select-building', id: originObject.id, kind: originObject.kind };
  }
  return { type: 'no-op' };
}

/** Whether a left-button press activates manual primary fire. */
export function shouldFireManualPrimary({
  pilot = null,
  controllerMode = 'hybrid',
  originObject = null,
  additiveSelection = false,
  combatRoles = DEFAULT_COMBAT_ROLES,
} = {}) {
  return !!pilot
    && pilot.faction === 'blue'
    && pilot.alive !== false
    && combatRoles.has(pilot.role)
    && controllerMode !== 'ai'
    && !(originObject && originObject.faction === 'blue')
    && !additiveSelection;
}

/**
 * RTS marquee policy. Ordinary drag belongs to an active combat pilot's aim
 * channel. Shift/Ctrl/Meta explicitly opts into group selection.
 */
export function canStartRtsMarquee({
  mode = 'rts',
  originObject = null,
  additiveSelection = false,
  combatPilotActive = false,
} = {}) {
  if (additiveSelection) return true;
  if (mode !== 'rts' || combatPilotActive) return false;
  return !originObject || originObject.faction === 'blue';
}

/**
 * Manual override lifecycle. Once direct input claims a pilot, it persists
 * until an explicit RTS order, AI profile, or pilot switch releases it.
 */
export function nextManualOverrideState({
  wasActive = false,
  directInput = false,
  hasActivePilot = true,
  controllerMode = 'hybrid',
  explicitRtsOrder = false,
  pilotSwitch = false,
} = {}) {
  if (!hasActivePilot || controllerMode === 'ai' || explicitRtsOrder || pilotSwitch) return false;
  return wasActive || directInput;
}
