package com.divinelink.core.model.jellyseerr.issue

import com.divinelink.core.model.resources.Res
import com.divinelink.core.model.resources.audio
import com.divinelink.core.model.resources.other
import com.divinelink.core.model.resources.subtitle
import com.divinelink.core.model.resources.video
import org.jetbrains.compose.resources.StringResource

enum class SeerrIssueType(val type: Int, val label: StringResource) {
  Video(1, Res.string.video),
  Audio(2, Res.string.audio),
  Subtitle(3, Res.string.subtitle),
  Other(4, Res.string.other),
}
