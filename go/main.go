// Projectile motion: ideal formulas and an RK4 simulation with quadratic drag.
// Author: Amer Karim. Run: go run main.go ../cases.txt
package main

import (
	"bufio"
	"fmt"
	"math"
	"os"
	"strings"
)

const dt = 0.001

type state [4]float64

func deriv(s state, g, k float64) state {
	sp := math.Hypot(s[2], s[3])
	return state{s[2], s[3], -k * sp * s[2], -g - k*sp*s[3]}
}

func add(s, d state, h float64) state {
	var r state
	for i := range s {
		r[i] = s[i] + h*d[i]
	}
	return r
}

func main() {
	f, _ := os.Open(os.Args[1])
	defer f.Close()
	sc := bufio.NewScanner(f)
	i := 0
	for sc.Scan() {
		line := strings.TrimSpace(sc.Text())
		if line == "" || strings.HasPrefix(line, "#") {
			continue
		}
		var v, ang, h0, g, k float64
		fmt.Sscan(line, &v, &ang, &h0, &g, &k)
		i++
		a := ang * math.Pi / 180
		ivx, ivy := v*math.Cos(a), v*math.Sin(a)
		it := (ivy + math.Sqrt(ivy*ivy+2*g*h0)) / g
		ir, ih := ivx*it, h0+ivy*ivy/(2*g)
		s := state{0, h0, ivx, ivy}
		t, hmax := 0.0, h0
		var r, tt, vi float64
		for {
			k1 := deriv(s, g, k)
			k2 := deriv(add(s, k1, dt/2), g, k)
			k3 := deriv(add(s, k2, dt/2), g, k)
			k4 := deriv(add(s, k3, dt), g, k)
			var n state
			for j := 0; j < 4; j++ {
				n[j] = s[j] + dt/6*(k1[j]+2*k2[j]+2*k3[j]+k4[j])
			}
			if n[1] < 0 {
				fr := s[1] / (s[1] - n[1])
				r = s[0] + fr*(n[0]-s[0])
				vx := s[2] + fr*(n[2]-s[2])
				vy := s[3] + fr*(n[3]-s[3])
				tt = t + fr*dt
				vi = math.Hypot(vx, vy)
				break
			}
			s = n
			t += dt
			if s[1] > hmax {
				hmax = s[1]
			}
		}
		fmt.Printf("case %d: ideal_range=%.3f ideal_time=%.3f ideal_hmax=%.3f | range=%.3f time=%.3f hmax=%.3f impact_speed=%.3f\n",
			i, ir, it, ih, r, tt, hmax, vi)
	}
}
