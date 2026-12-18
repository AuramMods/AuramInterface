package art.arcane.auram.books;

import com.google.gson.Gson;
import com.mojang.logging.LogUtils;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.LongPredicate;
import java.util.function.Predicate;

public final class JournalGuides {
    private static final String PATCHOULI = "patchouli:book";
    private static final String MODONOMICON = "modonomicon:book_id";
    private record Catalog(Map<String, Guide> byIdentity, List<Guide> ordered, Predicate<ServerPlayer> pending,
                           BiPredicate<ServerPlayer, ResourceLocation> skillXp) {}

    private static Catalog catalog = new Catalog(Map.of(), List.of(), player -> false, (player, skill) -> false);

    private JournalGuides() {}

    public static void install(InputStream stream, Predicate<ServerPlayer> resetPending,
                               BiPredicate<ServerPlayer, ResourceLocation> hasSkillXp) {
        var entries = load(stream);
        catalog = new Catalog(entries, List.copyOf(entries.values()), resetPending, hasSkillXp);
    }

    static boolean resetPending(ServerPlayer player) {
        return catalog.pending().test(player);
    }

    static Guide match(ItemStack stack) {
        return match(ForgeRegistries.ITEMS.getKey(stack.getItem()), stack.getTag());
    }

    static Guide match(ResourceLocation item, CompoundTag tag) {
        var exact = catalog.byIdentity().get(identity(item, tag));
        return exact == null && tag != null ? catalog.byIdentity().get(identity(item, null)) : exact;
    }

    static List<Guide> guides() {
        return catalog.ordered();
    }

    static List<Guide> granted(Set<ResourceLocation> skills, Predicate<Guide> installed) {
        return guides().stream().filter(guide -> skills.contains(guide.skill())).filter(installed).toList();
    }

    private static String identity(ResourceLocation item, CompoundTag tag) {
        return item + "|" + (tag == null ? "" : tag.getString(PATCHOULI))
                + "|" + (tag == null ? "" : tag.getString(MODONOMICON));
    }

    private static Map<String, Guide> load(InputStream stream) {
        var guides = new LinkedHashMap<String, Guide>();
        try (stream) {
            if (stream == null) throw new IllegalStateException("Missing Journal guide catalog");
            var entries = new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), Definition[].class);
            for (var entry : entries) {
                var item = new ResourceLocation(entry.item());
                var tag = new CompoundTag();
                if (entry.patchouli() != null) tag.putString(PATCHOULI, entry.patchouli());
                if (entry.modonomicon() != null) tag.putString(MODONOMICON, entry.modonomicon());
                String source = entry.patchouli() != null ? entry.patchouli()
                        : entry.modonomicon() != null ? entry.modonomicon() : entry.item();
                String mod = entry.mod() == null ? new ResourceLocation(source).getNamespace() : entry.mod();
                var guide = new Guide(item, tag, mod, Long.parseUnsignedLong(entry.chapter(), 16),
                        new ResourceLocation(entry.skill()), CarriedBooks.key(item, tag));
                if (guides.putIfAbsent(identity(item, tag), guide) != null) {
                    throw new IllegalArgumentException("Duplicate Journal guide " + source);
                }
            }
        } catch (IOException | RuntimeException error) {
            LogUtils.getLogger().error("Could not load the Journal guide catalog", error);
        }
        return guides;
    }

    record Guide(ResourceLocation item, CompoundTag tag, String mod, long chapter, ResourceLocation skill, String key) {
        boolean installed() {
            return ModList.get().isLoaded(mod) && ForgeRegistries.ITEMS.containsKey(item);
        }

        ItemStack template() {
            if (!installed()) return ItemStack.EMPTY;
            ItemStack stack = new ItemStack(ForgeRegistries.ITEMS.getValue(item));
            if (!tag.isEmpty()) stack.setTag(tag.copy());
            return stack;
        }
    }

    static List<Guide> earned(ServerPlayer player, List<Guide> candidates) {
        return earned(candidates, chapter -> questStarted(player, chapter), skill -> hasSkillXp(player, skill));
    }

    static List<Guide> earned(List<Guide> candidates, LongPredicate started, Predicate<ResourceLocation> hasXp) {
        var result = new ArrayList<Guide>();
        var unlocked = new HashMap<Long, Boolean>();
        for (var guide : candidates) {
            if (unlocked.computeIfAbsent(guide.chapter(), chapter -> started.test(chapter) || hasXp.test(guide.skill()))) {
                result.add(guide);
            }
        }
        return result;
    }

    private static boolean questStarted(ServerPlayer player, long chapter) {
        return ModList.get().isLoaded("ftbquests") && QuestProgress.started(player, chapter);
    }

    private static boolean hasSkillXp(ServerPlayer player, ResourceLocation skill) {
        return ModList.get().isLoaded("adapt") && catalog.skillXp().test(player, skill);
    }

    private static final class QuestProgress {
        static boolean started(ServerPlayer player, long chapterId) {
            var file = ServerQuestFile.INSTANCE;
            if (file == null) return false;
            var chapter = file.getChapter(chapterId);
            if (chapter == null) return false;
            var team = TeamData.get(player);
            if (team == null) return false;
            return team.isStarted(chapter) || team.isCompleted(chapter)
                    || chapter.getQuests().stream().anyMatch(quest -> team.isStarted(quest) || team.isCompleted(quest));
        }
    }

    private record Definition(String chapter, String skill, String item, String patchouli, String modonomicon,
                              String mod) {}
}
