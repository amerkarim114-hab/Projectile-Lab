// Projectile motion: ideal formulas and an RK4 simulation with quadratic drag.
// Author: Amer Karim. Run (Java 11+): java Projectile.java ../cases.txt
import java.io.*;
import java.util.*;

public class Projectile {
    static final double DT = 0.001;

    static double[] deriv(double[] s, double g, double k) {
        double sp = Math.hypot(s[2], s[3]);
        return new double[]{s[2], s[3], -k * sp * s[2], -g - k * sp * s[3]};
    }

    static double[] add(double[] s, double[] d, double h) {
        double[] r = new double[4];
        for (int i = 0; i < 4; i++) r[i] = s[i] + h * d[i];
        return r;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(args[0]));
        String line;
        int i = 0;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] p = line.split("\\s+");
            double v = Double.parseDouble(p[0]), ang = Double.parseDouble(p[1]), h0 = Double.parseDouble(p[2]);
            double g = Double.parseDouble(p[3]), k = Double.parseDouble(p[4]);
            i++;
            double a = Math.toRadians(ang);
            double ivx = v * Math.cos(a), ivy = v * Math.sin(a);
            double it = (ivy + Math.sqrt(ivy * ivy + 2 * g * h0)) / g;
            double ir = ivx * it, ih = h0 + ivy * ivy / (2 * g);
            double[] s = {0, h0, ivx, ivy};
            double t = 0, hmax = h0, r, tt, vi;
            while (true) {
                double[] k1 = deriv(s, g, k);
                double[] k2 = deriv(add(s, k1, DT / 2), g, k);
                double[] k3 = deriv(add(s, k2, DT / 2), g, k);
                double[] k4 = deriv(add(s, k3, DT), g, k);
                double[] n = new double[4];
                for (int j = 0; j < 4; j++) n[j] = s[j] + DT / 6 * (k1[j] + 2 * k2[j] + 2 * k3[j] + k4[j]);
                if (n[1] < 0) {
                    double f = s[1] / (s[1] - n[1]);
                    r = s[0] + f * (n[0] - s[0]);
                    double vx = s[2] + f * (n[2] - s[2]), vy = s[3] + f * (n[3] - s[3]);
                    tt = t + f * DT;
                    vi = Math.hypot(vx, vy);
                    break;
                }
                s = n;
                t += DT;
                if (s[1] > hmax) hmax = s[1];
            }
            System.out.println(String.format(Locale.US,
                "case %d: ideal_range=%.3f ideal_time=%.3f ideal_hmax=%.3f | range=%.3f time=%.3f hmax=%.3f impact_speed=%.3f",
                i, ir, it, ih, r, tt, hmax, vi));
        }
    }
}
