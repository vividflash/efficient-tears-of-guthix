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

import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.events.GameTick;
import net.runelite.client.chat.ChatMessageBuilder;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.PluginChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.util.Text;

// A chat line in the cave for each other Tears of Guthix plugin that is on and that this one makes
// unneeded, once per plugin. Looks at the first tick in the cave after a start or after one of them was
// turned on.
@Slf4j
@Singleton
class OtherPlugins
{
    // The names of the plugins whose line was shown, comma separated.
    static final String NOTED_KEY = "otherPluginsNoted";
    // Per plugin, by its name in the plugin list, why it is not needed. Follows "You don't need <name>: ".
    static final Map<String, String> LINES = ImmutableMap.of(
        "Tears of Guthix Optimizer",
        "Efficient ToG already marks the best wall, from rules worked out beforehand instead of simulating the"
            + " streams on every tick. With both on, two different walls can be marked.",
        "Improved Tears Interface",
        "Efficient ToG already shows the ticks left and each tear gained or lost, and stops you from entering too"
            + " early or left clicking green walls.",
        "Tears of Guthix reminder",
        "Efficient ToG does the same more efficiently with its own Login reminder setting.",
        "ToG Indicator",
        "Efficient ToG already shows the XP skill and checks it only at Juna, not on every frame while the skills"
            + " tab is open.");

    @Inject
    private StreamAdvisor advisor;

    @Inject
    private PluginManager pluginManager;

    @Inject
    private ConfigManager configManager;

    @Inject
    private ChatMessageManager chatMessageManager;

    // The plugins are still to be looked at on the next tick in the cave.
    private volatile boolean pending;

    void start()
    {
        pending = true;
    }

    // Also posted on the Swing thread, when a plugin is switched in the plugin list.
    @Subscribe
    public void onPluginChanged(PluginChanged event)
    {
        if (event.isLoaded() && LINES.containsKey(event.getPlugin().getName()))
        {
            pending = true;
        }
    }

    @Subscribe
    public void onGameTick(GameTick event)
    {
        if (!pending || !advisor.inArea())
        {
            return;
        }

        pending = false;
        List<String> active = new ArrayList<>();
        for (Plugin plugin : pluginManager.getPlugins())
        {
            if (LINES.containsKey(plugin.getName()) && pluginManager.isPluginActive(plugin))
            {
                active.add(plugin.getName());
            }
        }
        String stored = configManager.getConfiguration(EfficientTearsOfGuthixConfig.GROUP, NOTED_KEY);
        List<String> noted = new ArrayList<>(Text.fromCSV(stored == null ? "" : stored));
        List<String> due = due(active, noted);
        if (log.isDebugEnabled())
        {
            log.debug("[plugins] unneeded ones on {}, noted {}, due {}", active, noted, due);
        }
        if (due.isEmpty())
        {
            return;
        }

        noted.addAll(due);
        configManager.setConfiguration(EfficientTearsOfGuthixConfig.GROUP, NOTED_KEY, Text.toCSV(noted));
        for (String name : due)
        {
            post("You don't need " + name + ":", LINES.get(name));
        }
    }

    // The active plugins whose line was not shown yet.
    static List<String> due(Collection<String> active, Collection<String> noted)
    {
        List<String> due = new ArrayList<>(active);
        due.removeAll(noted);
        return due;
    }

    // The start in the notice colour, the reason in the chat's own.
    private void post(String start, String reason)
    {
        chatMessageManager.queue(QueuedMessage.builder()
            .type(ChatMessageType.CONSOLE)
            .runeLiteFormattedMessage(new ChatMessageBuilder()
                .append(EfficientTearsOfGuthixPlugin.UPDATE_MESSAGE_COLOR, start)
                .append(" " + reason)
                .build())
            .build());
    }
}
