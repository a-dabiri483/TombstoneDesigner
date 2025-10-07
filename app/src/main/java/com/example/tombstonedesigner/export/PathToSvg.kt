package com.example.tombstonedesigner.export

import android.graphics.Path
import android.graphics.PathMeasure

object PathToSvg {
    // This is a best-effort approximation: convert path segments to SVG cubic/quadratic by sampling.
    // For production, a more accurate path iterator is recommended.
    fun pathToSvgPathData(path: Path): String {
        val pm = PathMeasure(path, false)
        val sb = StringBuilder()
        val pos = FloatArray(2)
        val tan = FloatArray(2)
        var first = true
        do {
            val length = pm.length
            var dist = 0f
            val step = maxOf(1f, length / 100f)
            while (dist <= length) {
                pm.getPosTan(dist, pos, tan)
                if (first) {
                    sb.append("M ${pos[0]} ${pos[1]} ")
                    first = false
                } else {
                    sb.append("L ${pos[0]} ${pos[1]} ")
                }
                dist += step
            }
        } while (pm.nextContour())
        return sb.toString().trim()
    }
}
