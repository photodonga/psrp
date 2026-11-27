// SPDX-License-Identifier: LicenseRef-AGPL-3.0-only-OpenSSL
package com.metallic.chiaki.main

import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import com.metallic.chiaki.common.ControllerProfiles
import com.metallic.chiaki.common.Preferences
import com.metallic.chiaki.stream.ControllerRumble
import org.json.JSONArray
import org.json.JSONObject

/**
 * Read-only record of what Android reports for the connected game controllers, for compatibility notes.
 * It holds no account data and no device descriptor/serial. It is only shared when the user chooses to.
 * Reported capabilities are not proof that the events arrive during play.
 */
object DeviceSnapshot
{
	private val keyCodes = intArrayOf(KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_B,
		KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_BUTTON_Y, KeyEvent.KEYCODE_BUTTON_L1,
		KeyEvent.KEYCODE_BUTTON_R1, KeyEvent.KEYCODE_BUTTON_L2, KeyEvent.KEYCODE_BUTTON_R2,
		KeyEvent.KEYCODE_BUTTON_THUMBL, KeyEvent.KEYCODE_BUTTON_THUMBR,
		KeyEvent.KEYCODE_BUTTON_START, KeyEvent.KEYCODE_BUTTON_SELECT, KeyEvent.KEYCODE_BUTTON_MODE,
		KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT)

	fun controllers(): List<InputDevice> =
		InputDevice.getDeviceIds().toList().mapNotNull { InputDevice.getDevice(it) }
			.filter { !it.isVirtual && (it.supportsSource(InputDevice.SOURCE_GAMEPAD) || it.supportsSource(InputDevice.SOURCE_JOYSTICK)) }

	fun motorCount(device: InputDevice) =
		if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) device.vibratorManager.vibratorIds.size
		else @Suppress("DEPRECATION") if(device.vibrator.hasVibrator()) 1 else 0

	fun build(context: Context, appVersion: String): JSONObject
	{
		val deviceMotor = ControllerRumble(context).deviceHasVibrator()
		val root = JSONObject()
		root.put("schema", "psrp-device-snapshot-1")
		root.put("note", "Capabilities as reported by Android. Not proof that events arrive during play. Unverified devices are NOT supported-complete.")
		root.put("app", JSONObject().put("version", appVersion).put("package", context.packageName))
		root.put("host", JSONObject().put("manufacturer", Build.MANUFACTURER).put("model", Build.MODEL)
			.put("device", Build.DEVICE).put("android", Build.VERSION.RELEASE).put("sdk", Build.VERSION.SDK_INT))
		root.put("deviceVibrationMotor", deviceMotor)
		root.put("rumbleDeviceFallbackSetting", Preferences(context).rumbleDeviceFallback)
		val list = JSONArray()
		for(device in controllers())
		{
			val o = JSONObject()
			o.put("name", device.name)
			o.put("vendorId", String.format("0x%04x", device.vendorId))
			o.put("productId", String.format("0x%04x", device.productId))
			o.put("sources", "0x" + device.sources.toString(16))
			o.put("reportedExternal", device.isExternal)
			o.put("controllerNumber", device.controllerNumber)
			o.put("recognizedAsGameController", ControllerProfiles.isGameController(device))
			val motors = motorCount(device)
			o.put("vibrationMotorsExposed", motors)
			o.put("rumbleRoute", when { motors > 0 -> "controller"; deviceMotor -> "device-motor-if-enabled"; else -> "none" })
			val axes = JSONArray()
			device.motionRanges.forEach { r ->
				axes.put(JSONObject().put("axis", MotionEvent.axisToString(r.axis)).put("source", "0x" + r.source.toString(16))
					.put("min", r.min.toDouble()).put("max", r.max.toDouble()).put("flat", r.flat.toDouble()).put("fuzz", r.fuzz.toDouble()))
			}
			o.put("axes", axes)
			val supported = device.hasKeys(*keyCodes)
			val keys = JSONObject()
			keyCodes.forEachIndexed { i, code -> keys.put(KeyEvent.keyCodeToString(code), supported[i]) }
			o.put("keys", keys)
			list.put(o)
		}
		root.put("controllers", list)
		return root
	}

	fun share(context: Context, appVersion: String)
	{
		val intent = Intent(Intent.ACTION_SEND).apply {
			type = "text/plain"
			putExtra(Intent.EXTRA_SUBJECT, "PSRP device snapshot")
			putExtra(Intent.EXTRA_TEXT, build(context, appVersion).toString(2))
		}
		context.startActivity(Intent.createChooser(intent, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
	}
}
