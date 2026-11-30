"""Projectile motion: ideal formulas and an RK4 simulation with quadratic drag.
Author: Amer Karim. Usage: python3 projectile.py ../cases.txt"""
import math
import sys

DT = 0.001


def ideal(v, ang, h0, g):
    a = math.radians(ang)
    vx, vy = v * math.cos(a), v * math.sin(a)
    t = (vy + math.sqrt(vy * vy + 2 * g * h0)) / g
    return vx * t, t, h0 + vy * vy / (2 * g)


def deriv(s, g, k):
    x, y, vx, vy = s
    sp = math.hypot(vx, vy)
    return (vx, vy, -k * sp * vx, -g - k * sp * vy)


def add(s, d, h):
    return tuple(a + h * b for a, b in zip(s, d))


def simulate(v, ang, h0, g, k):
    a = math.radians(ang)
    s = (0.0, h0, v * math.cos(a), v * math.sin(a))
    t, hmax = 0.0, h0
    while True:
        k1 = deriv(s, g, k)
        k2 = deriv(add(s, k1, DT / 2), g, k)
        k3 = deriv(add(s, k2, DT / 2), g, k)
        k4 = deriv(add(s, k3, DT), g, k)
        n = tuple(s[i] + DT / 6 * (k1[i] + 2 * k2[i] + 2 * k3[i] + k4[i]) for i in range(4))
        if n[1] < 0:
            f = s[1] / (s[1] - n[1])
            x = s[0] + f * (n[0] - s[0])
            vx = s[2] + f * (n[2] - s[2])
            vy = s[3] + f * (n[3] - s[3])
            return x, t + f * DT, hmax, math.hypot(vx, vy)
        s, t = n, t + DT
        hmax = max(hmax, s[1])


def main(path):
    i = 0
    for line in open(path):
        line = line.strip()
        if not line or line.startswith("#"):
            continue
        v, ang, h0, g, k = map(float, line.split())
        i += 1
        ir, it, ih = ideal(v, ang, h0, g)
        r, t, h, vi = simulate(v, ang, h0, g, k)
        print(f"case {i}: ideal_range={ir:.3f} ideal_time={it:.3f} ideal_hmax={ih:.3f} | "
              f"range={r:.3f} time={t:.3f} hmax={h:.3f} impact_speed={vi:.3f}")


if __name__ == "__main__":
    main(sys.argv[1])
