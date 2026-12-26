/**
 * Pure, DOM-independent selection helpers for Matrixgame RTS interfaces.
 * These helpers intentionally operate on plain unit records so the same
 * selection semantics can be reused by Canvas, DOM, JavaFX, or test adapters.
 */

/** Normalize two world-space points into an inclusive rectangle. */
export function normalizeSelectionRect(start, end) {
  const values = [start?.x, start?.y, end?.x, end?.y].map(Number);
  if (!values.every(Number.isFinite)) {
    throw new TypeError('Selection rectangle needs four finite coordinates.');
  }
  const [x1, y1, x2, y2] = values;
  return {
    left: Math.min(x1, x2),
    top: Math.min(y1, y2),
    right: Math.max(x1, x2),
    bottom: Math.max(y1, y2),
  };
}

/** Return living friendly units whose centers lie inside the rectangle. */
export function unitsInsideSelectionRect(units, start, end, factionId = 'blue') {
  if (!Array.isArray(units)) throw new TypeError('units must be an array.');
  const rect = normalizeSelectionRect(start, end);
  return units.filter((unit) => unit
    && unit.alive !== false
    && unit.faction === factionId
    && Number.isFinite(unit.x)
    && Number.isFinite(unit.y)
    && unit.x >= rect.left
    && unit.x <= rect.right
    && unit.y >= rect.top
    && unit.y <= rect.bottom);
}

/** Return all living friendly units of one exact role/type. */
export function unitsByRole(units, role, factionId = 'blue') {
  if (!Array.isArray(units)) throw new TypeError('units must be an array.');
  if (typeof role !== 'string' || role.length === 0) return [];
  return units.filter((unit) => unit
    && unit.alive !== false
    && unit.faction === factionId
    && unit.role === role);
}

/** Build a new selection set; additive=true preserves existing IDs. */
export function mergeUnitSelection(currentIds, foundUnits, { additive = false } = {}) {
  const next = new Set(additive ? currentIds : []);
  for (const unit of foundUnits ?? []) {
    if (unit && unit.id !== undefined && unit.id !== null) next.add(unit.id);
  }
  return next;
}

/**
 * Detect a double-click on the same unit within a time and screen-distance
 * window. previous and current use { id, role, x, y } with coordinates in
 * CSS pixels; now is the current timestamp in milliseconds.
 */
export function isSameUnitDoubleClick(previous, current, now = Date.now(), {
  maxDelayMs = 420,
  maxDistancePx = 26,
} = {}) {
  if (!previous || !current) return false;
  if (previous.id !== current.id || previous.role !== current.role) return false;
  const elapsed = now - Number(previous.time);
  const dx = Number(current.x) - Number(previous.x);
  const dy = Number(current.y) - Number(previous.y);
  return Number.isFinite(elapsed)
    && elapsed >= 0
    && elapsed <= maxDelayMs
    && Number.isFinite(dx)
    && Number.isFinite(dy)
    && Math.hypot(dx, dy) <= maxDistancePx;
}

/**
 * Decide whether a left-button drag starts a selection marquee.
 * In RTS mode, empty ground and friendly objects are valid origins. An enemy
 * object remains a manual-fire origin unless an additive-selection modifier is
 * held. In Micro mode, empty-ground drag remains available for manual aiming.
 */
export function canStartSelectionMarquee({
  mode = 'rts',
  hitObject = null,
  ctrlKey = false,
  metaKey = false,
  shiftKey = false,
} = {}) {
  const additive = ctrlKey || metaKey || shiftKey;
  return (mode === 'rts' && (!hitObject || hitObject.faction === 'blue'))
    || additive
    || hitObject?.faction === 'blue';
}

/** Prefer a combat unit as the active pilot; otherwise use the first unit. */
export function chooseSelectionPilot(units, isCombatUnit = () => false) {
  return units.find((unit) => isCombatUnit(unit)) ?? units[0] ?? null;
}
