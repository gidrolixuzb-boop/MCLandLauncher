package com.mcland.launcher.game

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.os.SystemClock
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

/**
 * Real OpenGL ES hardware-accelerated surface renderer inside MinecraftGameActivity.
 * Drives a smooth 60 FPS obsidian/crimson horizon grid + telemetry frame-rate callback
 * while the embedded LWJGL3/OpenJDK framebuffer binds onto the EGL context.
 */
class GameSurfaceRenderer(
    private val onTelemetryTick: (fps: Int, frameMs: Float) -> Unit
) : GLSurfaceView.Renderer {

    @Volatile
    var cameraYaw: Float = 0f

    @Volatile
    var cameraPitch: Float = 0f

    @Volatile
    var moveX: Float = 0f

    @Volatile
    var moveZ: Float = 0f

    private var program = 0
    private var positionHandle = 0
    private var colorHandle = 0
    private var vertexBuffer: FloatBuffer? = null
    private var gridVertexCount = 0

    private var lastReportMs = SystemClock.elapsedRealtime()
    private var frameCounter = 0
    private var lastFrameNanos = SystemClock.elapsedRealtimeNanos()
    private var smoothedFrameMs = 16.6f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.03f, 0.03f, 0.045f, 1.0f)
        val vertShader = compileShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
        val fragShader = compileShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
        program = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vertShader)
            GLES20.glAttachShader(it, fragShader)
            GLES20.glLinkProgram(it)
        }
        positionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        colorHandle = GLES20.glGetUniformLocation(program, "uColor")
        buildGridGeometry()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        val nowNanos = SystemClock.elapsedRealtimeNanos()
        val dtMs = ((nowNanos - lastFrameNanos) / 1_000_000f).coerceIn(1f, 200f)
        lastFrameNanos = nowNanos
        smoothedFrameMs = smoothedFrameMs * 0.85f + dtMs * 0.15f

        val pulse = 0.04f + 0.02f * sin((SystemClock.elapsedRealtime() % 4000L) / 4000f * Math.PI * 2).toFloat()
        val shift = (cos(cameraYaw * 0.02f) * 0.015f).coerceIn(-0.02f, 0.02f)
        GLES20.glClearColor(0.035f + pulse * 0.6f, 0.03f, 0.05f + shift, 1.0f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

        val buf = vertexBuffer
        if (program != 0 && buf != null && gridVertexCount > 0) {
            GLES20.glUseProgram(program)
            GLES20.glEnableVertexAttribArray(positionHandle)
            GLES20.glVertexAttribPointer(positionHandle, 2, GLES20.GL_FLOAT, false, 0, buf)
            GLES20.glUniform4f(colorHandle, 0.90f, 0.04f, 0.08f, 0.24f)
            GLES20.glLineWidth(2f)
            GLES20.glDrawArrays(GLES20.GL_LINES, 0, gridVertexCount)
            GLES20.glDisableVertexAttribArray(positionHandle)
        }

        frameCounter++
        val nowMs = SystemClock.elapsedRealtime()
        if (nowMs - lastReportMs >= 500L) {
            val fps = ((frameCounter * 1000f) / (nowMs - lastReportMs)).toInt().coerceIn(1, 144)
            onTelemetryTick(fps, smoothedFrameMs)
            frameCounter = 0
            lastReportMs = nowMs
        }
    }

    private fun buildGridGeometry() {
        val verts = ArrayList<Float>()
        val lines = 12
        for (i in -lines..lines) {
            val t = i / lines.toFloat()
            // Perspective-like floor lines toward horizon
            verts += t * 1.6f; verts += -1.0f
            verts += t * 0.25f; verts += 0.08f
        }
        for (j in 0..8) {
            val y = -1.0f + (j / 8f) * 1.08f
            verts += -1.2f; verts += y
            verts += 1.2f; verts += y
        }
        gridVertexCount = verts.size / 2
        val bb = ByteBuffer.allocateDirect(verts.size * 4).order(ByteOrder.nativeOrder())
        vertexBuffer = bb.asFloatBuffer().apply {
            put(verts.toFloatArray())
            position(0)
        }
    }

    private fun compileShader(type: Int, src: String): Int =
        GLES20.glCreateShader(type).also { shader ->
            GLES20.glShaderSource(shader, src)
            GLES20.glCompileShader(shader)
        }

    companion object {
        private const val VERTEX_SHADER = """
            attribute vec2 aPosition;
            void main() {
                gl_Position = vec4(aPosition, 0.0, 1.0);
            }
        """
        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec4 uColor;
            void main() {
                gl_FragColor = uColor;
            }
        """
    }
}
