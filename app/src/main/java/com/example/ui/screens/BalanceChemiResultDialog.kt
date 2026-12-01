package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private val ChemiTitle = Color(0xFF1F2A44)
private val ChemiSub = Color(0xFF6B7280)
private val ChemiBlue = Color(0xFF3B7BE8)
private val ChemiLine = Color(0xFFE3E8F0)
private val MatchBg = Color(0xFFE6F4EA)
private val MatchText = Color(0xFF2E7D32)
private val SplitBg = Color(0xFFFDEBE1)
private val SplitText = Color(0xFFB4532A)

/** 멤버 아바타 배경색 (0 = 나) */
private val ChemiAvatarBg = listOf(Color(0xFFDCE9FB), Color(0xFFFFF6D9), Color(0xFFE6F4EA), Color(0xFFFDEBE1))

/**
 * 여행방(2명 이상)에서 밸런스 게임을 마친 뒤 보여 주는 "메이트와의 케미 분석 결과" 팝업.
 * 뒤에는 여행방 헤더와 아래 탭이 어둡게 보이고, 가운데 흰 카드에 결과를 보여 줘요.
 * - 케미 타입 카드: 한 줄 요약 + 일치도(%)
 * - 문항별 결과: 왼쪽/오른쪽 선택한 사람 아바타, 일치/타협 필요
 * - 이렇게 타협해봐요: AI 타협 팁
 * - 우리에게 맞는 추천 장소 보기 → 추천 장소 화면
 */
@Composable
internal fun BalanceChemiResultDialog(
    report: ChemiComputedReport,
    onClose: () -> Unit,
    onOpenRecommendedPlaces: () -> Unit
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
    ) {
        val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.86f).dp
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 24.dp)
        ) {
            // 제목 + 닫기
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text("메이트와의 케미 분석 결과", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = ChemiTitle)
                    Spacer(Modifier.height(4.dp))
                    Text("밸런스 게임 ${report.axes.size}문항 기준", fontSize = 13.sp, color = ChemiSub)
                }
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "닫기",
                    tint = Color(0xFF4B5563),
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable { onClose() }
                        .padding(3.dp)
                )
            }

            Spacer(Modifier.height(18.dp))
            ChemiTypeCard(report)

            Spacer(Modifier.height(24.dp))
            Text("문항별 결과", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ChemiTitle)
            Spacer(Modifier.height(8.dp))
            report.axes.forEachIndexed { i, axis ->
                ChemiAxisRow(axis, report.memberNames)
                if (i < report.axes.lastIndex) HorizontalDivider(color = ChemiLine, thickness = 1.dp)
            }

            if (report.tips.isNotEmpty()) {
                Spacer(Modifier.height(18.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFEDF3FC))
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Text("이렇게 타협해봐요", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2559B5))
                    Spacer(Modifier.height(8.dp))
                    report.tips.forEachIndexed { i, tip ->
                        Row(Modifier.padding(vertical = 3.dp)) {
                            Text("${i + 1}. ", fontSize = 13.sp, color = Color(0xFF374151), lineHeight = 20.sp)
                            Text(tip, fontSize = 13.sp, color = Color(0xFF374151), lineHeight = 20.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ChemiBlue)
                    .clickable { onOpenRecommendedPlaces() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("우리에게 맞는 추천 장소 보기", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.width(10.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }

            // 1/2 페이지 표시 (다음: 추천 장소)
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Box(Modifier.size(width = 18.dp, height = 6.dp).clip(CircleShape).background(ChemiBlue))
                Spacer(Modifier.width(6.dp))
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFD1D5DB)))
            }
        }
    }
}

@Composable
private fun ChemiTypeCard(report: ChemiComputedReport) {
    val total = report.axes.size
    val matched = report.axes.count { it.statusLabel == "일치" || it.statusLabel == "만장일치" }
    val percent = if (total == 0) 0 else Math.round(matched * 100f / total)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF8A63C7), Color(0xFF6D5BB0))))
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFF59E7A))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(report.subBadge, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF3B1F14))
        }
        Spacer(Modifier.height(10.dp))
        Text(
            report.headline,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            lineHeight = 27.sp
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("$percent%", fontSize = 34.sp, fontWeight = FontWeight.Black, color = Color(0xFFFFE9DE))
            Spacer(Modifier.width(14.dp))
            Text(
                "장소 취향 일치도  ${total}문항 중 ${matched}개 일치",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun ChemiAxisRow(axis: AxisComparisonItem, memberNames: List<String>) {
    val matched = axis.statusLabel == "일치" || axis.statusLabel == "만장일치"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(axis.leftLabel, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = ChemiTitle, modifier = Modifier.width(44.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
        // 가운데 선: 왼쪽 고른 사람은 왼쪽에, 오른쪽 고른 사람은 오른쪽에
        Box(Modifier.weight(1f).height(52.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp)
                    .offset(y = 15.dp)
                    .height(2.dp)
                    .background(ChemiLine)
            )
            Row(Modifier.align(Alignment.TopStart)) {
                axis.leftVotes.forEach { name -> ChemiAvatar(name, memberNames) }
            }
            Row(Modifier.align(Alignment.TopEnd)) {
                axis.rightVotes.forEach { name -> ChemiAvatar(name, memberNames) }
            }
        }
        Text(axis.rightLabel, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = ChemiTitle, modifier = Modifier.width(44.dp), textAlign = TextAlign.End, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .width(74.dp)
                .clip(RoundedCornerShape(50))
                .background(if (matched) MatchBg else SplitBg)
                .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (matched) "일치" else "타협 필요",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (matched) MatchText else SplitText
            )
        }
    }
}

@Composable
private fun ChemiAvatar(name: String, memberNames: List<String>, size: Dp = 30.dp) {
    val index = memberNames.indexOf(name).coerceAtLeast(0)
    val label = if (name.endsWith("(나)")) "나" else name
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(46.dp)) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(ChemiAvatarBg[index % ChemiAvatarBg.size])
                .border(1.5.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = ChemiBlue, modifier = Modifier.size(size * 0.62f))
        }
        Spacer(Modifier.height(3.dp))
        Text(label, fontSize = 10.sp, color = Color(0xFF374151), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
