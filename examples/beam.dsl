// Simply supported beam with a central point load
beam B1 {
    L = 5 m
    E = 200000000000 Pa
    I = 0.00001 m4
    c = 0.1 m
    P = 10000 N
    loadPos = 2.5 m
    supportA = 0 m
    supportB = 5 m
}

print(B1.pointLoadMoment())
print(B1.pointLoadStress())
print(B1.pointLoadDeflection())
model(B1)
