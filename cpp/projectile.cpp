// Projectile motion: ideal formulas and an RK4 simulation with quadratic drag.
// Author: Amer Karim. Build: g++ -O2 -o projectile projectile.cpp  Run: ./projectile ../cases.txt
#include <array>
#include <cmath>
#include <cstdio>
#include <fstream>
#include <sstream>
#include <string>

using S = std::array<double, 4>;
static const double DT = 0.001;
static const double PI = 3.14159265358979323846;

S deriv(const S& s, double g, double k) {
    double sp = std::hypot(s[2], s[3]);
    return {s[2], s[3], -k * sp * s[2], -g - k * sp * s[3]};
}
S add(const S& s, const S& d, double h) {
    return {s[0] + h * d[0], s[1] + h * d[1], s[2] + h * d[2], s[3] + h * d[3]};
}

int main(int argc, char** argv) {
    std::ifstream in(argv[1]);
    std::string line;
    int i = 0;
    while (std::getline(in, line)) {
        if (line.empty() || line[0] == '#') continue;
        std::istringstream ss(line);
        double v, ang, h0, g, k;
        ss >> v >> ang >> h0 >> g >> k;
        i++;
        double a = ang * PI / 180.0;
        double ivx = v * std::cos(a), ivy = v * std::sin(a);
        double it = (ivy + std::sqrt(ivy * ivy + 2 * g * h0)) / g;
        double ir = ivx * it, ih = h0 + ivy * ivy / (2 * g);
        S s = {0.0, h0, ivx, ivy};
        double t = 0, hmax = h0, r, tt, vi;
        while (true) {
            S k1 = deriv(s, g, k);
            S k2 = deriv(add(s, k1, DT / 2), g, k);
            S k3 = deriv(add(s, k2, DT / 2), g, k);
            S k4 = deriv(add(s, k3, DT), g, k);
            S n;
            for (int j = 0; j < 4; j++) n[j] = s[j] + DT / 6 * (k1[j] + 2 * k2[j] + 2 * k3[j] + k4[j]);
            if (n[1] < 0) {
                double f = s[1] / (s[1] - n[1]);
                r = s[0] + f * (n[0] - s[0]);
                double vx = s[2] + f * (n[2] - s[2]), vy = s[3] + f * (n[3] - s[3]);
                tt = t + f * DT;
                vi = std::hypot(vx, vy);
                break;
            }
            s = n;
            t += DT;
            if (s[1] > hmax) hmax = s[1];
        }
        std::printf("case %d: ideal_range=%.3f ideal_time=%.3f ideal_hmax=%.3f | range=%.3f time=%.3f hmax=%.3f impact_speed=%.3f\n",
                    i, ir, it, ih, r, tt, hmax, vi);
    }
    return 0;
}
