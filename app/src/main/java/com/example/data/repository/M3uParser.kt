package com.example.data.repository

import com.example.data.model.StreamChannel

object M3uParser {
  private val groupTitleRegex = Regex("""group-title="([^"]*)"""")
  private val tvgLogoRegex = Regex("""tvg-logo="([^"]*)"""")

  fun parse(content: String, markAsLiveCatalog: Boolean = false): List<StreamChannel> {
    val lines = content.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
    val channels = mutableListOf<StreamChannel>()
    var pendingName: String? = null
    var pendingGroup = "عام"
    var pendingLogo: String? = null
    var syntheticId = 1_000_000L

    for (line in lines) {
      if (line.startsWith("#EXTINF", ignoreCase = true)) {
        pendingGroup = groupTitleRegex.find(line)?.groupValues?.getOrNull(1)?.takeIf { it.isNotBlank() } ?: "عام"
        pendingLogo =
          tvgLogoRegex.find(line)?.groupValues?.getOrNull(1)?.takeIf {
            it.startsWith("https://", ignoreCase = true)
          }
        pendingName = line.substringAfterLast(",", "").trim().ifBlank { "قناة مباشرة" }
      } else if (!line.startsWith("#") && line.startsWith("https://", ignoreCase = true)) {
        val name = pendingName ?: "بث مباشر"
        channels.add(
          StreamChannel(
            id = if (markAsLiveCatalog) syntheticId++ else 0L,
            name = cleanChannelName(name),
            streamUrl = line,
            category = pendingGroup,
            logoUrl = pendingLogo,
            isFavorite = false,
            isDemo = false,
            isLiveCatalog = markAsLiveCatalog,
          )
        )
        pendingName = null
        pendingGroup = "عام"
        pendingLogo = null
      }
    }
    return channels.distinctBy { it.streamUrl }
  }

  private fun cleanChannelName(raw: String): String =
    raw.replace(Regex("""\s*\(\d+p\)|\s*\[[^\]]*]"""), "").trim().ifBlank { raw }
}
