<!-- ak-author -->
<p align="center">
  <a href="https://eng-amer-karim.vercel.app"><img src="author.png" width="88" height="88" alt="Eng. Amer Karim"></a><br>
  <a href="https://eng-amer-karim.vercel.app"><b>Eng. Amer Karim</b> — Senior 2027 · One Day or Day One</a>
</p>

---

# Projectile Lab in 6 Languages

By Amer Karim.

One physics model, written six times: **Python, C++, Go, Java, JavaScript and TypeScript**. A script runs all of them on the same test cases and checks that they print identical numbers. A web page (HTML, CSS, JavaScript, Canvas) lets you throw the ball yourself and see the steps.

Live page: https://amerkarim114-hab.github.io/Projectile-Lab/

## The physics

A ball leaves height `h0` with speed `v` at angle `theta`.

- Without air: `vx = v cos(theta)`, `vy = v sin(theta)`, time in air `t = (vy + sqrt(vy^2 + 2 g h0)) / g`, range `vx * t`, maximum height `h0 + vy^2 / (2 g)`.
- With air drag: acceleration is `a = -k |v| v - g` (drag grows with the square of speed). There is no simple formula, so the programs integrate with Runge-Kutta 4 (RK4) using a step of 0.001 s. The landing point is found by linear interpolation between the last two steps.

Each program reads `cases.txt` (`v angle h0 g k` per line) and prints the ideal results and the RK4 results.

## Run it

```
sh run_all.sh
```

This needs python3, g++, go, Java 11+ and node with tsc. It runs all six programs and prints `matches python` for each one that agrees, then `ALL LANGUAGES AGREE`.

Single programs:

```
python3 python/projectile.py cases.txt
g++ -O2 -o projectile cpp/projectile.cpp && ./projectile cases.txt
cd go && go run main.go ../cases.txt
java java/Projectile.java cases.txt
node js/projectile.js cases.txt
tsc --target es2020 --module commonjs --outDir build/ts ts/projectile.ts && node build/ts/projectile.js cases.txt
```

## Check

For `v = 30 m/s`, `theta = 45 deg`, no drag, the ideal range is `v^2 sin(2 theta) / g = 900 / 9.81 = 91.743 m`. All six programs print `91.743`. With drag `k = 0.005` the range drops to `68.595 m`.

## Files

| Path | What it is |
| --- | --- |
| `python/projectile.py` | reference version |
| `cpp/projectile.cpp` | C++17 version |
| `go/main.go` | Go version |
| `java/Projectile.java` | Java version (single file, runs with `java Projectile.java`) |
| `js/projectile.js` | JavaScript for Node |
| `ts/projectile.ts` | TypeScript version |
| `index.html` | interactive page: simulation, solver steps, results table |
| `cases.txt` | shared test cases |
| `run_all.sh` | runs everything and compares outputs |
