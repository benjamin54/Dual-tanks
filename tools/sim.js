// Simulateur headless de Dual Tanks : exécute le vrai script de web/index.html dans un contexte vm avec un faux canvas.
const vm = require('vm'), fs = require('fs');
const SRC = fs.readFileSync(process.env.GAME_HTML || require('path').join(__dirname, '..', 'Dual tanks', 'web', 'index.html'), 'utf8');
const SCRIPT = SRC.match(/<script>([\s\S]*)<\/script>/)[1];

function makeGame(seed) {
  let s = seed >>> 0;
  const rng = () => { s = (s + 0x6D2B79F5) | 0; let t = Math.imul(s ^ (s >>> 15), 1 | s); t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t; return ((t ^ (t >>> 14)) >>> 0) / 4294967296; };
  const M = Object.create(Math); M.random = rng;
  const noop = () => {};
  const ctx = new Proxy({}, { get: (t, k) => (k in t ? t[k] : noop), set: (t, k, v) => { t[k] = v; return true; } });
  const canvas = { width: 1800, height: 1000, getContext: () => ctx, addEventListener: noop, focus: noop, getBoundingClientRect: () => ({ left: 0, top: 0, width: 900, height: 500 }) };
  const win = { addEventListener: noop };
  const sandbox = { Math: M, document: { getElementById: () => canvas }, window: win, location: { pathname: '/' }, performance: { now: () => 0 },
    requestAnimationFrame: noop, Image: class { set src(v) { setTimeout(() => this.onload && this.onload(), 0); } }, setTimeout, console };
  vm.createContext(sandbox); vm.runInContext(SCRIPT, sandbox);
  return { d: win.__dualTanks, rng };
}
const inc = (o, k, v) => { o[k] = (o[k] || 0) + v; };

function playGame(seed, opts) {
  const { d, rng } = makeGame(seed);
  d.GROUND.REPOSE = opts.repose;
  d.startGame(0, opts.lv0 || 'normal');
  const g = d.game;
  g.tanks[0].ai.lv = d.AI_LEVELS[opts.lv0 || 'normal']; g.tanks[1].ai.lv = d.AI_LEVELS[opts.lv1 || 'normal'];
  const rec = { shots: [{}, {}], hits: [{}, {}], dmg: [{}, {}], maxStuck: 0, blocked: 0 };
  for (const name of ['obus', 'missiles', 'mines']) {
    const arr = g[name], push = arr.push.bind(arr);
    arr.push = (...xs) => { xs.forEach((o) => inc(rec.shots[o.player], o.kind, 1)); return push(...xs); };
  }
  for (const t of g.tanks) {
    const hit = t.hit.bind(t);
    t.hit = (dmg, kind) => { const att = 1 - t.id; inc(rec.hits[att], kind, 1); inc(rec.dmg[att], kind, dmg); return hit(dmg, kind); };
  }
  let f = 0;
  for (; f < (opts.maxFrames || 6000); f++) {
    d.update();
    for (const t of g.tanks) rec.maxStuck = Math.max(rec.maxStuck, t.stuck);
    if (g.state === 'end') break;
  }
  rec.frames = f; rec.life = [g.tanks[0].life, g.tanks[1].life]; rec.blocked = g.tanks[0].blocked + g.tanks[1].blocked;
  rec.winner = g.state !== 'end' ? 'timeout' : (rec.life[0] > 0 ? 0 : (rec.life[1] > 0 ? 1 : 'draw'));
  return rec;
}

function wilson(k, n) { if (!n) return [0, 0]; const z = 1.96, p = k / n, den = 1 + z * z / n, c = p + z * z / (2 * n), w = z * Math.sqrt(p * (1 - p) / n + z * z / (4 * n * n)); return [(c - w) / den, (c + w) / den]; }
const pct = (x) => (100 * x).toFixed(1) + '%';
function summarize(label, recs) {
  const n = recs.length, cnt = { 0: 0, 1: 0, draw: 0, timeout: 0 };
  recs.forEach((r) => cnt[r.winner]++);
  const dec = cnt[0] + cnt[1], ci = wilson(cnt[0], dec);
  const frames = recs.map((r) => r.frames).sort((a, b) => a - b);
  console.log('\n=== ' + label + ' (' + n + ' parties) ===');
  console.log('J1 gagne ' + cnt[0] + ' | J2 gagne ' + cnt[1] + ' | nuls ' + cnt.draw + ' | délais dépassés ' + cnt.timeout);
  console.log('Part de J1 parmi les parties décidées : ' + pct(cnt[0] / dec) + '  IC95% [' + pct(ci[0]) + ' ; ' + pct(ci[1]) + ']');
  console.log('Durée (s) médiane ' + (frames[n >> 1] / 50).toFixed(1) + ' | p90 ' + (frames[Math.floor(n * 0.9)] / 50).toFixed(1) + ' | moyenne ' + (frames.reduce((a, b) => a + b, 0) / n / 50).toFixed(1));
  const kinds = ['obus', 'barrage', 'missile', 'mine'];
  let totalDmg = 0; const tab = {};
  for (const k of kinds) {
    let shots = 0, hits = 0, dmg = 0;
    recs.forEach((r) => { for (const p of [0, 1]) { shots += r.shots[p][k] || 0; hits += r.hits[p][k] || 0; dmg += r.dmg[p][k] || 0; } });
    tab[k] = { shots, hits, dmg }; totalDmg += dmg;
  }
  for (const k of kinds) { const t = tab[k]; console.log(('  ' + k).padEnd(10) + ' tirs/partie ' + (t.shots / n / 2).toFixed(2).padStart(5) + ' | touches ' + (t.shots ? pct(t.hits / t.shots) : '  -  ').padStart(6) + ' | part des dégâts ' + pct(totalDmg ? t.dmg / totalDmg : 0).padStart(6)); }
  const stuck = recs.filter((r) => r.maxStuck >= 50).length;
  console.log('Parties avec un tank bloqué ≥ 1 s : ' + stuck + ' (' + pct(stuck / n) + ') | images de blocage moyennes/partie : ' + (recs.reduce((a, r) => a + r.blocked, 0) / n).toFixed(1));
  return { cnt, tab };
}

function trap(repose) {            // scénario : 4 cratères empilés, le tank au fond essaie d'en sortir
  const { d } = makeGame(1);
  d.GROUND.REPOSE = repose; d.startGame(2); const g = d.game, t = g.tanks[0];
  const cx = t.x;
  for (let k = 0; k < 4; k++) g.craters.push(new d.Crater(cx, d.Ground.heightAt(cx), 450));
  for (let i = 0; i < 30; i++) t.update();
  const depth = 1300 - d.Ground.heightAt(cx);
  let maxSlope = 0; for (let i = 0; i < d.Ground.n - 1; i++) maxSlope = Math.max(maxSlope, Math.abs(d.Ground.h[i] - d.Ground.h[i + 1]));
  const res = {};
  for (const dir of [1, -1]) {
    t.x = cx; for (let i = 0; i < 30; i++) t.update();
    for (let i = 0; i < 400; i++) { t.move(dir * 40); t.update(); }
    res[dir > 0 ? 'droite' : 'gauche'] = Math.round(t.x - cx);
  }
  return { profondeur: Math.round(depth), pente_max: Math.round(maxSlope), deplacement: res };
}

module.exports = { playGame, summarize, trap, makeGame };

if (require.main === module) {
  const N = +process.argv[2] || 200;
  const mode = process.argv[3] || 'all';
  const run = (label, opts) => { const recs = []; for (let i = 0; i < N; i++) recs.push(playGame(1000 + i, opts)); return summarize(label, recs); };
  if (mode === 'trap' || mode === 'all') {
    console.log('--- Scénario de blocage (4 cratères de rayon 450 au même endroit) ---');
    console.log('sans éboulement (ancien comportement):', JSON.stringify(trap(1e9)));
    console.log('avec éboulement (REPOSE=180)         :', JSON.stringify(trap(180)));
  }
  if (mode === 'ai' || mode === 'all') {
    run('AVANT correctif : normal vs normal, sans éboulement', { repose: 1e9, lv0: 'normal', lv1: 'normal' });
    run('APRÈS correctif : normal vs normal, éboulement 180', { repose: 180, lv0: 'normal', lv1: 'normal' });
  }
}
