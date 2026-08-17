package off.kys.screengrip.domain.model

data class ScreenConfig(
    val keepScreenOn: Boolean = false,
    val blockTouch: Boolean = false,
    val brightnessOverrideEnabled: Boolean = false,
    val brightnessLevel: Float = 0.5f,
    val alwaysUseSavedConfig: Boolean = false,
    val hasSavedConfig: Boolean = false
)
