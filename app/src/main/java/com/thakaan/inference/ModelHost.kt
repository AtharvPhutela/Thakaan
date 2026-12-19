package com.thakaan.inference

import android.content.Context
import android.os.Build
import android.os.Process

/**
 * App-wide holder for the inference seam. Order of preference: NPU, then GPU, then CPU.
 *
 * The app installs on Android 8.0+ and on 32-bit phones, but the NPU (QNN), the GPU delegate and the Gemma language model
 * ship 64-bit libraries built for Android 13+. On any other phone those back ends are never touched: the seam holds the CPU
 * only, which every model supports (invariant 3: a missing accelerator changes speed, never a level).
 */
object ModelHost {
    /** True on a 64-bit process running Android 13 or newer: the only phones where the NPU, GPU and Gemma paths can load. */
    val acceleratorsSupported: Boolean
        get() = Build.VERSION.SDK_INT >= 33 && Process.is64Bit()

    /** Why the NPU, GPU and Gemma paths are off on this phone, or null when they are available. */
    val acceleratorsNote: String?
        get() = if (acceleratorsSupported) null else "NPU, GPU and Gemma need a 64-bit phone on Android 13 or newer; this phone uses the CPU"

    private fun defaultEngines(app: Context): List<InferenceEngine> =
        if (acceleratorsSupported) listOf(QnnEngine(app), GpuEngine(app), CpuEngine(app)) else listOf(CpuEngine(app))

    @Volatile var seam: InferenceSeam = InferenceSeam(emptyList())
        private set

    /** Result of the last NPU-vs-CPU output comparison, for Diagnostics. */
    @Volatile var lastCheck: String = ""

    private val tiny = ModelSpec("tiny", "tiny.tflite")

    fun init(ctx: Context) {
        if (seam.report == null && seam.active == null) {
            val app = ctx.applicationContext
            seam = InferenceSeam(defaultEngines(app))
        }
    }

    /** Loads the tiny test model through the seam, runs it, and checks the output against a plain CPU run. */
    fun loadTinyAndCheck(ctx: Context, only: Backend? = null) {
        val app = ctx.applicationContext
        if (only != null) {
            // Force one back end to prove the model can be swapped behind the seam.
            if (only != Backend.CPU) acceleratorsNote?.let { error(it) }
            seam.close()
            seam = InferenceSeam(
                listOf(
                    when (only) {
                        Backend.QNN_NPU -> QnnEngine(app)
                        Backend.GPU -> GpuEngine(app)
                        Backend.CPU -> CpuEngine(app)
                    },
                ),
            )
        } else {
            seam.close()
            seam = InferenceSeam(defaultEngines(app))
        }
        val r = seam.load(tiny)
        val x = FloatArray(16) { (it - 8) / 8f }
        val got = seam.run(x)
        val cpu = CpuEngine(ctx.applicationContext).also { it.load(tiny) }
        val want = try { cpu.run(x) } finally { cpu.close() }
        val diff = got.indices.maxOf { kotlin.math.abs(got[it] - want[it]) }
        lastCheck = "ran on ${r.actual.label}, max |diff| vs CPU = %.5f".format(diff)
    }
}
