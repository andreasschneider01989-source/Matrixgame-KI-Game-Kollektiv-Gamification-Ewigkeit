'use strict';
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const file = path.join(__dirname, '..', 'synapse_signal_lab_v0_1.html');
const html = fs.readFileSync(file, 'utf8');
const scripts = [...html.matchAll(/<script>([\\s\\S]*?)<\\/script>/g)];
if (scripts.length !== 1) throw new Error(`Expected one inline script; found ${scripts.length}`);
new vm.Script(scripts[0][1], { filename: file });
const required = [
  'methylphenidate', 'amphetamine', 'bupropion', 'risperidone',
  'C₁₄H₁₉NO₂', 'C₁₃H₁₈ClNO', 'C₂₃H₂₇FN₄O₂',
  'DAT / NET', 'VMAT2', 'CYP2D6', 'UNREVIEWED',
  'executable:false', 'approvedForRendering:false',
  'keine Dosis', 'kein allgemeines Gegenmittel'
];
for (const token of required) {
  if (!html.includes(token)) throw new Error(`Missing expected content: ${token}`);
}
if (/type=["']number["']|doseSlider|dosageInput/i.test(html)) {
  throw new Error('The educational prototype must not include dosage controls.');
}
if (!html.includes('NICE NG87') || !html.includes('PubChem')) {
  throw new Error('Source references are missing.');
}
console.log(`PASS: inline JavaScript syntax; ${required.length} content/boundary checks; no dosage control.`);
