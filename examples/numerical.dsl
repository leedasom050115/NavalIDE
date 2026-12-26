// Functions, control flow, vectors, matrices, and plots
function midDeflectionMm(forceN) {
    return forceN * 5 * 5 * 5 * 1000 / (48 * 200000000000 * 0.00001)
}

for k = 1 to 3 {
    print(midDeflectionMm(k * 2000))
}

loads = [2000, 4000, 6000, 8000, 10000]
deflectionMm = [midDeflectionMm(2000), midDeflectionMm(4000), midDeflectionMm(6000), midDeflectionMm(8000), midDeflectionMm(10000)]
plot(loads, deflectionMm)
bar(loads, deflectionMm)

K = [[2, -1], [-1, 2]]
u = [[1], [2]]
print(matmul(K, u))
