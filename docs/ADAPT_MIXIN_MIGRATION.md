# Adapt presentation hooks

`AdaptHookCheckTest` compares the hooks below to the pinned pack jar. The Core migration log tracks the original migration and the remaining HUD and Insight hooks.

### Kept

| Mixin | Target | Reason |
|---|---|---|
| `adapt/AdaptUiThemeMixin` | `UiTheme` | Replaces the light-tone token set and changes how skill accents tint the panel. Publishing a palette shaped like `UiTheme` would tie the API to its 29-field widget record. |
| `adapt/AdaptUiRampMixin` | `UiRamp` | Replaces the fallback page, ink, and leather ramps shared by widget painters. Its fixed array indices are private art recipe inputs, not semantic palette roles. |
| `adapt/AdaptThemeKitMixin` | `ThemeKit` | Recolors the page wash from the owner's skill color. Exposing the raw `'4'` and `'p'` sprite roles would make the kit's art encoding part of the API. |
| `adapt/AdaptTooltipPaletteMixin` | `KitScreen` | Temporarily replaces inline legacy colors for tooltip text, then restores the page's palette. The plain ARGB text hook cannot change these in-band colors without also recoloring the rest of the page. |
| `adapt/AdaptProgressColorsMixin` | `ProgressBar` | Sets the framed track and border and computes the fill against that track. A callback for `UiTheme` tokens alone cannot represent these distinct paint layers and their contrast rules. |
| `adapt/AdaptSkillAccentMixin` | `Palette` | Uses Auram's accent contrast against its custom page wash. This would belong with a semantic book palette rather than globally remapping skill colors used by other renderers. |
| `adapt/AdaptOverviewSearchMixin` | `TextField` | Applies overview-specific placeholder ink only while Auram redraws the native search control. A global placeholder override would affect unrelated forms. |
| `adapt/AdaptThemedBookMixin` | `ThemedBook` | Tints each sheet by its owning skill and relocates three types of decoration for the full-bleed viewport. The sheet and decoration calls share private book geometry. |
| `adapt/AdaptBookLayoutMixin` | `AdaptScreen` | Changes bounds in both solve and placement, keeps the snackbar inside the plate, and builds edge decorations for those bounds. A viewport rectangle alone would leave Adapt's size cap and reserved feedback area in place. |
| `adapt/AdaptBookClipMixin` | `KitScreen` | Overrides the opening offset and clips the live book but not Auram's offscreen capture. These are paired with Auram's own opening animation and capture coordinates. |
| `adapt/AdaptBookBandMixin` | `BandStage` | Lets band art cross the plate edge in the full-bleed book without dropping protected regions. The numeric insets are specific to the band fitter. |
| `adapt/AdaptBookDressingMixin` | `Dressing` | Lets page art cross the new plate edges while still respecting protected boxes. A viewport hook would not change the dresser's fit checks. |
| `adapt/AdaptOverviewPopoverMixin` | `Popover` | Positions and sizes the native popup below Auram's top bar only in the overview. The active viewport depends on Auram's own UI state. |
| `adapt/AdaptBookScreenMixin` | `MinecraftUiScreen` | Uses native `GuiGraphics` and two mouse-input modes while Auram captures and composites the opening frame. This is specific to Auram's Forge screen transition. |
| `adapt/AdaptScreenMixin` | `AdaptScreen` | Replaces the overview control placement with Auram's live skill tree layout. A general placement hook would have to expose mutable native controls. |
| `adapt/AdaptOverviewKitMixin` | `KitScreen` | Draws the native controls into Auram's in-world overview, while retaining the original UI's input and tooltip state. It no longer handles dark render tracking. |
| `adapt/AdaptScreenAccess` | `AdaptScreen` | Opens a skill through Adapt's internal router from Auram's external tree. Publishing that router would also expose navigation and screen ownership internals. |
| `adapt/AdaptSkillsAccess` | `SkillsScreen` | Reuses the exact native list after overview search and visibility filtering. Returning that private list as a public view would expose UI state beyond the catalog. |
| `adapt/AdaptSkillProgressionMixin` | `SkillScreen` | Applies Auram's reveal rules as Adapt rebuilds visible groups and opts into a fourth card only on the wide page. A general catalog filter would also affect other catalog consumers. |
