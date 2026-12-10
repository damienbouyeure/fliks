package media.fliks.app;

import android.text.Layout;
import android.text.SpannableStringBuilder;

import androidx.annotation.OptIn;
import androidx.media3.common.text.Cue;
import androidx.media3.common.util.UnstableApi;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Places text cues against the player's top and bottom margins. */
@OptIn(markerClass = UnstableApi.class)
final class SubtitleCueLayout {
    private static final float TOP_BLOCK_WIDTH = 0.9f;

    private SubtitleCueLayout() {}

    /** Bottom cues pinned to a line (SSA, tx3g) bypass the bottom padding, so they are
     *  re-anchored against the margin; top cues become one block so they can't overlap. */
    static List<Cue> place(List<Cue> cues, float topMargin, float bottomMargin) {
        List<Cue> out = new ArrayList<>(cues.size());
        List<Cue> top = new ArrayList<>();
        for (Cue c : cues) {
            if (isTop(c)) top.add(c);
            else out.add(placedBottom(c, bottomMargin));
        }
        if (!top.isEmpty()) out.add(topBlock(top, topMargin));
        return out;
    }

    private static Cue placedBottom(Cue c, float bottomMargin) {
        boolean pinnedBottom = c.line != Cue.DIMEN_UNSET
                && (c.lineType == Cue.LINE_TYPE_FRACTION ? c.line > 0.6f : c.line < 0);
        if (!pinnedBottom) return c;
        return c.buildUpon().setLine(1f - bottomMargin, Cue.LINE_TYPE_FRACTION)
                .setLineAnchor(Cue.ANCHOR_TYPE_END).build();
    }

    /** One centered block in original line order, wrapped inside the screen width. */
    private static Cue topBlock(List<Cue> top, float topMargin) {
        SpannableStringBuilder text = new SpannableStringBuilder();
        for (Cue c : byLine(top)) {
            if (c.text == null) continue;
            if (text.length() > 0) text.append('\n');
            text.append(c.text);
        }
        return new Cue.Builder().setText(text)
                .setTextAlignment(Layout.Alignment.ALIGN_CENTER)
                .setPosition(0.5f).setPositionAnchor(Cue.ANCHOR_TYPE_MIDDLE)
                .setSize(TOP_BLOCK_WIDTH)
                .setLine(topMargin, Cue.LINE_TYPE_FRACTION)
                .setLineAnchor(Cue.ANCHOR_TYPE_START).build();
    }

    static List<Cue> byLine(List<Cue> cues) {
        List<Cue> sorted = new ArrayList<>(cues);
        sorted.sort(Comparator.comparingDouble(c -> c.line));
        return sorted;
    }

    static boolean isTop(Cue c) {
        if (c.line == Cue.DIMEN_UNSET) return false;
        return c.lineType == Cue.LINE_TYPE_FRACTION ? c.line < 0.4f : c.line >= 0;
    }
}
