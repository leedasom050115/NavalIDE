// Ship: displacement, Froude number, effective power
ship S1 {
    LWL = 60 m
    B = 10 m
    T = 3 m
    Cb = 0.7
    rho = 1025 kg/m3
    V = 10 m/s
    RT = 50000 N
}

print(S1.volume())
print(S1.displacement())
print(S1.froude())
print(S1.effectivePower())
model(S1)
