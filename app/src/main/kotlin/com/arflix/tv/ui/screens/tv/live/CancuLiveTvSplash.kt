package com.arflix.tv.ui.screens.tv.live

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arflix.tv.R
import com.arflix.tv.data.model.IptvNowNext

private data class LiveSplashShelf(
    val title: String,
    val accent: Color,
    val channels: List<EnrichedChannel>,
)

private val SportsKeywords = listOf(
    "sport", "espn", "tsn", "sportsnet", "fox sports", "bein", "nba", "nfl", "nhl", "mlb",
    "ufc", "wwe", "soccer", "futbol", "fútbol", "golf", "tennis", "sky sports", "dazn",
)
private val NewsKeywords = listOf(
    "news", "cnn", "bbc", "cbc", "ctv", "global news", "cp24", "msnbc", "fox news",
    "cnbc", "bloomberg", "noticias", "telemundo", "univision", "sky news",
)
private val MoviesKeywords = listOf(
    "movie", "cinema", "cine", "hbo", "showtime", "starz", "film", "tnt", "tbs",
    "fx", "amc", "entertainment", "hallmark", "lifetime", "usa", "comedy",
)

private fun EnrichedChannel.matchesKeywords(keywords: List<String>): Boolean {
    val group = source.group.lowercase()
    val name = name.lowercase()
    return keywords.any { kw -> kw in group || kw in name }
}

private fun buildSplashShelves(
    channels: List<EnrichedChannel>,
    nowNext: Map<String, IptvNowNext>,
    nowMillis: Long,
): List<LiveSplashShelf> {
    if (channels.isEmpty()) return emptyList()

    fun pick(keywords: List<String>, maxItems: Int = 12): List<EnrichedChannel> {
        val matching = channels.filter { it.matchesKeywords(keywords) }
        val withGuide = matching.filter { nowNext[it.id]?.atTime(nowMillis)?.now != null }
        val withoutGuide = matching.filter { nowNext[it.id]?.atTime(nowMillis)?.now == null }
        return (withGuide + withoutGuide).distinctBy { it.id }.take(maxItems)
    }

    val sports = pick(SportsKeywords)
    val news = pick(NewsKeywords)
    val movies = pick(MoviesKeywords)

    val shelves = mutableListOf<LiveSplashShelf>()
    if (sports.isNotEmpty()) shelves += LiveSplashShelf("Sports Live Now", Color(0xFFE50914), sports)
    if (news.isNotEmpty()) shelves += LiveSplashShelf("News & Headlines", Color(0xFF1E88E5), news)
    if (movies.isNotEmpty()) shelves += LiveSplashShelf("Movies & Entertainment", Color(0xFFD81B60), movies)

    if (shelves.isEmpty()) {
        val withGuide = channels.filter { nowNext[it.id]?.atTime(nowMillis)?.now != null }
        val fallback = (withGuide + channels).distinctBy { it.id }.take(12)
        shelves += LiveSplashShelf("On Air Now", Color(0xFFE50914), fallback)
    }
    return shelves
}

/**
 * Branded CanCU TV Live TV landing/splash screen showing what is currently playing
 * across a few top categories (Sports, News, Movies & Entertainment).
 */
@Composable
fun CancuLiveTvSplashScreen(
    channels: List<EnrichedChannel>,
    totalChannelCount: Int,
    nowNext: Map<String, IptvNowNext>,
    nowMillis: Long,
    onSelectChannel: (EnrichedChannel) -> Unit,
    onOpenGuide: () -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shelves = remember(channels, nowNext, nowMillis / 60_000L) {
        buildSplashShelves(channels, nowNext, nowMillis)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A1628),
                        Color(0xFF0B0C12),
                        Color(0xFF07070A),
                    ),
                ),
            ),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF0D2B6B).copy(alpha = 0.55f),
                                    Color(0xFF14151C).copy(alpha = 0.72f),
                                    Color(0xFFB71C1C).copy(alpha = 0.45f),
                                ),
                            ),
                        )
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_cancutv_logo),
                                contentDescription = "CanCU TV",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(56.dp),
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "Live TV",
                                        color = Color.White,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFE50914))
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                    ) {
                                        Text(
                                            text = "LIVE",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.8.sp,
                                        )
                                    }
                                }
                                Text(
                                    text = if (totalChannelCount > 0) {
                                        "$totalChannelCount channels • What's on right now"
                                    } else {
                                        "What's on right now"
                                    },
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 13.sp,
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFE50914))
                                    .clickable(onClick = onOpenGuide)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tv,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Full Guide",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                                    .clickable(onClick = onOpenSearch)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Search",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            items(shelves, key = { it.title }) { shelf ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(shelf.accent),
                        )
                        Text(
                            text = shelf.title,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(shelf.channels, key = { "${shelf.title}:${it.id}" }) { channel ->
                            val liveProgram = nowNext[channel.id]?.atTime(nowMillis)?.now
                            val progress = if (liveProgram != null && liveProgram.endUtcMillis > liveProgram.startUtcMillis) {
                                ((nowMillis - liveProgram.startUtcMillis).toFloat() /
                                    (liveProgram.endUtcMillis - liveProgram.startUtcMillis).toFloat())
                                    .coerceIn(0f, 1f)
                            } else 0f

                            Column(
                                modifier = Modifier
                                    .width(210.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF14161F))
                                    .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                                    .clickable { onSelectChannel(channel) }
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(shelf.accent.copy(alpha = 0.22f))
                                            .padding(horizontal = 7.dp, vertical = 2.dp),
                                    ) {
                                        Text(
                                            text = "ON NOW",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.5.sp,
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Watch",
                                        tint = Color.White.copy(alpha = 0.78f),
                                        modifier = Modifier.size(18.dp),
                                    )
                                }

                                Text(
                                    text = channel.name,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )

                                Text(
                                    text = liveProgram?.title ?: channel.source.group.ifBlank { "Live broadcast" },
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )

                                if (liveProgram != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.White.copy(alpha = 0.12f)),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(progress.coerceAtLeast(0.05f))
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(shelf.accent),
                                        )
                                    }
                                } else {
                                    Spacer(Modifier.height(4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}