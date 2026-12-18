package art.arcane.auram.client.menu;

import art.arcane.auram.client.menu.AuramMenu.Tab;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class MenuNavigationTest {
    @Test
    public void cyclesOnlyVisibleTabsAndRecoversFromAnUnavailableSelection() {
        assertArrayEquals(new Tab[]{Tab.SYSTEM, Tab.BOOKS, Tab.MAP, Tab.JOURNAL, Tab.SKILLS, Tab.SOCIAL,
                Tab.ADVANCEMENTS}, Tab.values());
        var vanilla = List.of(Tab.SYSTEM, Tab.BOOKS, Tab.ADVANCEMENTS);
        assertEquals(Tab.ADVANCEMENTS, Tab.BOOKS.next(vanilla, 1));
        assertEquals(Tab.SYSTEM, Tab.ADVANCEMENTS.next(vanilla, 1));
        assertEquals(Tab.ADVANCEMENTS, Tab.SYSTEM.next(vanilla, -1));
        assertEquals(Tab.SYSTEM, Tab.JOURNAL.next(vanilla, 1));
        assertEquals(Tab.ADVANCEMENTS, Tab.MAP.next(vanilla, -1));
        assertNull(Tab.SYSTEM.next(List.of(Tab.SYSTEM), 1));
    }
}
