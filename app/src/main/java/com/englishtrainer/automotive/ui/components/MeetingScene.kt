package com.englishtrainer.automotive.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.englishtrainer.automotive.R
import com.englishtrainer.automotive.domain.model.Lane

data class MeetingPicture(
    @DrawableRes val image: Int,
    val title: String
)

fun meetingPicture(lane: Lane, drillId: String? = null): MeetingPicture {
    if (drillId == "drill_01") {
        return MeetingPicture(R.drawable.scene_branch, "海外支社の進捗会議")
    }
    return when (lane) {
        Lane.VENDOR_SPEC -> MeetingPicture(R.drawable.scene_vendor, "ベンダー会社との会議")
        Lane.TECHNICAL_MEETING -> MeetingPicture(R.drawable.scene_tech, "技術リサーチの会議")
        Lane.OEM_CUSTOMER -> MeetingPicture(R.drawable.scene_oem, "OEM・客先との会議")
        Lane.STANDARDIZATION -> MeetingPicture(R.drawable.scene_std, "標準化団体の会議")
        Lane.CONFERENCE -> MeetingPicture(R.drawable.scene_conf, "学会・カンファレンス")
        Lane.WORKPLACE_DAILY -> MeetingPicture(R.drawable.scene_tech, "職場の仲間との会話")
        Lane.OVERSEAS_LIFE -> MeetingPicture(R.drawable.scene_branch, "海外の日常生活")
        Lane.PRIVATE -> MeetingPicture(R.drawable.scene_wait, "趣味・プライベート")
    }
}

@Composable
fun MeetingScene(
    picture: MeetingPicture,
    modifier: Modifier = Modifier,
    imageHeight: Dp = 168.dp
) {
    Column(modifier) {
        Image(
            painter = painterResource(picture.image),
            contentDescription = picture.title,
            modifier = Modifier
                .fillMaxWidth()
                .height(imageHeight)
                .clip(RoundedCornerShape(28.dp)),
            contentScale = ContentScale.Crop
        )
        Text(
            picture.title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
