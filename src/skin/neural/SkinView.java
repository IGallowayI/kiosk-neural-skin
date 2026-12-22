// SPDX-License-Identifier: Apache-2.0
package skin.neural;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;
import me.jxl.kiosk.plugins.KsTheme;

/**
 * Full screen: the instrument on the left with who is speaking under it, the conversation on the right.
 * Docked: a card with a small instrument beside the conversation. On a portrait screen the full look stacks.
 */
final class SkinView extends FrameLayout {
    private static final float DEFAULT_BACKGROUND = 0.94f;

    private final SkinController c;
    private final boolean docked;
    private final Emblem emblem;
    private final TextView who;
    private final TextView caption;
    private final TextView said;
    private final TextView answered;
    private final TextView did;
    private final View rule;
    /** Snowfall behind everything in the full screen look. Null when docked. */
    private final Snow snow;
    private final LinearLayout card;
    /** The conversation's panel in the full screen look. Null when docked. */
    private final LinearLayout content;
    private KsTheme ksTheme;

    /** The palette in use, read by the emblem. */
    private int ink, muted, steel, accent, second, ground;

    SkinView(Context context, KsTheme theme, SkinController controller, boolean docked) {
        super(context);
        this.c = controller;
        this.ksTheme = theme;
        this.docked = docked;
        emblem = new Emblem(context);
        who = new TextView(context);
        caption = new TextView(context);
        said = new TextView(context);
        answered = new TextView(context);
        did = new TextView(context);
        rule = new View(context);
        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = context.getResources().getDisplayMetrics().heightPixels;

        if (docked) {
            card = new LinearLayout(context);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            int size = theme.px(76);
            card.addView(emblem, new LinearLayout.LayoutParams(size, size));
            LinearLayout words = new LinearLayout(context);
            words.setOrientation(LinearLayout.VERTICAL);
            said.setMaxLines(1);
            said.setEllipsize(TextUtils.TruncateAt.END);
            answered.setMaxLines(3);
            answered.setEllipsize(TextUtils.TruncateAt.END);
            words.addView(said);
            words.addView(answered);
            LinearLayout.LayoutParams wordsParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            wordsParams.leftMargin = theme.px(16);
            card.addView(words, wordsParams);
            content = null;
            snow = null;
            int width = Math.min(theme.px(600), screenWidth - theme.px(48));
            addView(card, new FrameLayout.LayoutParams(width, FrameLayout.LayoutParams.WRAP_CONTENT));
        } else {
            card = null;
            snow = new Snow(context);
            addView(snow, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            boolean portrait = screenHeight > screenWidth;
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(portrait ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);

            // The character: the instrument, then who is speaking and what it is doing.
            LinearLayout character = new LinearLayout(context);
            character.setOrientation(LinearLayout.VERTICAL);
            character.setGravity(Gravity.CENTER);
            int side = portrait ? Math.min(screenWidth, screenHeight) / 2 : Math.min(screenWidth * 36 / 100, screenHeight * 70 / 100);
            character.addView(emblem, new LinearLayout.LayoutParams(side, side));
            who.setGravity(Gravity.CENTER);
            caption.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams whoLine = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            whoLine.topMargin = theme.px(10);
            character.addView(who, whoLine);
            LinearLayout.LayoutParams captionLine = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            captionLine.topMargin = theme.px(4);
            character.addView(caption, captionLine);

            // The content: what was said, the answer as it arrives, and what was done.
            content = new LinearLayout(context);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setGravity(portrait ? Gravity.CENTER_HORIZONTAL : Gravity.CENTER_VERTICAL);
            answered.setMaxLines(portrait ? 7 : 7);
            answered.setEllipsize(TextUtils.TruncateAt.END);
            said.setMaxLines(3);
            said.setEllipsize(TextUtils.TruncateAt.END);
            did.setMaxLines(4);
            did.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams wide = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            content.addView(said, wide);
            LinearLayout.LayoutParams answerLine = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            answerLine.topMargin = theme.px(14);
            content.addView(answered, answerLine);
            LinearLayout.LayoutParams didLine = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            didLine.topMargin = theme.px(18);
            content.addView(did, didLine);

            if (portrait) {
                row.addView(character, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 5));
                LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 6);
                row.addView(content, contentParams);
                rule.setVisibility(GONE);
            } else {
                row.addView(character, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 42));
                LinearLayout.LayoutParams ruleParams = new LinearLayout.LayoutParams(Math.max(1, theme.px(1)), screenHeight * 44 / 100);
                row.addView(rule, ruleParams);
                LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 58);
                contentParams.leftMargin = theme.px(28);
                row.addView(content, contentParams);
            }
            int inside = theme.px(28);
            content.setPadding(inside, inside, inside, inside);
            int pad = theme.px(24);
            row.setPadding(pad, pad, theme.px(36), pad);
            addView(row, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        }
        restyle();
        refresh();
    }

    void restyle(KsTheme next) {
        ksTheme = next;
        restyle();
    }

    /** Posted from the worker thread. A fault here would end the app, so it is caught and reported. */
    void restyleSafely() {
        try {
            restyle();
        } catch (RuntimeException | LinkageError problem) {
            c.fault("restyling", problem);
        }
    }

    void refreshSafely() {
        try {
            refresh();
        } catch (RuntimeException | LinkageError problem) {
            c.fault("showing the words", problem);
        }
    }

    /** Theme picks the palette, Background the backdrop's opacity, Text size scales every line. */
    void restyle() {
        boolean dark = "dark".equals(c.theme) || (!"light".equals(c.theme) && ksTheme.isDark());
        int backdrop = dark ? 0xFF0A111E : 0xFFF2F5F9;
        ground = backdrop;
        ink = dark ? 0xFFE9EEF5 : 0xFF17202E;
        muted = dark ? 0xFF9AA8BC : 0xFF465164;
        steel = dark ? 0xFF6F8FB8 : 0xFF3F648F;
        String name = c.speaker;
        if (name.isEmpty()) accent = dark ? 0xFF9AA6B6 : 0xFF6E7A8C;                                   // nobody known: neutral
        else if (!c.warmFor.isEmpty() && name.equalsIgnoreCase(c.warmFor)) accent = dark ? 0xFFE6B98A : 0xFFB5733A;   // a touch more warmth
        else accent = dark ? 0xFF4FD1E8 : 0xFF0E86A8;                                                   // the household's cool cyan
        second = dark ? 0xFFB388F5 : 0xFF7A4FD0;
        float scale = c.textScale;
        if (docked) {
            GradientDrawable bubble = new GradientDrawable();
            bubble.setColor(dark ? 0xFF121B2B : 0xFFFFFFFF);
            bubble.setCornerRadius(ksTheme.px(ksTheme.radiusCard()));
            bubble.setStroke(Math.max(1, ksTheme.px(1)), dark ? 0x33FFFFFF : 0x1F000000);
            card.setBackground(bubble);
            int pad = ksTheme.px(14);
            card.setPadding(pad, pad, ksTheme.px(20), pad);
            ksTheme.styleText(said, 14 * scale, 400, "onSurfaceVariant");
            ksTheme.styleText(answered, 18 * scale, 500, "onSurface");
        } else {
            float opacity = c.background != null ? c.background.floatValue() : DEFAULT_BACKGROUND;
            if (c.solidBackdrop) opacity = Math.max(opacity, DEFAULT_BACKGROUND);
            setBackgroundColor(Color.argb(Math.round(255 * Math.max(0, Math.min(1, opacity))), Color.red(backdrop), Color.green(backdrop), Color.blue(backdrop)));
            ksTheme.styleText(who, 28 * scale, 500, "onSurface");
            ksTheme.styleText(caption, 16 * scale, 500, "onSurfaceVariant");
            ksTheme.styleText(said, 22 * scale, 400, "onSurfaceVariant");
            ksTheme.styleText(answered, 38 * scale, 500, "onSurface");
            ksTheme.styleText(did, 17 * scale, 400, "onSurfaceVariant");
            who.setTextColor(accent);
            caption.setTextColor(muted);
            caption.setTypeface(Typeface.MONOSPACE);
            caption.setLetterSpacing(0.22f);
            did.setTextColor(muted);
            did.setLineSpacing(ksTheme.px(4), 1f);
            answered.setLineSpacing(ksTheme.px(4), 1f);
            rule.setBackgroundColor(dark ? 0x26FFFFFF : 0x1F000000);
            // A panel of the skin's own ground behind the words, so they read whatever shows through the backdrop.
            GradientDrawable panel = new GradientDrawable();
            panel.setColor(alpha(backdrop, 0.86f));
            panel.setCornerRadius(ksTheme.px(ksTheme.radiusCard()));
            content.setBackground(panel);
        }
        said.setTextColor(muted);
        answered.setTextColor(ink);
        emblem.invalidate();
        if (snow != null) snow.invalidate();
    }

    /** New words, a new speaker or a changed setting. */
    void refresh() {
        String command = c.command;
        String answer = c.answer;
        List<String> tools = c.tools;
        String lastTool = tools.isEmpty() ? "" : tools.get(tools.size() - 1);
        said.setText(command.isEmpty() ? "" : "“" + command + "”");
        said.setVisibility(command.isEmpty() ? GONE : VISIBLE);
        if (docked) {
            // Before there are words, the card says what the assistant is doing, so it is never an empty box.
            String state = c.state;
            String doing = "listening".equals(state) ? "Listening\u2026" : "processing".equals(state) ? "One moment\u2026" : "";
            boolean words = !answer.isEmpty() || !lastTool.isEmpty();
            answered.setText(!answer.isEmpty() ? answer : !lastTool.isEmpty() ? lastTool : doing);
            answered.setTextColor(words ? ink : muted);
            answered.setVisibility(words || !doing.isEmpty() ? VISIBLE : GONE);
            return;
        }
        answered.setText(answer);
        answered.setVisibility(answer.isEmpty() ? GONE : VISIBLE);
        StringBuilder lines = new StringBuilder();
        if (c.showTools) {
            for (String line : tools) {
                if (lines.length() > 0) lines.append('\n');
                lines.append("•  ").append(line);
            }
        }
        did.setText(lines.toString());
        did.setVisibility(lines.length() == 0 ? GONE : VISIBLE);
        // Who is speaking is only known once the request has been heard, so the name waits for words.
        boolean known = c.showSpeaker && c.nameAllowed && !c.matching && !command.isEmpty();
        who.setText(known ? (c.speaker.isEmpty() ? c.guestLabel : c.speaker) : "");
        who.setVisibility(known ? VISIBLE : INVISIBLE);
        restyleAccent();
    }

    /** The accent follows the speaker, so a new name recolours the instrument. */
    private void restyleAccent() {
        int before = accent;
        boolean dark = "dark".equals(c.theme) || (!"light".equals(c.theme) && ksTheme.isDark());
        String name = c.speaker;
        if (name.isEmpty()) accent = dark ? 0xFF9AA6B6 : 0xFF6E7A8C;
        else if (!c.warmFor.isEmpty() && name.equalsIgnoreCase(c.warmFor)) accent = dark ? 0xFFE6B98A : 0xFFB5733A;
        else accent = dark ? 0xFF4FD1E8 : 0xFF0E86A8;
        if (accent != before) who.setTextColor(accent);
    }

    /** The Christmas colours: a red, a green and a gold that sit well on both grounds. */
    private static final int[] FESTIVE = {0xFFE2574C, 0xFF4CAF7A, 0xFFE8B94A};
    private static final int GOLD = 0xFFE8B94A;

    private static int alpha(int color, float a) {
        return Color.argb(Math.round(255 * Math.max(0, Math.min(1, a))), Color.red(color), Color.green(color), Color.blue(color));
    }

    /**
     * The instrument: a core, an inner ring that moves with the answer, a dial of fine ticks that turns slowly and
     * quickens while thinking, and an outer ring that breathes with the speaker's voice. It never jumps: every
     * value eases toward its target, frame by frame.
     */
    private final class Emblem extends View {
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF box = new RectF();
        private final Path wave = new Path();
        private float lv, listen, think, speak, turn, sweep;
        /** The loudest recent level, so a quiet microphone or a quiet voice still fills the instrument. */
        private float peak = 0.15f;
        /** The level over the last second or so, newest first. The wave and the particles are drawn from it. */
        private final float[] heard = new float[72];
        private float sinceSample;
        private long last;
        private String lastCaption = "";
        private boolean broken;
        /** The neural net at the centre, in units of its reach: node 0 is the hub. */
        private final float[] NODE_X = {0.00f, -0.62f, 0.58f, -0.30f, 0.34f, -0.78f, 0.80f, 0.02f};
        private final float[] NODE_Y = {0.04f, -0.42f, -0.50f, 0.62f, 0.58f, 0.28f, 0.16f, -0.82f};
        private final int[] LINKS = {0, 1, 0, 2, 0, 3, 0, 4, 1, 5, 2, 6, 1, 7, 2, 7, 3, 5, 4, 6, 3, 4};
        /** The node at the top of the net, which becomes the star at Christmas. */
        private static final int TOP = 7;
        private final Path star = new Path();
        /** Where the same nodes go when the net gathers itself into a tree: star, two, three, two. */
        private final float[] TREE_X = {0.00f, -0.24f, 0.24f, -0.70f, 0.70f, -0.47f, 0.47f, 0.00f};
        private final float[] TREE_Y = {0.20f, -0.34f, -0.34f, 0.60f, 0.60f, 0.14f, 0.14f, -0.84f};
        private float tree;
        private final float[] px = new float[8];
        private final float[] py = new float[8];

        Emblem(Context context) {
            super(context);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            fill.setStyle(Paint.Style.FILL);
        }

        @Override protected void onDraw(Canvas canvas) {
            if (broken) return;
            try {
                paint(canvas);
            } catch (RuntimeException | LinkageError problem) {
                broken = true;          // stop drawing instead of ending the app
                c.fault("drawing the instrument", problem);
                return;
            }
            postInvalidateOnAnimation();
        }

        /** The level heard a while ago: 0 is now, 1 is the oldest kept. */
        private float heardAt(float age) {
            float at = Math.max(0, Math.min(1, age)) * (heard.length - 1);
            int low = (int) at;
            int high = Math.min(heard.length - 1, low + 1);
            return heard[low] + (heard[high] - heard[low]) * (at - low);
        }

        private void paint(Canvas canvas) {
            long now = SystemClock.uptimeMillis();
            boolean festive = c.festive;
            float dt = last == 0 ? 0.016f : Math.min(0.1f, (now - last) / 1000f);
            last = now;
            String state = c.state;
            float ease = Math.min(1, dt * 9);
            // Follow the level closely, measured against the loudest it has recently been.
            float raw = c.reactive ? Math.max(0, Math.min(1, c.level)) : 0;
            peak = Math.max(0.06f, Math.max(raw, peak - dt * 0.10f * peak));
            float loud = raw < 0.015f ? 0 : (float) Math.pow(Math.min(1, raw / peak), 0.8);
            lv += (loud - lv) * Math.min(1, dt * (loud > lv ? 40 : 18));
            // Sixty samples a second, whatever the screen's frame rate, so the ripple always travels at one speed.
            sinceSample += dt;
            while (sinceSample >= 1f / 60f) {
                sinceSample -= 1f / 60f;
                System.arraycopy(heard, 0, heard, 1, heard.length - 1);
                heard[0] = lv;
            }
            listen += (("listening".equals(state) ? 1 : 0) - listen) * ease;
            think += (("processing".equals(state) ? 1 : 0) - think) * ease;
            speak += (("responding".equals(state) ? 1 : 0) - speak) * ease;
            turn = (turn + dt * (5 + 70 * think)) % 360;
            sweep = (sweep + dt * 230) % 360;
            float breath = (float) (0.5 - 0.5 * Math.cos((now % 4200) / 4200.0 * Math.PI * 2));

            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            float r = Math.min(cx, cy) * 0.94f;
            float thin = docked ? Math.max(1.5f, ksTheme.px(1.7f)) : ksTheme.px(1.5f);
            float outer = r * (0.885f + 0.065f * listen * lv);
            float dial = r * 0.70f;
            float inner = r * (0.43f + 0.008f * breath + 0.10f * speak * lv + 0.03f * listen * lv);
            float core = r * (0.13f + 0.012f * breath + 0.05f * speak * lv);

            // A soft light behind the core.
            for (int i = 3; i >= 1; i--) {
                fill.setColor(alpha(accent, (0.05f + 0.05f * speak * lv + 0.03f * listen * lv) / i * 2));
                canvas.drawCircle(cx, cy, core * (1.6f + i * 0.9f), fill);
            }

            // The skin's own ground behind the instrument, so it reads whatever shows through the backdrop.
            if (!docked) {
                fill.setColor(alpha(ground, 0.90f));
                canvas.drawCircle(cx, cy, Math.min(cx, cy), fill);
            }

            // A halo around the inner ring, so it reads as a lit sphere. Brighter with either voice.
            float active = Math.max(listen, speak);
            for (int i = 4; i >= 1; i--) {
                stroke.setStrokeWidth(thin * i * (docked ? 2.2f : 5f));
                stroke.setColor(alpha(accent, (0.035f + 0.09f * active * lv + 0.02f * breath) / i * 2.2f));
                canvas.drawCircle(cx, cy, inner, stroke);
            }

            // Four cardinal marks outside the outer ring.
            if (!docked) {
                stroke.setStrokeWidth(thin);
                stroke.setColor(alpha(steel, 0.8f));
                canvas.drawLine(cx, cy - r, cx, cy - r * 0.955f, stroke);
                canvas.drawLine(cx, cy + r, cx, cy + r * 0.955f, stroke);
                canvas.drawLine(cx - r, cy, cx - r * 0.955f, cy, stroke);
                canvas.drawLine(cx + r, cy, cx + r * 0.955f, cy, stroke);
            }

            // The outer ring: steady, and lit by the speaker's voice while listening.
            stroke.setStrokeWidth(thin);
            stroke.setColor(alpha(steel, 0.55f));
            canvas.drawCircle(cx, cy, outer, stroke);
            if (listen > 0.02f) {
                // A wide soft glow and a fine bright line, never a heavy band.
                stroke.setStrokeWidth(thin * (5f + 7f * lv));
                stroke.setColor(alpha(accent, listen * lv * 0.16f));
                canvas.drawCircle(cx, cy, outer, stroke);
                stroke.setStrokeWidth(thin * (1.4f + 1.4f * lv));
                stroke.setColor(alpha(accent, listen * (0.35f + 0.6f * lv)));
                canvas.drawCircle(cx, cy, outer, stroke);
            }

            // The dial: fine ticks, every fourth longer, turning slowly and quicker while thinking.
            if (!docked) {
                canvas.save();
                canvas.rotate(turn, cx, cy);
                stroke.setStrokeWidth(thin * 0.8f);
                for (int i = 0; i < 48; i++) {
                    boolean major = i % 4 == 0;
                    stroke.setColor(alpha(steel, major ? 0.75f : 0.32f));
                    canvas.drawLine(cx, cy - dial, cx, cy - dial + r * (major ? 0.075f : 0.04f), stroke);
                    if (major && festive) {
                        // A ring of fairy lights: one on each long tick, each twinkling at its own pace.
                        int bulb = FESTIVE[(i / 4) % 3];
                        float glow = (float) (0.55 + 0.45 * Math.sin(now / 520.0 + i * 1.9));
                        fill.setColor(alpha(bulb, 0.22f * glow));
                        canvas.drawCircle(cx, cy - dial - r * 0.035f, thin * 5.2f, fill);
                        fill.setColor(alpha(bulb, 0.45f + 0.55f * glow));
                        canvas.drawCircle(cx, cy - dial - r * 0.035f, thin * 2.1f, fill);
                    }
                    canvas.rotate(7.5f, cx, cy);
                }
                canvas.restore();
            }

            // Thinking: one arc sweeps the outer ring like a clock hand, with a fainter one opposite.
            if (think > 0.02f) {
                box.set(cx - outer, cy - outer, cx + outer, cy + outer);
                stroke.setStrokeWidth(thin * 2.6f);
                stroke.setColor(alpha(accent, think));
                canvas.drawArc(box, sweep, 64, false, stroke);
                stroke.setColor(alpha(accent, think * 0.35f));
                canvas.drawArc(box, sweep + 180, 28, false, stroke);
            }

            // The inner ring: the voice of the answer.
            stroke.setStrokeWidth(thin * (1.3f + 1.6f * speak * lv));
            stroke.setColor(alpha(accent, 0.55f + 0.45f * speak));
            canvas.drawCircle(cx, cy, inner, stroke);

            // Either voice: a field of fine particles. Each one is lifted by what was heard a moment ago, the newest
            // sound at the centre and older sound further out, so every syllable ripples outward. Silence is flat.
            if (active > 0.02f && !docked) {
                float span = r * 0.98f, swing = r * 0.34f;
                for (int layer = 0; layer < 3; layer++) {
                    int tint = layer == 1 ? (festive ? GOLD : second) : accent;
                    for (int i = 0; i <= 72; i++) {
                        float u = i / 72f;
                        float window = (float) Math.sin(Math.PI * u);
                        float jitter = ((i * 37 + layer * 17) % 11) / 11f;
                        float was = heardAt(Math.abs(u - 0.5f) * 2f);
                        float x = cx - span + 2 * span * u;
                        float y = cy + (float) Math.sin(u * (9 + layer * 4) + layer * 2.1) * swing * was * window * (0.5f + 0.9f * jitter);
                        fill.setColor(alpha(tint, active * window * (0.10f + 0.15f * jitter + 0.75f * was)));
                        canvas.drawCircle(x, y, thin * (0.55f + 0.9f * jitter), fill);
                    }
                }
            }

            // Speaking: a fine waveform through the centre. Its shape stands still and its height is the answer's
            // own loudness, newest at the centre, so it swells and falls with each word and tapers at the ring.
            if (speak > 0.02f && !docked) {
                wave.rewind();
                float half = inner * 0.86f, amp = inner * 0.62f;
                for (int i = 0; i <= 64; i++) {
                    float u = i / 64f;
                    float x = cx - half + 2 * half * u;
                    float window = (float) Math.sin(Math.PI * u);
                    float was = heardAt(Math.abs(u - 0.5f) * 0.9f);
                    float y = cy + (float) (Math.sin(u * 21.0) * 0.7 + Math.sin(u * 47.0 + 1.3) * 0.3) * amp * was * window;
                    if (i == 0) wave.moveTo(x, y);
                    else wave.lineTo(x, y);
                }
                stroke.setStrokeWidth(thin * 1.4f);
                stroke.setColor(alpha(ink, speak * 0.9f));
                canvas.drawPath(wave, stroke);
            }

            // The centre: a small neural net. Nodes drift a little, links glow, and signals run along the links,
            // slowly at rest and quickly while thinking. Docked, there is only room for a single core.
            if (docked) {
                // Small, so it is drawn boldly: a lit disc that brightens with the voice, and a solid core.
                fill.setColor(alpha(accent, 0.14f + 0.30f * active * lv + 0.20f * think * breath));
                canvas.drawCircle(cx, cy, inner, fill);
                fill.setColor(accent);
                canvas.drawCircle(cx, cy, core * 1.5f, fill);
            } else {
                float reach = inner * 0.80f;
                float calm = 1f - 0.45f * speak;
                float glide = (festive && c.merry ? 1f : 0f) - tree;
                tree += glide * Math.min(1, dt * 2.2f);
                if (tree > 0.02f) {
                    // The trunk grows in under the tree.
                    stroke.setStrokeWidth(thin * 3.2f);
                    stroke.setColor(alpha(0xFF9A6B3F, tree * calm));
                    canvas.drawLine(cx, cy + 0.62f * reach, cx, cy + (0.62f + 0.24f * tree) * reach, stroke);
                    stroke.setStrokeWidth(thin * 0.9f);
                }
                for (int i = 0; i < NODE_X.length; i++) {
                    double t = now / 1700.0 + i * 1.7;
                    float still = 1f - 0.8f * tree;         // a tree holds its shape
                    px[i] = cx + (NODE_X[i] + (TREE_X[i] - NODE_X[i]) * tree + 0.035f * still * (float) Math.sin(t)) * reach;
                    py[i] = cy + (NODE_Y[i] + (TREE_Y[i] - NODE_Y[i]) * tree + 0.035f * still * (float) Math.cos(t * 1.3)) * reach;
                }
                stroke.setStrokeWidth(thin * 0.9f);
                for (int e = 0; e < LINKS.length; e += 2) {
                    int from = LINKS[e], to = LINKS[e + 1];
                    stroke.setColor(alpha(tree > 0.5f ? FESTIVE[1] : festive ? GOLD : e % 4 == 0 ? accent : second, calm * (0.30f + 0.35f * think + 0.35f * tree)));
                    canvas.drawLine(px[from], py[from], px[to], py[to], stroke);
                    // One signal per link, each on its own beat.
                    float beat = (float) ((now / (2600.0 - 1900.0 * think) + e * 0.137) % 1.0);
                    fill.setColor(alpha(ink, calm * (0.18f + 0.82f * think) * (float) Math.sin(Math.PI * beat)));
                    canvas.drawCircle(px[from] + (px[to] - px[from]) * beat, py[from] + (py[to] - py[from]) * beat, thin * 1.3f, fill);
                }
                for (int i = 0; i < NODE_X.length; i++) {
                    float size = core * (i == 0 ? 0.40f : 0.22f) * (1f + 0.5f * speak * lv + 0.25f * listen * lv + 0.08f * breath);
                    int tone = festive ? (i == 0 ? (tree > 0.5f ? FESTIVE[0] : accent) : FESTIVE[i % 3]) : i % 3 == 1 ? second : accent;
                    fill.setColor(alpha(tone, 0.22f * calm));
                    canvas.drawCircle(px[i], py[i], size * 2.4f, fill);
                    if (festive && i == TOP) {
                        // The topmost node is the star.
                        star.rewind();
                        float big = size * 2.5f, small = big * 0.42f;
                        for (int k = 0; k < 10; k++) {
                            double turnBy = -Math.PI / 2 + k * Math.PI / 5;
                            float reachOut = k % 2 == 0 ? big : small;
                            float sx = px[i] + reachOut * (float) Math.cos(turnBy), sy = py[i] + reachOut * (float) Math.sin(turnBy);
                            if (k == 0) star.moveTo(sx, sy);
                            else star.lineTo(sx, sy);
                        }
                        star.close();
                        fill.setColor(alpha(GOLD, calm));
                        canvas.drawPath(star, fill);
                        continue;
                    }
                    fill.setColor(alpha(tone, calm));
                    canvas.drawCircle(px[i], py[i], size, fill);
                }
            }

            if (!docked) {
                String want = "listening".equals(state) ? "LISTENING" : "processing".equals(state) ? "ONE MOMENT" : "";
                if (!want.equals(lastCaption)) {
                    lastCaption = want;
                    final String text = want;
                    caption.post(() -> caption.setText(text));      // never change a layout while drawing
                }
            }
        }
    }

    /**
     * Snow falling behind the instrument and the words. Slow and sparse, a little brighter with the voice. It
     * only draws, and only keeps itself animating, while seasonal touches are on.
     */
    private final class Snow extends View {
        private static final int FLAKES = 64;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float[] x = new float[FLAKES], y = new float[FLAKES], size = new float[FLAKES], fall = new float[FLAKES], sway = new float[FLAKES];
        private boolean placed, broken;
        private long last;

        Snow(Context context) {
            super(context);
            paint.setStyle(Paint.Style.FILL);
        }

        @Override protected void onDraw(Canvas canvas) {
            if (broken || !c.festive) {
                last = 0;
                return;
            }
            try {
                fall(canvas);
            } catch (RuntimeException | LinkageError problem) {
                broken = true;
                c.fault("drawing the snow", problem);
                return;
            }
            postInvalidateOnAnimation();
        }

        private void fall(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            if (w == 0 || h == 0) return;
            if (!placed) {
                placed = true;
                long seed = 20261225L;
                for (int i = 0; i < FLAKES; i++) {
                    seed = seed * 6364136223846793005L + 1442695040888963407L;
                    x[i] = ((seed >>> 33) % 10000) / 10000f;
                    seed = seed * 6364136223846793005L + 1442695040888963407L;
                    y[i] = ((seed >>> 33) % 10000) / 10000f;
                    seed = seed * 6364136223846793005L + 1442695040888963407L;
                    float depth = ((seed >>> 33) % 1000) / 1000f;      // near flakes are larger, brighter and faster
                    size[i] = 0.9f + 2.3f * depth;
                    fall[i] = 0.035f + 0.075f * depth;
                    sway[i] = i * 2.399f;
                }
            }
            long now = SystemClock.uptimeMillis();
            float dt = last == 0 ? 0.016f : Math.min(0.1f, (now - last) / 1000f);
            last = now;
            boolean dark = "dark".equals(c.theme) || (!"light".equals(c.theme) && ksTheme.isDark());
            int flake = dark ? 0xFFFFFFFF : 0xFF7F93AD;
            float lift = c.reactive ? Math.max(0, Math.min(1, c.level)) : 0;
            for (int i = 0; i < FLAKES; i++) {
                y[i] += fall[i] * dt;
                if (y[i] > 1.03f) y[i] -= 1.06f;
                float drift = (float) Math.sin(now / 2300.0 + sway[i]) * 0.012f;
                float depth = (size[i] - 0.9f) / 2.3f;
                paint.setColor(alpha(flake, 0.16f + 0.42f * depth + 0.15f * lift));
                canvas.drawCircle((x[i] + drift) * w, y[i] * h, ksTheme.px(size[i]), paint);
            }
        }
    }
}
