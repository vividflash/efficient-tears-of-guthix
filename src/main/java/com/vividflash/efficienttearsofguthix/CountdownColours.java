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

// Colours of the stream countdown by the stream's place in its burst, and of the dry wall
// countdown.
public enum CountdownColours
{
    PLAIN("Plain"),
    HEAT("Heat"),
    COLOUR_BLIND("Colour blind");

    // Plain: white, orange at this many ticks or fewer. Also used for an unknown place.
    private static final Color PLAIN_COLOUR = Color.WHITE;
    private static final Color PLAIN_ENDING = new Color(255, 140, 0);
    private static final int PLAIN_ENDING_TICKS = 3;
    // Heat fades each place from its first colour at a full period left to its second at 1 tick.
    private static final int HEAT_STEPS = StreamTracker.DEFAULT_PERIOD;
    private static final int[][] HEAT_FROM = {{0, 220, 0}, {255, 230, 0}, {255, 110, 90}};
    private static final int[][] HEAT_TO = {{170, 230, 0}, {255, 150, 0}, {230, 0, 0}};
    // Per place, the colour at 1 to HEAT_STEPS ticks left, index ticks - 1.
    private static final Color[][] HEAT_COLOURS = heatColours();
    private static final Color[] BLIND_COLOURS = {Color.WHITE, new Color(255, 220, 0), new Color(255, 0, 255)};
    private static final Color HEAT_DRY = new Color(180, 90, 255);
    private static final Color DRY = Color.RED;

    private final String label;

    CountdownColours(String label)
    {
        this.label = label;
    }

    // The stream countdown colour at this place, 1 to 3, and ticks left; the Plain colour for
    // Plain or an unknown place.
    Color streamColour(int place, int ticks)
    {
        if (place >= 1 && place <= 3)
        {
            switch (this)
            {
                case HEAT:
                    return HEAT_COLOURS[place - 1][Math.max(1, Math.min(HEAT_STEPS, ticks)) - 1];
                case COLOUR_BLIND:
                    return BLIND_COLOURS[place - 1];
                default:
                    break;
            }
        }
        return ticks <= PLAIN_ENDING_TICKS ? PLAIN_ENDING : PLAIN_COLOUR;
    }

    Color dryColour()
    {
        return this == HEAT ? HEAT_DRY : DRY;
    }

    private static Color[][] heatColours()
    {
        Color[][] colours = new Color[HEAT_FROM.length][HEAT_STEPS];
        for (int ticks = 1; ticks <= HEAT_STEPS; ticks++)
        {
            // 0 at a full period left, 1 at 1 tick
            double t = (double) (HEAT_STEPS - ticks) / (HEAT_STEPS - 1);
            for (int place = 0; place < HEAT_FROM.length; place++)
            {
                colours[place][ticks - 1] = new Color(
                    mix(HEAT_FROM[place][0], HEAT_TO[place][0], t),
                    mix(HEAT_FROM[place][1], HEAT_TO[place][1], t),
                    mix(HEAT_FROM[place][2], HEAT_TO[place][2], t));
            }
        }
        return colours;
    }

    private static int mix(int from, int to, double t)
    {
        return (int) Math.round(from + (to - from) * t);
    }

    @Override
    public String toString()
    {
        return label;
    }
}
