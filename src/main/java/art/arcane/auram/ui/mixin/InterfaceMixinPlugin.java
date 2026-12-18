package art.arcane.auram.ui.mixin;

import art.arcane.auram.ui.compat.AdaptHookCheck;
import com.mojang.logging.LogUtils;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

import java.io.IOException;
import java.util.List;
import java.util.Set;

public final class InterfaceMixinPlugin implements IMixinConfigPlugin {
    private static final Set<String> SOFT_ADAPT_HOOKS = Set.of(
            "art.arcane.auram.ui.mixin.adapt.AdaptBookBandMixin",
            "art.arcane.auram.ui.mixin.adapt.AdaptBookClipMixin",
            "art.arcane.auram.ui.mixin.adapt.AdaptBookDressingMixin",
            "art.arcane.auram.ui.mixin.adapt.AdaptBookLayoutMixin",
            "art.arcane.auram.ui.mixin.adapt.AdaptBookScreenMixin",
            "art.arcane.auram.ui.mixin.adapt.AdaptOverviewKitMixin",
            "art.arcane.auram.ui.mixin.adapt.AdaptOverviewPopoverMixin",
            "art.arcane.auram.ui.mixin.adapt.AdaptOverviewSearchMixin",
            "art.arcane.auram.ui.mixin.adapt.AdaptProgressColorsMixin",
            "art.arcane.auram.ui.mixin.adapt.AdaptSkillAccentMixin",
            "art.arcane.auram.ui.mixin.adapt.AdaptThemedBookMixin",
            "art.arcane.auram.ui.mixin.adapt.AdaptThemeKitMixin",
            "art.arcane.auram.ui.mixin.adapt.AdaptTooltipPaletteMixin",
            "art.arcane.auram.ui.mixin.adapt.AdaptUiRampMixin",
            "art.arcane.auram.ui.mixin.adapt.AdaptUiThemeMixin");

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (targetClassName.startsWith("net.minecraft.") || targetClassName.startsWith("com.mojang.")) return true;
        try {
            var provider = MixinService.getService().getBytecodeProvider();
            if (mixinClassName.endsWith(".FtbScreenFocusAccess") || mixinClassName.endsWith(".FtbSocialLayoutMixin")) {
                provider.getClassNode("dev.ftb.mods.ftbteams.client.gui.MyTeamScreen");
            }
            if (mixinClassName.endsWith(".FtbJournalLayoutMixin")) {
                provider.getClassNode("dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen");
            }
            if (mixinClassName.endsWith(".ArchivedGuideScreenMixin")) {
                provider.getClassNode("art.arcane.witchery.Witchery");
                provider.getClassNode("art.arcane.adapt.api.AdaptApi");
            }
            if (mixinClassName.endsWith(".AdaptOverviewContrastMixin")) {
                provider.getClassNode("art.arcane.adapt.api.client.AdaptClientApi");
            }
            var target = provider.getClassNode(targetClassName);
            if (SOFT_ADAPT_HOOKS.contains(mixinClassName)) {
                String mismatch = AdaptHookCheck.mismatch(provider.getClassNode(mixinClassName),
                        target, InterfaceMixinPlugin::classNode);
                if (mismatch != null) {
                    LogUtils.getLogger().warn("Skipping {}: {}", mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1), mismatch);
                    return false;
                }
            }
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + targetClassName, e);
        }
    }

    private static ClassNode classNode(String name) {
        try {
            return MixinService.getService().getBytecodeProvider().getClassNode(name);
        } catch (ClassNotFoundException | IOException e) {
            return null;
        }
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String name, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String name, ClassNode node, String mixin, IMixinInfo info) {}
}
