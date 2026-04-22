package com.mx.mondra.tuner.domain

import kotlin.math.sqrt

class PitchDetector(private val threshold: Float = 0.15f) {

    fun detect(samples: ShortArray, sampleRate: Int): Float? {
        val n = samples.size / 2
        val floats = FloatArray(samples.size) { samples[it] / 32768f }

        val diff = FloatArray(n)
        for (tau in 1 until n) {
            var sum = 0f
            for (i in 0 until n) {
                val delta = floats[i] - floats[i + tau]
                sum += delta * delta
            }
            diff[tau] = sum
        }

        val cmndf = FloatArray(n)
        cmndf[0] = 1f
        var runningSum = 0f
        for (tau in 1 until n) {
            runningSum += diff[tau]
            cmndf[tau] = if (runningSum == 0f) 1f else diff[tau] * tau / runningSum
        }

        var tau = 2
        while (tau < n - 1) {
            if (cmndf[tau] < threshold) {
                while (tau + 1 < n && cmndf[tau + 1] < cmndf[tau]) tau++
                val refined = refine(cmndf, tau)
                val frequency = sampleRate / refined
                return if (frequency in 20f..8000f) frequency else null
            }
            tau++
        }
        return null
    }

    private fun refine(cmndf: FloatArray, tau: Int): Float {
        if (tau <= 0 || tau >= cmndf.size - 1) return tau.toFloat()
        val prev = cmndf[tau - 1]
        val curr = cmndf[tau]
        val next = cmndf[tau + 1]
        val denom = 2f * (2f * curr - prev - next)
        return if (denom == 0f) tau.toFloat() else tau + (next - prev) / denom
    }
}
