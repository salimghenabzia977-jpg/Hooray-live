package com.example.data.repository

import com.example.data.local.FavoriteMatchDao
import com.example.data.local.FavoriteMatchEntity
import com.example.data.local.StreamChannelDao
import com.example.data.local.StreamChannelEntity
import com.example.data.model.MatchDetail
import com.example.data.model.MatchStatus
import com.example.data.model.MatchSummary
import com.example.data.model.StreamChannel
import com.example.data.model.SupportedLeagues
import com.example.data.remote.EspnApiService
import com.example.data.remote.EspnJsonParser
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

class MatchesRepository(
  private val api: EspnApiService,
  private val okHttpClient: OkHttpClient,
  private val favoriteDao: FavoriteMatchDao,
  private val channelDao: StreamChannelDao,
) {

  val favoriteIdsFlow: Flow<Set<String>> = favoriteDao.observeIds().map { it.toSet() }

  val favoriteMatchesFlow: Flow<List<MatchSummary>> =
    favoriteDao.observeAll().map { entities ->
      entities.map { entity ->
        MatchSummary(
          eventId = entity.eventId,
          leagueSlug = entity.leagueSlug,
          leagueNameAr = entity.leagueNameAr,
          homeTeam = entity.homeTeam,
          awayTeam = entity.awayTeam,
          homeScore = entity.homeScore,
          awayScore = entity.awayScore,
          homeLogoUrl = entity.homeLogoUrl,
          awayLogoUrl = entity.awayLogoUrl,
          status = runCatching { MatchStatus.valueOf(entity.statusName) }.getOrDefault(MatchStatus.UPCOMING),
          clockDisplay = entity.clockDisplay,
          kickoffIso = entity.kickoffIso,
          kickoffTimeDisplay = entity.kickoffTimeDisplay,
          venueName = null,
          broadcastLabel = null,
          isFavorite = true,
        )
      }
    }

  val channelsFlow: Flow<List<StreamChannel>> =
    channelDao.observeAll().map { list -> list.map { it.toDomain() } }

  val favoriteChannelsFlow: Flow<List<StreamChannel>> =
    channelDao.observeFavorites().map { list -> list.map { it.toDomain() } }

  suspend fun ensureDemoStreamsSeeded() = withContext(Dispatchers.IO) {
    if (channelDao.count() == 0) {
      channelDao.insertAll(
        listOf(
          StreamChannelEntity(
            name = "قناة اختبار البث التكيفي 1 (HLS)",
            streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            category = "اختبار المشغل",
            isFavorite = false,
            isDemo = true,
          ),
          StreamChannelEntity(
            name = "قناة اختبار البث التكيفي 2 (fMP4)",
            streamUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
            category = "اختبار المشغل",
            isFavorite = false,
            isDemo = true,
          ),
        )
      )
    }
  }

  suspend fun fetchMatches(leagueSlug: String, dateOffsetDays: Int): Result<List<MatchSummary>> =
    withContext(Dispatchers.IO) {
      runCatching {
        val dateParam = formatDateOffset(dateOffsetDays)
        val targets =
          if (leagueSlug == SupportedLeagues.ALL.slug) {
            SupportedLeagues.leagues.map { it.slug }
          } else {
            listOf(leagueSlug)
          }

        val outcomes = coroutineScope {
          targets
            .map { slug ->
              async {
                runCatching {
                  val body = api.getScoreboard(slug, dateParam)
                  body.use { EspnJsonParser.parseScoreboard(it.string(), slug) }
                }
              }
            }
            .awaitAll()
        }

        if (outcomes.all { it.isFailure }) {
          throw outcomes.firstNotNullOfOrNull { it.exceptionOrNull() }
            ?: IllegalStateException("تعذر الاتصال بخادم النتائج")
        }

        val fetched = outcomes.flatMap { it.getOrDefault(emptyList()) }

        fetched.sortedWith(
          compareBy<MatchSummary> {
            when (it.status) {
              MatchStatus.LIVE, MatchStatus.HALFTIME -> 0
              MatchStatus.UPCOMING -> 1
              MatchStatus.FINISHED -> 2
              MatchStatus.POSTPONED -> 3
            }
          }.thenBy { it.kickoffIso }
        )
      }
    }

  suspend fun fetchMatchDetail(leagueSlug: String, eventId: String): Result<MatchDetail> =
    withContext(Dispatchers.IO) {
      runCatching {
        val body = api.getMatchSummary(leagueSlug, eventId)
        val raw = body.use { it.string() }
        EspnJsonParser.parseSummary(raw, leagueSlug, eventId)
          ?: throw IllegalStateException("تعذر قراءة تفاصيل المباراة")
      }
    }

  suspend fun toggleFavoriteMatch(match: MatchSummary, currentlyFavorite: Boolean) =
    withContext(Dispatchers.IO) {
      if (currentlyFavorite) {
        favoriteDao.deleteById(match.eventId)
      } else {
        favoriteDao.upsert(
          FavoriteMatchEntity(
            eventId = match.eventId,
            leagueSlug = match.leagueSlug,
            leagueNameAr = match.leagueNameAr,
            homeTeam = match.homeTeam,
            awayTeam = match.awayTeam,
            homeScore = match.homeScore,
            awayScore = match.awayScore,
            homeLogoUrl = match.homeLogoUrl,
            awayLogoUrl = match.awayLogoUrl,
            statusName = match.status.name,
            clockDisplay = match.clockDisplay,
            kickoffIso = match.kickoffIso,
            kickoffTimeDisplay = match.kickoffTimeDisplay,
          )
        )
      }
    }

  suspend fun addChannel(name: String, url: String, category: String): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        require(url.startsWith("https://", ignoreCase = true)) { "الرابط يجب أن يبدأ بـ https://" }
        channelDao.insert(
          StreamChannelEntity(
            name = name.trim().ifBlank { "قناة مخصصة" },
            streamUrl = url.trim(),
            category = category.trim().ifBlank { "رياضة" },
            isFavorite = false,
            isDemo = false,
          )
        )
        Unit
      }
    }

  suspend fun importM3uFromUrl(m3uUrl: String): Result<Int> =
    withContext(Dispatchers.IO) {
      runCatching {
        require(m3uUrl.startsWith("https://", ignoreCase = true)) { "رابط القائمة يجب أن يبدأ بـ https://" }
        val request = Request.Builder().url(m3uUrl.trim()).build()
        val content =
          okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("فشل تحميل القائمة (${response.code})")
            response.body?.string().orEmpty()
          }
        val parsed = M3uParser.parse(content)
        if (parsed.isEmpty()) error("لم يتم العثور على روابط HTTPS صالحة في القائمة")
        channelDao.insertAll(
          parsed.take(100).map {
            StreamChannelEntity(
              name = it.name,
              streamUrl = it.streamUrl,
              category = it.category,
              isFavorite = false,
              isDemo = false,
            )
          }
        )
        parsed.take(100).size
      }
    }

  suspend fun fetchPublicLiveChannels(playlistUrl: String, categoryLabel: String): Result<List<StreamChannel>> =
    withContext(Dispatchers.IO) {
      runCatching {
        val request = Request.Builder().url(playlistUrl).build()
        val content =
          okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("فشل تحميل القنوات (${response.code})")
            response.body?.string().orEmpty()
          }
        val parsed =
          M3uParser.parse(content, markAsLiveCatalog = true)
            .map { ch ->
              ch.copy(
                category = categoryLabel,
              )
            }
            .sortedWith(
              compareByDescending<StreamChannel> { !it.logoUrl.isNullOrBlank() }
                .thenBy { it.name.lowercase() }
            )
            .take(120)
        if (parsed.isEmpty()) error("لا توجد قنوات متاحة حالياً")
        parsed
      }
    }

  suspend fun toggleChannelFavorite(channel: StreamChannel) = withContext(Dispatchers.IO) {
    if (channel.isLiveCatalog) {
      val existing = channelDao.findByUrl(channel.streamUrl)
      if (existing != null) {
        if (existing.isFavorite) {
          channelDao.deleteByUrl(channel.streamUrl)
        } else {
          channelDao.setFavorite(existing.id, true)
        }
      } else {
        channelDao.insert(
          StreamChannelEntity(
            name = channel.name,
            streamUrl = channel.streamUrl,
            category = channel.category,
            isFavorite = true,
            isDemo = false,
          )
        )
      }
    } else {
      channelDao.setFavorite(channel.id, !channel.isFavorite)
    }
  }

  suspend fun deleteChannel(id: Long) = withContext(Dispatchers.IO) {
    channelDao.deleteById(id)
  }

  private fun formatDateOffset(offsetDays: Int): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, offsetDays)
    val sdf = SimpleDateFormat("yyyyMMdd", Locale.US)
    return sdf.format(cal.time)
  }

  private fun StreamChannelEntity.toDomain() =
    StreamChannel(
      id = id,
      name = name,
      streamUrl = streamUrl,
      category = category,
      isFavorite = isFavorite,
      isDemo = isDemo,
      createdAtMillis = createdAtMillis,
    )
}
