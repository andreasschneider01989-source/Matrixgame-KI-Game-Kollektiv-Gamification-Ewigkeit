'use strict';
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const root = path.join(__dirname, '..');
const file = path.join(root, 'synapse_signal_lab_v0_1.html');
const html = fs.readFileSync(file, 'utf8');
const schema = JSON.parse(fs.readFileSync(path.join(root, 'transcript-ir.schema.json'), 'utf8'));
const scripts = [...html.matchAll(/<script>([\s\S]*?)<\/script>/g)];
if (scripts.length !== 1) throw new Error('Expected one inline script; found ' + scripts.length);
new vm.Script(scripts[0][1], { filename: file });
const required = [
  'methylphenidate', 'amphetamine', 'bupropion', 'risperidone',
  'C₁₄H₁₉NO₂', 'C₁₃H₁₈ClNO', 'C₂₃H₂₇FN₄O₂',
  'DAT / NET', 'VMAT2', 'CYP2D6', 'UNREVIEWED',
  'executable:false', 'claimsVerified:false', 'approvedForRendering:false',
  'keine Dosis', 'kein allgemeines Gegenmittel', 'Quelle',
  'Methylphenidat + Risperidon', 'extrapyramidaler Symptome'
];
for (const token of required) {
  if (!html.includes(token)) throw new Error('Missing expected content: ' + token);
}
if (/type=["']number["']|doseSlider|dosageInput/i.test(html)) {
  throw new Error('The educational prototype must not include dosage controls.');
}
if (!html.includes('NICE NG87') || !html.includes('PubChem') || !html.includes('Zyban')) {
  throw new Error('Source references are missing.');
}
if (schema.properties.executable.const !== false || schema.properties.reviewRequired.const !== true) {
  throw new Error('Transcript IR must remain non-executable and require review.');
}
if (schema.properties.segments.items.properties.claimsVerified.type !== 'boolean') {
  throw new Error('Human review state must be representable in the IR schema.');
}
console.log('PASS: inline JavaScript syntax; ' + (required.length + 3) + ' content/schema checks; no dosage control.');
