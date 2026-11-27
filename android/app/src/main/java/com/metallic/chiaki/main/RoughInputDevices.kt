// SPDX-License-Identifier: LicenseRef-AGPL-3.0-only-OpenSSL
package com.metallic.chiaki.main

import android.content.Context
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.widget.ScrollView
import android.widget.TextView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.metallic.chiaki.R
import com.metallic.chiaki.common.ControllerProfiles
import com.metallic.chiaki.settings.showControllerTest

/** Read-only Android capabilities. No model-specific mapping or authentication data. */
fun showInputDevices(context: Context)
{
    val devices = InputDevice.getDeviceIds().toList().mapNotNull { InputDevice.getDevice(it) }
        .filter { !it.isVirtual && (it.supportsSource(InputDevice.SOURCE_GAMEPAD)
            || it.supportsSource(InputDevice.SOURCE_JOYSTICK)) }
    if(devices.isEmpty()) {
        MaterialAlertDialogBuilder(context).setTitle(R.string.rough_devices)
            .setMessage(R.string.rough_no_devices).setPositiveButton(android.R.string.ok, null).show()
        return
    }
    MaterialAlertDialogBuilder(context).setTitle(R.string.rough_devices)
        .setItems(devices.map { "${it.name} [id=${it.id}, VID=${it.vendorId}, PID=${it.productId}]" }.toTypedArray()) { _, index ->
            val device = devices[index]
            val codes = intArrayOf(KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_B,
                KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_BUTTON_Y, KeyEvent.KEYCODE_BUTTON_L1,
                KeyEvent.KEYCODE_BUTTON_R1, KeyEvent.KEYCODE_BUTTON_L2, KeyEvent.KEYCODE_BUTTON_R2,
                KeyEvent.KEYCODE_BUTTON_THUMBL, KeyEvent.KEYCODE_BUTTON_THUMBR,
                KeyEvent.KEYCODE_BUTTON_START, KeyEvent.KEYCODE_BUTTON_SELECT, KeyEvent.KEYCODE_BUTTON_MODE,
                KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN,
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT)
            val supported = device.hasKeys(*codes)
            val text = buildString {
                appendLine(context.getString(R.string.rough_device_note))
                appendLine("\n${device.name}\nid=${device.id} VID=${device.vendorId} PID=${device.productId}")
                appendLine("장치 식별자: ${device.descriptor}")
                appendLine("입력 소스: 0x${device.sources.toString(16)} · ${if(device.isExternal) "외부 장치" else "내장 장치"}")
                appendLine("게임패드 감지: ${if(ControllerProfiles.isGameController(device)) "인식됨" else "미인식"}")
                val motors = if(android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S)
                    device.vibratorManager.vibratorIds.size
                else @Suppress("DEPRECATION") if(device.vibrator.hasVibrator()) 1 else 0
                val deviceMotor = com.metallic.chiaki.stream.ControllerRumble(context).deviceHasVibrator()
                val fallbackOn = com.metallic.chiaki.common.Preferences(context).rumbleDeviceFallback
                appendLine("진동 모터(Android 노출): ${motors}개")
                appendLine("기기 자체 진동 모터: ${if(deviceMotor) "있음" else "없음"} · 기기 모터 사용 설정: ${if(fallbackOn) "켜짐" else "꺼짐"}")
                appendLine("진동 경로 예측: " + when {
                    motors > 0 -> "컨트롤러 모터"
                    deviceMotor && fallbackOn -> "기기 모터로 대체"
                    else -> "진동 없음"
                })
                appendLine("\n아날로그 축 (최소 / 최대 / 중립 범위 / 오차)")
                device.motionRanges.forEach { range ->
                    appendLine("${MotionEvent.axisToString(range.axis)} [0x${range.source.toString(16)}]: ${range.min} / ${range.max} / ${range.flat} / ${range.fuzz}")
                }
                appendLine("\n버튼 지원 정보")
                codes.forEachIndexed { i, code -> appendLine("${KeyEvent.keyCodeToString(code)}: ${if(supported[i]) "지원" else "미지원"}") }
            }
            val content = TextView(context).apply { this.text = text; setPadding(24, 16, 24, 16); textSize = 13f }
            MaterialAlertDialogBuilder(context).setTitle(device.name)
                .setView(ScrollView(context).apply { addView(content) })
                .setNeutralButton(R.string.rough_device_test) { _, _ -> showControllerTest(context, device.descriptor, device.name) }
                .setNegativeButton("기록 내보내기") { _, _ ->
                    val version = try { context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "" } catch(e: Exception) { "" }
                    DeviceSnapshot.share(context, version)
                }
                .setPositiveButton(android.R.string.ok, null).show()
        }.setNegativeButton(android.R.string.cancel, null).show()
}
