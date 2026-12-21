/*
 * Copyright (c) 2026, vividflash
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON
 * ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.vividflash.efficienttearsofguthix;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup(EfficientTearsOfGuthixConfig.GROUP)
public interface EfficientTearsOfGuthixConfig extends Config
{
    String GROUP = "efficienttearsofguthix";

    @ConfigItem(
        keyName = "reactionSpeed",
        name = "Reaction speed",
        description = "Ticks you take to click",
        position = 10
    )
    default ReactionSpeed reactionSpeed()
    {
        return ReactionSpeed.INSTANT;
    }

    @ConfigItem(
        keyName = "deprioritiseGreen",
        name = "Deprioritise green walls",
        description = "Left click walks instead",
        position = 20
    )
    default boolean deprioritiseGreen()
    {
        return true;
    }

    @ConfigItem(
        keyName = "deprioritiseJuna",
        name = "Deprioritise Juna",
        description = "Left click walks until the stream order is supported",
        position = 30
    )
    default boolean deprioritiseJuna()
    {
        return true;
    }

    @ConfigItem(
        keyName = "holdEntry",
        name = "Block entry unless correct timing",
        description = "Stops you at Juna until the timing says now. Needs Info panel on",
        position = 35
    )
    default boolean holdEntry()
    {
        return true;
    }

    @ConfigItem(
        keyName = "blueFirstWorlds",
        name = "BBBGGG Worlds",
        description = "Block stops you at Juna",
        position = 40
    )
    default BlueFirstWorlds blueFirstWorlds()
    {
        return BlueFirstWorlds.ALLOW;
    }

    @ConfigSection(
        name = "Walls & Tiles",
        description = "",
        position = 50,
        closedByDefault = false
    )
    String wallsSection = "wallsSection";

    @ConfigSection(
        name = "Info Panel",
        description = "All of these need Info panel on",
        position = 55,
        closedByDefault = false
    )
    String infoSection = "infoSection";

    @ConfigSection(
        name = "Interface",
        description = "",
        position = 60,
        closedByDefault = false
    )
    String interfaceSection = "interfaceSection";

    @ConfigItem(
        keyName = "highlightWall",
        name = "Wall",
        description = "",
        section = wallsSection,
        position = 10
    )
    default boolean highlightWall()
    {
        return true;
    }

    @ConfigItem(
        keyName = "wallStyle",
        name = "Wall style",
        description = "",
        section = wallsSection,
        position = 20
    )
    default WallStyle wallStyle()
    {
        return WallStyle.OUTLINE;
    }

    @ConfigItem(
        keyName = "highlightTile",
        name = "Tile",
        description = "",
        section = wallsSection,
        position = 30
    )
    default boolean highlightTile()
    {
        return true;
    }

    @Alpha
    @ConfigItem(
        keyName = "bestColor",
        name = "Best wall colour",
        description = "",
        section = wallsSection,
        position = 40
    )
    default Color bestColor()
    {
        return new Color(0, 150, 255);
    }

    @ConfigItem(
        keyName = "showSecond",
        name = "Second best",
        description = "",
        section = wallsSection,
        position = 50
    )
    default boolean showSecond()
    {
        return true;
    }

    @Alpha
    @ConfigItem(
        keyName = "secondColor",
        name = "Second best colour",
        description = "",
        section = wallsSection,
        position = 60
    )
    default Color secondColor()
    {
        return new Color(160, 210, 255);
    }

    @ConfigItem(
        keyName = "showPossible",
        name = "Mark possible walls",
        description = "Where the next blue stream can land. Needs Wall or Tile on",
        section = wallsSection,
        position = 70
    )
    default boolean showPossible()
    {
        return true;
    }

    @Alpha
    @ConfigItem(
        keyName = "possibleMarkColor",
        name = "Possible wall colour",
        description = "",
        section = wallsSection,
        position = 80
    )
    default Color possibleMarkColor()
    {
        return new Color(255, 255, 0, 120);
    }

    @ConfigItem(
        keyName = "badWallMarks",
        name = "Mark bad walls",
        description = "Walls to avoid while the streams move",
        section = wallsSection,
        position = 90
    )
    default BadWallMarks badWallMarks()
    {
        return BadWallMarks.NONE;
    }

    @Alpha
    @ConfigItem(
        keyName = "badMarkColor",
        name = "Bad wall colour",
        description = "",
        section = wallsSection,
        position = 100
    )
    default Color badMarkColor()
    {
        return new Color(170, 0, 0, 120);
    }

    @ConfigItem(
        keyName = "showStreamTicks",
        name = "Stream countdown",
        description = "Ticks until your blue stream moves",
        section = wallsSection,
        position = 110
    )
    default boolean showStreamTicks()
    {
        return true;
    }

    @ConfigItem(
        keyName = "streamTicksColours",
        name = "Countdown colours",
        description = "Shows if you are on the first, second or last blue stream",
        section = wallsSection,
        position = 112
    )
    default CountdownColours streamTicksColours()
    {
        return CountdownColours.HEAT;
    }

    @ConfigItem(
        keyName = "streamTicksPips",
        name = "Countdown pips",
        description = "3 filled on the first blue stream, 2 on the second, 1 on the last",
        section = wallsSection,
        position = 114
    )
    default boolean streamTicksPips()
    {
        return true;
    }

    @ConfigItem(
        keyName = "showDryTicks",
        name = "Dry wall countdown",
        description = "Ticks left to wait at a dry wall",
        section = wallsSection,
        position = 120
    )
    default boolean showDryTicks()
    {
        return false;
    }

    @ConfigItem(
        keyName = "showInfo",
        name = "Info panel",
        description = "Stream order and when to enter",
        section = infoSection,
        position = 10
    )
    default boolean showInfo()
    {
        return true;
    }

    @ConfigItem(
        keyName = "hideOrder",
        name = "Hide order past Juna",
        description = "",
        section = infoSection,
        position = 15
    )
    default boolean hideOrder()
    {
        return true;
    }

    @ConfigItem(
        keyName = "splitTimer",
        name = "Separate timer box",
        description = "Own box for the entry timing and ticks left",
        section = infoSection,
        position = 20
    )
    default boolean splitTimer()
    {
        return false;
    }

    @ConfigItem(
        keyName = "ticksInPanel",
        name = "Ticks left",
        description = "Ticks left in your run",
        section = infoSection,
        position = 25
    )
    default boolean ticksInPanel()
    {
        return false;
    }

    @ConfigItem(
        keyName = "showSkill",
        name = "XP skill",
        description = "Skill that gets the XP",
        section = infoSection,
        position = 30
    )
    default boolean showSkill()
    {
        return true;
    }

    @ConfigItem(
        keyName = "refreshSkill",
        name = "Refresh XP skill",
        description = "Updates after each XP gain in the cave",
        section = infoSection,
        position = 40
    )
    default boolean refreshSkill()
    {
        return false;
    }

    @ConfigItem(
        keyName = "nextRun",
        name = "Next run",
        description = "Time, quest points and XP until your next run",
        section = infoSection,
        position = 65
    )
    default boolean nextRun()
    {
        return true;
    }

    @ConfigItem(
        keyName = "showTearChange",
        name = "Tear change",
        description = "",
        section = interfaceSection,
        position = 50
    )
    default boolean showTearChange()
    {
        return true;
    }

    @ConfigItem(
        keyName = "ticksAboveBar",
        name = "Ticks left above bar",
        description = "",
        section = interfaceSection,
        position = 55
    )
    default boolean ticksAboveBar()
    {
        return true;
    }

    @ConfigItem(
        keyName = "ticksFollowBar",
        name = "Ticks left follows bar",
        description = "Centred above the remaining bar",
        section = interfaceSection,
        position = 57
    )
    default boolean ticksFollowBar()
    {
        return false;
    }

    @ConfigItem(
        keyName = "loginReminder",
        name = "Login reminder",
        description = "Chat message when a run is open, with the XP skill",
        section = interfaceSection,
        position = 60
    )
    default boolean loginReminder()
    {
        return false;
    }

    @ConfigItem(
        keyName = "runSummary",
        name = "Run summary",
        description = "Chat message with your tears, XP and the perfect run result",
        section = interfaceSection,
        position = 70
    )
    default boolean runSummary()
    {
        return true;
    }
}
