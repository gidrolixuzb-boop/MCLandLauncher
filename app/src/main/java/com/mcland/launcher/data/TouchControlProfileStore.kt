package com.mcland.launcher.data

import android.content.Context
import android.view.KeyEvent
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class TouchControlProfileStore(context: Context) {
    private val file = File(context.filesDir, "touch_profiles.json")

    fun defaultPvpClaw(): TouchControlProfile = TouchControlProfile(
        name = "PvP Claw",
        snapToGrid = true,
        hideWhenMouseActive = true,
        buttons = listOf(
            TouchButtonConfig("dpad", "MOVE", TouchControlType.DPAD_MOVE, 0.14f, 0.72f, 136f, 0.78f, false, KeyEvent.KEYCODE_W),
            TouchButtonConfig("atk", "ATK", TouchControlType.ATTACK, 0.80f, 0.68f, 68f, 0.90f, true, KeyEvent.KEYCODE_BUTTON_R1),
            TouchButtonConfig("use", "USE", TouchControlType.USE, 0.91f, 0.56f, 58f, 0.82f, false, KeyEvent.KEYCODE_BUTTON_L1),
            TouchButtonConfig("jmp", "JMP", TouchControlType.JUMP, 0.91f, 0.73f, 58f, 0.85f, false, KeyEvent.KEYCODE_SPACE),
            TouchButtonConfig("snk", "SNK", TouchControlType.SNEAK, 0.87f, 0.88f, 52f, 0.78f, false, KeyEvent.KEYCODE_SHIFT_LEFT),
            TouchButtonConfig("inv", "INV", TouchControlType.INVENTORY, 0.82f, 0.49f, 46f, 0.75f, false, KeyEvent.KEYCODE_E),
            TouchButtonConfig("drp", "DRP", TouchControlType.DROP, 0.71f, 0.76f, 46f, 0.72f, false, KeyEvent.KEYCODE_Q),
            TouchButtonConfig("spr", "SPR", TouchControlType.SPRINT, 0.08f, 0.44f, 48f, 0.75f, true, KeyEvent.KEYCODE_CTRL_LEFT),
            TouchButtonConfig("f3", "F3", TouchControlType.DEBUG_F3, 0.50f, 0.08f, 42f, 0.70f, false, KeyEvent.KEYCODE_F3),
            TouchButtonConfig("chat", "CHAT", TouchControlType.CHAT, 0.42f, 0.08f, 44f, 0.70f, false, KeyEvent.KEYCODE_T)
        )
    )

    fun defaultStandard(): TouchControlProfile = defaultPvpClaw().copy(
        name = "Standard",
        buttons = defaultPvpClaw().buttons.map { btn ->
            when (btn.id) {
                "atk" -> btn.copy(xFraction = 0.84f, yFraction = 0.62f, sizeDp = 62f)
                "use" -> btn.copy(xFraction = 0.92f, yFraction = 0.50f, sizeDp = 54f)
                "jmp" -> btn.copy(xFraction = 0.90f, yFraction = 0.78f, sizeDp = 60f)
                else -> btn
            }
        }
    )

    fun loadProfile(profileName: String): TouchControlProfile {
        if (!file.exists()) {
            return if (profileName == "Standard") defaultStandard() else defaultPvpClaw()
        }
        return runCatching {
            val root = JSONObject(file.readText())
            val obj = root.optJSONObject(profileName)
                ?: return if (profileName == "Standard") defaultStandard() else defaultPvpClaw()
            val arr = obj.getJSONArray("buttons")
            val buttons = buildList {
                for (i in 0 until arr.length()) {
                    val b = arr.getJSONObject(i)
                    add(
                        TouchButtonConfig(
                            id = b.getString("id"),
                            label = b.getString("label"),
                            type = TouchControlType.valueOf(b.getString("type")),
                            xFraction = b.getDouble("x").toFloat(),
                            yFraction = b.getDouble("y").toFloat(),
                            sizeDp = b.getDouble("size").toFloat(),
                            opacity = b.getDouble("opacity").toFloat(),
                            accentCrimson = b.optBoolean("accent", false),
                            keyCode = b.optInt("keyCode", 0)
                        )
                    )
                }
            }
            TouchControlProfile(
                name = profileName,
                buttons = buttons,
                snapToGrid = obj.optBoolean("snapToGrid", true),
                hideWhenMouseActive = obj.optBoolean("hideWhenMouseActive", true)
            )
        }.getOrElse {
            if (profileName == "Standard") defaultStandard() else defaultPvpClaw()
        }
    }

    fun saveProfile(profile: TouchControlProfile) {
        val root = if (file.exists()) {
            runCatching { JSONObject(file.readText()) }.getOrDefault(JSONObject())
        } else {
            JSONObject()
        }
        val arr = JSONArray()
        profile.buttons.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("label", b.label)
                    put("type", b.type.name)
                    put("x", b.xFraction.toDouble())
                    put("y", b.yFraction.toDouble())
                    put("size", b.sizeDp.toDouble())
                    put("opacity", b.opacity.toDouble())
                    put("accent", b.accentCrimson)
                    put("keyCode", b.keyCode)
                }
            )
        }
        root.put(
            profile.name,
            JSONObject().apply {
                put("snapToGrid", profile.snapToGrid)
                put("hideWhenMouseActive", profile.hideWhenMouseActive)
                put("buttons", arr)
            }
        )
        file.writeText(root.toString(2))
    }
}
