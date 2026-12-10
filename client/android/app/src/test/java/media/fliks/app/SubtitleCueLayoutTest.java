package media.fliks.app;

import static org.junit.Assert.assertEquals;

import androidx.media3.common.text.Cue;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class SubtitleCueLayoutTest {
    private static Cue cue(String text, float line) {
        return new Cue.Builder().setText(text).setLine(line, Cue.LINE_TYPE_FRACTION).build();
    }

    @Test
    public void byLine_ordersTopCuesByOriginalLine() {
        List<Cue> sorted = SubtitleCueLayout.byLine(
                Arrays.asList(cue("c", 0.30f), cue("a", 0.05f), cue("b", 0.15f)));
        assertEquals("a", sorted.get(0).text.toString());
        assertEquals("b", sorted.get(1).text.toString());
        assertEquals("c", sorted.get(2).text.toString());
    }
}
