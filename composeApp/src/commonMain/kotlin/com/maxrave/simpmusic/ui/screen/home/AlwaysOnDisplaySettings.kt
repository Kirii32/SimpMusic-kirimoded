package com.maxrave.simpmusic.ui.screen.home

import androidx.compose.runtime.Composable
import com.maxrave.simpmusic.extension.AodSettings
import com.maxrave.simpmusic.extension.rememberAodConfig
import com.maxrave.simpmusic.ui.component.SettingGroup
import com.maxrave.simpmusic.ui.component.SettingItem
import com.maxrave.simpmusic.viewModel.SettingAlertState
import com.maxrave.simpmusic.viewModel.SettingsViewModel
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.cancel
import simpmusic.composeapp.generated.resources.change

@Composable
fun AlwaysOnDisplaySettingGroup(viewModel: SettingsViewModel) {
    val aod = rememberAodConfig()
    val timeoutOptions = listOf(10, 15, 30, 60, 120)
    val brightnessOptions = listOf(1, 3, 5, 10, 20, 30)
    val timeoutLabel: (Int) -> String = { if (it < 60) "$it giây" else "${it / 60} phút" }
    val brightnessLabel: (Int) -> String = { "$it%" }
    val brightnessPercent = (aod.brightness * 100 + 0.5f).toInt()

    SettingGroup(title = "Always on display") {
        SettingItem(
            title = "Bật Always on display",
            subtitle =
                "Khi đứng yên ở màn hình lời bài hát, màn hình chuyển sang nền đen, giảm sáng " +
                    "và chỉ giữ tên bài, lời, thanh tiến trình, giống chế độ Always on display " +
                    "của điện thoại. Nội dung tự dịch chuyển nhẹ để tránh ám màn.",
            smallSubtitle = true,
            switch = (aod.enabled to { value -> AodSettings.update { it.copy(enabled = value) } }),
        )
        SettingItem(
            title = "Thời gian chờ",
            subtitle =
                "Hiện tại: ${timeoutLabel(aod.timeoutSec)}. Khoảng thời gian không chạm " +
                    "màn hình trước khi Always on display bật.",
            smallSubtitle = true,
            isEnable = aod.enabled,
            onClick = {
                viewModel.setAlertData(
                    SettingAlertState(
                        title = "Thời gian chờ",
                        selectOne =
                            SettingAlertState.SelectData(
                                listSelect = timeoutOptions.map { (it == aod.timeoutSec) to timeoutLabel(it) },
                            ),
                        confirm =
                            runBlocking { getString(Res.string.change) } to { state ->
                                val picked = state.selectOne?.getSelected()
                                timeoutOptions.firstOrNull { timeoutLabel(it) == picked }?.let { sec ->
                                    AodSettings.update { it.copy(timeoutSec = sec) }
                                }
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
        SettingItem(
            title = "Độ sáng khi Always on display",
            subtitle =
                "Hiện tại: ${brightnessLabel(brightnessPercent)}. Độ sáng màn hình lúc Always on " +
                    "display hoạt động. Thấp hơn thì tiết kiệm pin và đỡ chói hơn.",
            smallSubtitle = true,
            isEnable = aod.enabled,
            onClick = {
                viewModel.setAlertData(
                    SettingAlertState(
                        title = "Độ sáng khi Always on display",
                        selectOne =
                            SettingAlertState.SelectData(
                                listSelect = brightnessOptions.map { (it == brightnessPercent) to brightnessLabel(it) },
                            ),
                        confirm =
                            runBlocking { getString(Res.string.change) } to { state ->
                                val picked = state.selectOne?.getSelected()
                                brightnessOptions.firstOrNull { brightnessLabel(it) == picked }?.let { percent ->
                                    AodSettings.update { it.copy(brightness = percent / 100f) }
                                }
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
        SettingItem(
            title = "Luôn hiện nút phát nhạc",
            subtitle =
                "Giữ các nút phát/tạm dừng, bài trước, bài sau ở màn hình lời bài hát để chuyển " +
                    "bài nhanh, không phải chạm màn hình để gọi chúng lên. Khi Always on display " +
                    "đang bật, các nút và thanh tiến trình vẫn dùng được mà không tắt chế độ này.",
            smallSubtitle = true,
            switch = (aod.alwaysShowControls to { value -> AodSettings.update { it.copy(alwaysShowControls = value) } }),
        )
    }
}
