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

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.StatChanged;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ProfileChanged;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.util.QuantityFormatter;

// When the next run opens, for the info panel at Juna. A run opens at 00:00 UTC seven days after
// the last run's UTC date, once 100,000 XP or a quest point has been gained since. The game holds
// the quest points needed; the date and XP are not in any game state the plugin knows, so each
// run's date and XP are stored per RS profile. A missing value shows no line that depends on it.
@Slf4j
@Singleton
public class NextRun
{
    static final String DATE_KEY = "lastRunDate";
    static final String XP_KEY = "lastRunXp";
    static final String READY = "ready";
    static final String MET = "met";
    // Where the panel breaks the "Needs" text.
    static final String NEEDS_BREAK = " or ";
    private static final int DAYS_BETWEEN_RUNS = 7;
    private static final long XP_NEEDED = 100_000;
    // 200M XP in each of 25 skills, more than any account can hold.
    private static final long MAX_TOTAL_XP = 25 * 200_000_000L;

    @Inject
    private Client client;

    @Inject
    private ClientThread clientThread;

    @Inject
    private ConfigManager configManager;

    @Inject
    private EfficientTearsOfGuthixConfig config;

    @Inject
    private StreamAdvisor advisor;

    // Holds the game's eligible line across relogs for the rest of its day.
    @Inject
    private SkillReward skillReward;

    private volatile boolean show;
    // The stored values below are read; cleared on the login screen and a profile change.
    private volatile boolean loaded;
    // The last run seen, null where nothing is stored.
    private LocalDate runDate;
    private Long runXp;
    // Total XP when the time in the cave ended while the reward's XP is still to come, -1 otherwise.
    private long timeUpXp = -1;
    // Total XP right after the reward's XP came, until the run's end line stores it; -1 for none.
    private long rewardXp = -1;
    // Ticks left until the XP after a run is read without the reward's XP seen, 0 when none is due.
    private int baselineWait;
    // The shown texts, null for no line.
    private volatile String next;
    private volatile String needs;
    // The next run is known not to be open yet, so there is no entry to time.
    private volatile boolean closed;

    void start()
    {
        reset();
        show = config.nextRun();
    }

    void configChanged()
    {
        show = config.nextRun();
        if (!show)
        {
            next = null;
            needs = null;
        }
    }

    // The time until the next run or READY, null for no line.
    String next()
    {
        return next;
    }

    // What is still to be gained before the next run, null for no line.
    String needs()
    {
        return needs;
    }

    // As of the last game tick at Juna.
    boolean closed()
    {
        return closed;
    }

    // The stored last run says the next one is open, on login anywhere. False without a stored run.
    boolean openByLastRun()
    {
        if (!loaded)
        {
            load();
        }
        return runDate != null
            && READY.equals(nextText(runDate, runXp, client.getVarbitValue(VarbitID.TOG_QP_BEFORE_RETURN), false,
                Instant.now(), client.getOverallExperience(), client.getVarpValue(VarPlayerID.QP)));
    }

    private void reset()
    {
        loaded = false;
        timeUpXp = -1;
        rewardXp = -1;
        baselineWait = 0;
        next = null;
        needs = null;
        closed = false;
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event)
    {
        if (event.getGameState() == GameState.LOGIN_SCREEN)
        {
            reset();
        }
        else if (event.getGameState() == GameState.HOPPING)
        {
            // the baseline stays missing rather than being read on another world
            timeUpXp = -1;
            rewardXp = -1;
            baselineWait = 0;
        }
    }

    @Subscribe
    public void onRuneScapeProfileChanged(RuneScapeProfileChanged event)
    {
        profileChanged();
    }

    // A RuneLite profile switch, which works in game too; posted on the switching thread.
    @Subscribe
    public void onProfileChanged(ProfileChanged event)
    {
        clientThread.invoke(this::profileChanged);
    }

    // The stored values are another profile's now: no pending baseline is written into it, and the
    // shown lines wait for the next read.
    private void profileChanged()
    {
        if (log.isDebugEnabled())
        {
            log.debug("[nextrun] profile changed, baseline wait {} reset", baselineWait);
        }
        reset();
        advisor.infoChanged();
    }

    // Runs are recorded with the setting off too: a skipped one would leave an older run's date.
    @Subscribe
    public void onChatMessage(ChatMessage event)
    {
        try
        {
            if (event.getType() != ChatMessageType.GAMEMESSAGE)
            {
                return;
            }
            String message = event.getMessage();
            if (message.contains(SkillReward.RUN_END_MESSAGE))
            {
                storeRun(LocalDate.now(ZoneOffset.UTC));
            }
            else if (message.contains(SkillReward.TIME_UP_MESSAGE) && advisor.inArea())
            {
                long xp = client.getOverallExperience();
                timeUpXp = xp > 0 ? xp : -1;
                rewardXp = -1;
            }
        }
        catch (Exception e)
        {
            advisor.report("nextRunChat", e);
        }
    }

    // Nothing else gives XP in the cave, so the first gain after the time is up is the reward. The
    // baseline is the total XP right then, before or after the end line, so XP gained after the
    // reward counts towards the next run.
    @Subscribe
    public void onStatChanged(StatChanged event)
    {
        try
        {
            if (timeUpXp < 0)
            {
                return;
            }
            long xp = client.getOverallExperience();
            if (xp <= timeUpXp)
            {
                return;
            }
            timeUpXp = -1;
            if (log.isDebugEnabled())
            {
                log.debug("[nextrun] reward xp came, total {} end line seen {}", xp, baselineWait > 0);
            }
            if (baselineWait > 0)
            {
                baselineWait = 0;
                storeBaseline(xp);
            }
            else
            {
                rewardXp = xp;
            }
        }
        catch (Exception e)
        {
            advisor.report("nextRunStat", e);
        }
    }

    @Subscribe
    public void onGameTick(GameTick event)
    {
        try
        {
            if (baselineWait > 0 && --baselineWait == 0)
            {
                // no reward XP seen: a run without XP, or no time up line
                timeUpXp = -1;
                storeBaseline(client.getOverallExperience());
            }
            // the entry timing needs this with the Next run setting off too
            if (!advisor.atEntrance() || !advisor.showInfo())
            {
                return;
            }

            long xp = client.getOverallExperience();
            if (xp <= 0)
            {
                return;
            }
            if (!loaded)
            {
                load();
            }
            int qp = client.getVarpValue(VarPlayerID.QP);
            int qpTarget = client.getVarbitValue(VarbitID.TOG_QP_BEFORE_RETURN);
            boolean eligible = skillReward.runOpen();
            Instant now = Instant.now();
            boolean closedNow = closed(runDate, runXp, qpTarget, eligible, now, xp, qp);
            if (closedNow != closed)
            {
                closed = closedNow;
                if (log.isDebugEnabled())
                {
                    log.debug("[nextrun] closed {}", closedNow);
                }
            }
            if (!show)
            {
                return;
            }
            String nextNow = nextText(runDate, runXp, qpTarget, eligible, now, xp, qp);
            // ready says the requirement is met, so it stands alone
            String needsNow = READY.equals(nextNow) ? null : needsText(runXp, qpTarget, eligible, xp, qp);
            if (!Objects.equals(nextNow, next) || !Objects.equals(needsNow, needs))
            {
                next = nextNow;
                needs = needsNow;
                if (log.isDebugEnabled())
                {
                    log.debug("[nextrun] shows next {} gameRequirementsXpQp {} gameCooldownEligibleLine {} xp {} qp {} of {}", nextNow, needsNow,
                        eligible, xp, qp, qpTarget);
                }
                advisor.infoChanged();
            }
        }
        catch (Exception e)
        {
            advisor.report("nextRunTick", e);
        }
    }

    // Stores the run's date and drops the previous run's baseline; the new one is the total XP
    // once the reward's XP has arrived, which may have been before this line.
    private void storeRun(LocalDate date)
    {
        long reward = rewardXp;
        rewardXp = -1;
        configManager.setRSProfileConfiguration(EfficientTearsOfGuthixConfig.GROUP, DATE_KEY, date.toString());
        configManager.unsetRSProfileConfiguration(EfficientTearsOfGuthixConfig.GROUP, XP_KEY);
        runDate = date;
        runXp = null;
        loaded = true;
        if (log.isDebugEnabled())
        {
            log.debug("[nextrun] run done, stored date {}", date);
        }
        if (reward > 0)
        {
            storeBaseline(reward);
        }
        else
        {
            // read on the reward's XP, else after the wait; the line's own game tick counts as the
            // first
            baselineWait = SkillReward.SUMMARY_WAIT_TICKS + 1;
        }
    }

    private void storeBaseline(long xp)
    {
        if (xp <= 0)
        {
            return;
        }
        configManager.setRSProfileConfiguration(EfficientTearsOfGuthixConfig.GROUP, XP_KEY, xp);
        runXp = xp;
        if (log.isDebugEnabled())
        {
            log.debug("[nextrun] stored baseline xp {}", xp);
        }
    }

    private void load()
    {
        runDate = parseDate(stored(DATE_KEY));
        runXp = parseNumber(stored(XP_KEY));
        loaded = true;
        if (log.isDebugEnabled())
        {
            log.debug("[nextrun] read date {} xp {}", runDate, runXp);
        }
    }

    private String stored(String key)
    {
        return configManager.getRSProfileConfiguration(EfficientTearsOfGuthixConfig.GROUP, key);
    }

    // Only the yyyy-MM-dd form this plugin writes: a hand-edited year like +999999999 would make
    // opensAt overflow on every tick at Juna.
    static LocalDate parseDate(String value)
    {
        try
        {
            return value == null || value.length() != 10 ? null : LocalDate.parse(value);
        }
        catch (DateTimeParseException e)
        {
            return null;
        }
    }

    // A total XP: above 0, as any account off Tutorial Island has, and at most MAX_TOTAL_XP, so a
    // hand-edited value can neither meet the requirement early nor overflow the sums.
    static Long parseNumber(String value)
    {
        try
        {
            Long number = value == null ? null : Long.valueOf(value);
            return number == null || number <= 0 || number > MAX_TOTAL_XP ? null : number;
        }
        catch (NumberFormatException e)
        {
            return null;
        }
    }

    // 00:00 UTC on the date the next run opens.
    static Instant opensAt(LocalDate lastRun)
    {
        return lastRun.plusDays(DAYS_BETWEEN_RUNS).atStartOfDay(ZoneOffset.UTC).toInstant();
    }

    // Days and hours, under a day hours and minutes, under an hour minutes. Rounded up to the
    // minute from whole milliseconds, so it reads 0m only in the last millisecond before the run
    // opens, a window a 600 ms tick almost never lands in.
    static String remaining(Duration left)
    {
        long minutes = (left.toMillis() + 59_999) / 60_000;
        if (minutes >= 24 * 60)
        {
            return minutes / (24 * 60) + "d " + minutes / 60 % 24 + "h";
        }
        return minutes >= 60 ? minutes / 60 + "h " + minutes % 60 + "m" : minutes + "m";
    }

    // The quest points or XP gained since the last run are enough. The game's quest point target is 0
    // for a player who never played. Without the XP baseline only the quest points can say yes.
    static boolean requirementMet(Long baseXp, int qpTarget, long xp, int qp)
    {
        return qp >= qpTarget || baseXp != null && xp - baseXp >= XP_NEEDED;
    }

    // The next run is known not to be open: its date is still ahead, or the requirement is known to
    // be unmet. Unknown counts as open.
    static boolean closed(LocalDate lastRun, Long baseXp, int qpTarget, boolean eligible, Instant now, long xp, int qp)
    {
        if (eligible)
        {
            return false;
        }
        if (lastRun != null && now.isBefore(opensAt(lastRun)))
        {
            return true;
        }
        return baseXp != null && !requirementMet(baseXp, qpTarget, xp, qp);
    }

    // The "Next run" line's text. Once the date is reached it is READY with the requirement met.
    static String nextText(LocalDate lastRun, Long baseXp, int qpTarget, boolean eligible, Instant now, long xp, int qp)
    {
        if (eligible)
        {
            return READY;
        }
        if (lastRun == null)
        {
            return null;
        }
        Duration left = Duration.between(now, opensAt(lastRun));
        if (!left.isNegative() && !left.isZero())
        {
            return remaining(left);
        }
        return requirementMet(baseXp, qpTarget, xp, qp) ? READY : null;
    }

    // The requirement line's text: MET, what is still to be gained, or null on the game's eligible
    // line or while the XP still needed is unknown.
    static String needsText(Long baseXp, int qpTarget, boolean eligible, long xp, int qp)
    {
        if (eligible)
        {
            return null;
        }
        if (requirementMet(baseXp, qpTarget, xp, qp))
        {
            return MET;
        }
        if (baseXp == null)
        {
            return null;
        }
        return (qpTarget - qp) + " QP" + NEEDS_BREAK + QuantityFormatter.formatNumber(baseXp + XP_NEEDED - xp) + " XP";
    }
}
