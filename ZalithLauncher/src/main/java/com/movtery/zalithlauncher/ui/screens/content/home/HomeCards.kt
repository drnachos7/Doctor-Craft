/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.content.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import com.movtery.zalithlauncher.ui.screens.content.home.server.LocalServerCardQuickPlay
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.movtery.cardgrid.model.CardLimits
import com.movtery.cardgrid.model.CardType
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.multiplayer.resolve
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.screens.content.home.server.ServerCardContent
import com.movtery.zalithlauncher.ui.screens.content.home.version.VersionCardContent

/** 系统卡片（不可变更），由启动器自行提供并绘制在网格之外 */
class SystemCard(val id: String, val content: @Composable () -> Unit)

/**
 * 用户卡片图标的圆角
 */
val CardIconShape = RoundedCornerShape(percent = 28)

/**
 * 主页卡片注册表
 */
object HomeCards {
    /** 版本卡片的类型 id */
    const val VERSION_CARD_TYPE_ID = "version_card"

    /** 服务器卡片的类型 id */
    const val SERVER_CARD_TYPE_ID = "server_card"

    private val versionCardType = CardType(
        typeId = VERSION_CARD_TYPE_ID,
        defaultSpan = IntOffset(10, 6),
        limits = CardLimits(
            minWidth = 10,
            minHeight = 4,
            maxHeight = 12
        ),
        content = { cardId ->
            VersionCardContent(cardId)
        }
    )

    /** 服务器卡片类型 */
    private val serverCardType = CardType(
        typeId = SERVER_CARD_TYPE_ID,
        defaultSpan = IntOffset(10, 6),
        limits = CardLimits(
            minWidth = 10,
            minHeight = 4,
            maxHeight = 12
        ),
        content = { cardId ->
            ServerCardContent(cardId)
        }
    )

    /** 版本卡片类型 */
    fun versionCardType(): CardType = versionCardType

    /** 服务器卡片类型 */
    fun serverCardType(): CardType = serverCardType

    /** 用户卡片类型注册表 */
    val userCardTypes: List<CardType> = listOf(versionCardType, serverCardType)

    /** 系统卡片（不可变更） */
    fun systemCards(): List<SystemCard> = buildList {
        add(heroCard())
        add(suggestedServersCard())
    }

    /** Doctor Craft: banner header */
    private fun heroCard() = SystemCard(id = "system_hero") {
        BackgroundCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            androidx.compose.foundation.Image(
                modifier = Modifier.fillMaxWidth(),
                painter = androidx.compose.ui.res.painterResource(R.drawable.dc_banner),
                contentDescription = "Doctor Craft Launcher",
                contentScale = androidx.compose.ui.layout.ContentScale.FillWidth
            )
            Text(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                text = "Your Minecraft. Your Way.",
                style = MaterialTheme.typography.titleLarge
            )
        }
    }

    /** null while checking, then the server status */
    @Composable
    private fun serverStatus(address: String): String {
        val status = androidx.compose.runtime.produceState<String?>(null, address) {
            while (true) {
                value = try {
                    val result = com.movtery.zalithlauncher.game.version.multiplayer.pingServer(
                        com.movtery.zalithlauncher.utils.network.ServerAddress.parse(address).resolve()
                    )
                    val online = result.status.players?.online
                    if (online != null) "🟢 Online ($online)" else "🟢 Online"
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    "🔴 Offline"
                }
                kotlinx.coroutines.delay(60_000L)
            }
        }
        return status.value ?: "🟡 Checking"
    }

    /** Doctor Craft: suggested servers, tap one to join */
    private fun suggestedServersCard() = SystemCard(id = "system_suggested_servers") {
        val quickPlay = LocalServerCardQuickPlay.current
        val servers = listOf(
            "Hypixel" to "mc.hypixel.net",
            "Wynncraft" to "play.wynncraft.com",
            "MCC Island" to "play.mccisland.net"
        )
        BackgroundCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Suggested servers",
                    style = MaterialTheme.typography.titleMedium
                )
                servers.forEach { (name, address) ->
                    androidx.compose.material3.FilledTonalButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { quickPlay(null, address) }
                    ) {
                        Text(text = name, modifier = Modifier.weight(1f))
                        Text(text = serverStatus(address))
                    }
                }
                Text(
                    modifier = Modifier.alpha(0.8f),
                    text = "Doctor Craft is an Unofficial Modified Version",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }

    /**
     * debug版本关不掉的警告，防止有人把测试版当正式版用 XD
     */
    private fun debugWarningCard() = SystemCard(id = "system_debug_warning") {
        BackgroundCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.generic_warning),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(R.string.launcher_version_debug_warning, BuildKeys.LAUNCHER_NAME),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    modifier = Modifier
                        .alpha(0.8f)
                        .align(Alignment.End),
                    text = stringResource(R.string.launcher_version_debug_warning_cant_close),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
