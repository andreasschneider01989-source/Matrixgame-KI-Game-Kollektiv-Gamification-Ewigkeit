/**
 * Pure pointer-intent helpers for Matrixgame RTS input adapters.
 * Selection is resolved from the pointer-down origin; pointer-up coordinates
 * are only movement/aim coordinates and must not mutate selection.
 */
const DEFAULT_COMBAT_ROLES = new Set(['Guard', 'Ranger', 'Scout']);

/** Resolve a non-drag left-click using the object captured at pointer-down. */
export function resolveLeftClickSelection({
  originObject = null,
  keepPilotFocus = false,
  hadControlledUnit = false,
} = {}) {
  if (originObject?.faction === 'blue' && typeof originObject.role === 'string' && originObject.alive !== false) {
    return { type: 'select-unit', id: originObject.id, role: originObject.role };
  }
  if (originObject?.faction === 'blue' && typeof originObject.kind === 'string'
      && originObject.hp > 0 && !keepPilotFocus) {
    return { type: 'select-building', id: originObject.id, kind: originObject.kind };
  }
  if (keepPilotFocus) return { type: 'preserve-pilot' };
  if (!originObject && !hadControlledUnit) return { type: 'deselect' };
  return { type: 'no-op' };
}

/** Determine whether a left-button press should activate manual primary fire. */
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

/** RTS marquee policy; enemy-origin drags remain aim/fire gestures. */
export function canStartRtsMarquee({ mode = 'rts', originObject = null, additiveSelection = false } = {}) {
  return mode === 'rts'
    && (!originObject || originObject.faction === 'blue' || additiveSelection);
}
