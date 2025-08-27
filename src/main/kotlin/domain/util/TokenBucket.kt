package com.example.domain.util

class TokenBucket(private val ratePerSecond: Double, burst: Int) {
    private val capacity = burst.toDouble()
    private var tokens = capacity
    private var lastRefill = System.nanoTime()

    @Synchronized
    fun tryConsume(): Boolean {
        val now = System.nanoTime()
        val elapsedSec = (now - lastRefill) / 1_000_000_000.0
        tokens = (tokens + elapsedSec * ratePerSecond).coerceAtMost(capacity)
        lastRefill = now
        return if (tokens >= 1.0) { tokens -= 1.0; true } else false
    }
}
