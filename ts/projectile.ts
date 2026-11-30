// Projectile motion: ideal formulas and an RK4 simulation with quadratic drag.
// Author: Amer Karim. Build: tsc --target es2020 --module commonjs projectile.ts
// Run: node projectile.js ../cases.txt
declare const require: (m: string) => any;
declare const process: { argv: string[] };
const fs = require("fs");

type State = [number, number, number, number];
const DT = 0.001;

function deriv(s: State, g: number, k: number): State {
  const sp = Math.hypot(s[2], s[3]);
  return [s[2], s[3], -k * sp * s[2], -g - k * sp * s[3]];
}
function add(s: State, d: State, h: number): State {
  return [s[0] + h * d[0], s[1] + h * d[1], s[2] + h * d[2], s[3] + h * d[3]];
}

let i = 0;
for (const raw of fs.readFileSync(process.argv[2], "utf8").split("\n")) {
  const line = raw.trim();
  if (!line || line.startsWith("#")) continue;
  const [v, ang, h0, g, k] = line.split(/\s+/).map(Number);
  i++;
  const a = (ang * Math.PI) / 180;
  const ivx = v * Math.cos(a), ivy = v * Math.sin(a);
  const it = (ivy + Math.sqrt(ivy * ivy + 2 * g * h0)) / g;
  const ir = ivx * it, ih = h0 + (ivy * ivy) / (2 * g);
  let s: State = [0, h0, ivx, ivy];
  let t = 0, hmax = h0;
  let out = "";
  for (;;) {
    const k1 = deriv(s, g, k);
    const k2 = deriv(add(s, k1, DT / 2), g, k);
    const k3 = deriv(add(s, k2, DT / 2), g, k);
    const k4 = deriv(add(s, k3, DT), g, k);
    const n = [0, 1, 2, 3].map((j) => s[j] + (DT / 6) * (k1[j] + 2 * k2[j] + 2 * k3[j] + k4[j])) as State;
    if (n[1] < 0) {
      const f = s[1] / (s[1] - n[1]);
      const r = s[0] + f * (n[0] - s[0]);
      const vx = s[2] + f * (n[2] - s[2]), vy = s[3] + f * (n[3] - s[3]);
      out = `range=${r.toFixed(3)} time=${(t + f * DT).toFixed(3)} hmax=${hmax.toFixed(3)} impact_speed=${Math.hypot(vx, vy).toFixed(3)}`;
      break;
    }
    s = n;
    t += DT;
    if (s[1] > hmax) hmax = s[1];
  }
  console.log(`case ${i}: ideal_range=${ir.toFixed(3)} ideal_time=${it.toFixed(3)} ideal_hmax=${ih.toFixed(3)} | ${out}`);
}
