package art.arcane.auram.books;

import io.netty.buffer.Unpooled;
import io.netty.handler.codec.EncoderException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.Assert.*;

public class LibraryTest {
    @Test
    public void catalogDistinguishesEditionsAndLimitsDiscoveryAndGrants() {
        String source = """
                [
                  {"chapter":"A","skill":"test:one","item":"patchouli:guide_book","patchouli":"test:first"},
                  {"chapter":"B","skill":"test:two","item":"patchouli:guide_book","patchouli":"test:second"},
                  {"chapter":"B","skill":"test:two","item":"modonomicon:modonomicon","modonomicon":"test:third"},
                  {"chapter":"C","skill":"test:three","item":"test:fallback"}
                ]
                """;
        JournalGuides.install(new ByteArrayInputStream(source.getBytes(StandardCharsets.UTF_8)),
                player -> true, (player, skill) -> false);
        assertTrue(JournalGuides.resetPending(null));
        var guides = JournalGuides.guides();
        assertEquals(4, guides.size());
        var first = guides.get(0);
        var second = guides.get(1);
        var third = guides.get(2);
        assertNotEquals(first.key(), second.key());
        assertEquals(second, JournalGuides.match(first.item(), second.tag()));
        assertNull(JournalGuides.match(first.item(), null));
        assertEquals(third, JournalGuides.match(third.item(), third.tag()));
        assertNull(JournalGuides.match(third.item(), second.tag()));
        assertEquals(guides.get(3), JournalGuides.match(guides.get(3).item(), first.tag()));
        assertTrue(JournalGuides.earned(guides, chapter -> false, skill -> false).isEmpty());
        assertEquals(List.of(first, second, third), JournalGuides.earned(guides,
                chapter -> chapter == 10, second.skill()::equals));
        assertEquals(List.of(third), JournalGuides.granted(Set.of(second.skill()), guide -> guide != second));
        assertTrue(JournalGuides.granted(Set.of(), guide -> true).isEmpty());
    }

    @Test
    public void resetIsScopedToOnePlayerAndKeepsPriorSaveSnapshotsIntact() {
        var owner = UUID.randomUUID();
        var other = UUID.randomUUID();
        var players = new CompoundTag();
        var books = new CompoundTag();
        books.putBoolean("copied", true);
        players.put(owner.toString(), books);
        players.put(other.toString(), books.copy());
        var original = new CompoundTag();
        original.put("players", players);
        var library = BookLibrary.load(original.copy());
        var snapshot = library.save(new CompoundTag());
        library.reset(owner);
        assertTrue(library.isDirty());
        var reloaded = BookLibrary.load(library.save(new CompoundTag()));
        var remaining = reloaded.save(new CompoundTag()).getCompound("players");
        assertEquals(Set.of(other.toString()), remaining.getAllKeys());
        assertEquals(books, remaining.getCompound(other.toString()));
        assertEquals(original, snapshot);
    }

    @Test
    public void staleTokensAndReplacedTomeMembersCannotEditTheCurrentCopy() {
        var sessions = new HashMap<ServerGamePacketListenerImpl, BookNetwork.EditSession>();
        var address = new CarriedBooks.Address("charm", 0, "manual");
        var member = new CompoundTag();
        var book = new CarriedBooks.Owned(address, null, member, null, null, null);
        var session = new BookNetwork.EditSession(42, book);
        sessions.put(null, session);
        assertNull(BookNetwork.EditSession.take(sessions, null, 41));
        assertSame(session, BookNetwork.EditSession.take(sessions, null, 42));
        assertNull(BookNetwork.EditSession.take(sessions, null, 42));
        assertTrue(book.isSameCopy(book));
        assertFalse(book.isSameCopy(null));
        assertFalse(book.isSameCopy(new CarriedBooks.Owned(address, null, member.copy(), null, null, null)));
        assertNull(CarriedBooks.resolve(null, new CarriedBooks.Address("", -1, "")));
    }

    @Test
    public void carriedOpenUsesTheOriginalFieldOrderAndLimits() {
        var data = new FriendlyByteBuf(Unpooled.buffer());
        try {
            var address = new CarriedBooks.Address("belt", 135, "test:edition");
            var request = new BookNetwork.Open(73L, address, "a".repeat(64));
            request.write(data);
            assertEquals(73L, data.readLong());
            assertEquals("belt", data.readUtf());
            assertEquals(135, data.readVarInt());
            assertEquals("test:edition", data.readUtf());
            assertEquals(request.key(), data.readUtf());
            assertFalse(data.isReadable());
            data.readerIndex(0);
            assertEquals(request, BookNetwork.Open.read(data));
            assertThrows(EncoderException.class, () -> new BookNetwork.Open(73, address, "b".repeat(65)).write(data));
        } finally {
            data.release();
        }
    }
}
