'use strict';
const test=require('node:test');
const assert=require('node:assert/strict');
const fs=require('node:fs');
const paths=[
 'schemas/neuro-model.schema.json',
 'schemas/neurobiology-graph.schema.json',
 'examples/neurobiology-graph-v0.2.synthetic.json',
 'examples/intervention-mechanism-cards.json'
];
for(const path of paths){
 test('JSON parses: '+path,()=>{
  const value=JSON.parse(fs.readFileSync(path,'utf8'));
  assert.ok(value && typeof value==='object');
 });
}
