'use strict';
const M=require('../src/neuro-model.js');
console.log('Dimensionless teaching values only; not physiology or clinical advice.');
console.log('Co-activity example:',M.coincidenceTeachingExample(.8,.75,.9,.5,.15));
console.log('STDP pre-before-post:',M.pairStdpDelta(10).toFixed(4));
console.log('STDP post-before-pre:',M.pairStdpDelta(-10).toFixed(4));
console.log('Prediction error:',M.temporalDifferenceError(.9,.5).toFixed(2));
const agent=new M.DecisionAgent(['practice','rest'],.5);
console.log('Decision update:',agent.update('practice',.9,.2));