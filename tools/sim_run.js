const { playGame, summarize } = require('./sim.js');
const N = +process.argv[2] || 300;
const run = (label, o) => { const t = Date.now(); const r = []; for (let i = 0; i < N; i++) r.push(playGame(1000 + i, o)); summarize(label, r); console.error(label, ((Date.now() - t) / 1000).toFixed(1) + 's'); };
run('AVANT : normal vs normal, sans éboulement', { repose: 1e9 });
run('APRES : normal vs normal, éboulement 180', { repose: 180 });
run('APRES : dur (J1) vs normal (J2)', { repose: 180, lv0: 'hard', lv1: 'normal' });
run('APRES : normal (J1) vs dur (J2)', { repose: 180, lv0: 'normal', lv1: 'hard' });
run('APRES : dur vs dur', { repose: 180, lv0: 'hard', lv1: 'hard' });
