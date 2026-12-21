'use strict';

const fs = require('node:fs');
const vm = require('node:vm');
const path = require('node:path');

const htmlPath = path.join(__dirname, '..', '..', 'examples', 'tower-fire-control-lab.html');
const html = fs.readFileSync(htmlPath, 'utf8');
const match = html.match(/<script>([\\s\\S]*?)<\\/script>/i);
if (!match) throw new Error('HTML has no embedded script');

const ids = [
  'units', 'unitsOut', 'towers', 'towersOut', 'interval', 'intervalOut', 'hp', 'hpOut',
  'run', 'step', 'reset', 'legacy', 'controlled',
  'legacyAlive', 'legacyDestroyed', 'legacyTicks', 'legacyDamage', 'legacyResult',
  'controlledAlive', 'controlledDestroyed', 'controlledTicks', 'controlledDamage', 'controlledResult'
];
const elements = new Map();
const drawCalls = { count: 0 };
const noop = () => { drawCalls.count++; };
const context2d = {
  clearRect: noop, fillRect: noop, beginPath: noop, moveTo: noop, lineTo: noop,
  stroke: noop, fillText: noop, arc: noop, fill: noop, closePath: noop
};
for (const id of ids) {
  const element = {
    id,
    value: ({units:'10', towers:'2', interval:'8', hp:'72'})[id] || '',
    _textContent: '',
    get textContent() { return this._textContent; },
    set textContent(value) { this._textContent = String(value); },
    listeners: Object.create(null),
    addEventListener(type, callback) { this.listeners[type] = callback; },
    getContext() { return context2d; },
    width: 520,
    height: 230
  };
  elements.set(id, element);
}
const document = { getElementById(id) { return elements.get(id); } };
let nextTimerId = 1;
const timers = new Map();
const sandbox = {
  document,
  setInterval(callback) { const id = nextTimerId++; timers.set(id, callback); return id; },
  clearInterval(id) { timers.delete(id); }
};
vm.runInNewContext(match[1], sandbox, { filename: 'tower-fire-control-lab.inline.js' });

const get = id => elements.get(id);
const click = id => {
  const fn = get(id).listeners.click;
  if (!fn) throw new Error('No click handler registered for ' + id);
  fn();
};
const assert = (condition, message) => {
  if (!condition) throw new Error('FAIL: ' + message);
};

assert(get('legacyAlive').textContent === '10', 'initial legacy unit count');
assert(get('controlledAlive').textContent === '10', 'initial controlled unit count');
assert(drawCalls.count > 0, 'initial canvas rendering occurred');

click('run');
assert(get('run').textContent.includes('Pause'), 'Start switches to Pause');
const timer = [...timers.values()][0];
for (let i = 0; i < 6; i++) timer();
assert(get('legacyTicks').textContent === '6', 'legacy simulation advances');
assert(get('controlledTicks').textContent === '6', 'controlled simulation advances in lockstep');

click('step');
assert(get('legacyTicks').textContent === '7', 'single-step advances exactly one tick');
assert(get('controlledTicks').textContent === '7', 'single-step keeps both models synchronized');
assert(get('run').textContent.includes('Start'), 'single-step pauses the timer');

get('units').value = '14';
get('units').listeners.input();
assert(get('unitsOut').textContent === '14', 'slider output updates');
assert(get('legacyAlive').textContent === '14', 'slider resets legacy scenario');
assert(get('controlledAlive').textContent === '14', 'slider resets controlled scenario');
assert(get('legacyTicks').textContent === '0', 'slider resets the tick counter');

click('run');
const timerAfterReset = [...timers.values()][0];
for (let i = 0; i < 1200; i++) timerAfterReset();
assert(get('legacyResult').textContent !== 'Bereit.', 'legacy simulation reaches a terminal state');
assert(get('controlledResult').textContent !== 'Bereit.', 'controlled simulation reaches a terminal state');

click('reset');
assert(get('legacyTicks').textContent === '0', 'Reset restarts legacy model');
assert(get('controlledTicks').textContent === '0', 'Reset restarts controlled model');
assert(get('run').textContent.includes('Start'), 'Reset returns to paused state');
console.log('PASS: 15 browser-UI smoke assertions.');
