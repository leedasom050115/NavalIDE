// Wave: phase speed and frequency
wave W1 {
    H = 2 m
    lambda = 20 m
    Tw = 5 s
}

print(W1.waveSpeed())
print(W1.waveFrequency())
model(W1)
