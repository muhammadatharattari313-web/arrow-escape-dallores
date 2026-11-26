package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.ui.theme.NavyBoard
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.TextMuted
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun AdMobBannerSlot(
    modifier: Modifier = Modifier
) {
    val bannerUnitId = stringResource(id = R.string.admob_banner_unit_id)
    val isPreview = LocalInspectionMode.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp.coerceAtLeast(320)
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .testTag("admob_banner_slot")
            .clip(shape)
            .background(NavyBoard)
            .border(1.dp, NavyBorder.copy(alpha = 0.55f), shape)
            .padding(vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isPreview) {
            Text(
                text = "Ad Banner Space",
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )
        } else {
            AndroidView(
                modifier = Modifier.fillMaxWidth(),
                factory = { ctx ->
                    AdView(ctx).apply {
                        adUnitId = bannerUnitId
                        val adaptiveSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                            ctx,
                            (screenWidthDp - 28).coerceAtLeast(300)
                        )
                        setAdSize(adaptiveSize)
                        try {
                            loadAd(AdRequest.Builder().build())
                        } catch (_: Throwable) {
                            // Keep reserved slot stable if Play Services is unavailable
                        }
                    }
                }
            )
        }
    }
}
