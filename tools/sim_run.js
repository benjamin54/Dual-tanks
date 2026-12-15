const { playGame, summarize } = require('./sim.js');
const N = +process.argv[2] || 300;
const run = (label, o) => { const r = []; for (let i = 0; i < N; i++) r.push(playGame(1000 + i, o)); summarize(label, r); };
run('normal vs normal', { repose: 180 });
run('dur vs dur (mort subite)', { repose: 180, lv0: 'hard', lv1: 'hard' });
run('dur (J1) vs normal (J2)', { repose: 180, lv0: 'hard', lv1: 'normal' });
