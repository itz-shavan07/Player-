# Lyrics Vault Design System

## Visual direction
Premium cinematic music experience: deep graphite/obsidian canvas, restrained glass surfaces, album-art colour atmosphere and warm metallic accents. The design borrows interaction principles observed in DUO-Tube while retaining original Lyrics Vault visuals and code.

## Theme catalog
Obsidian Gold (default), Mint, Ocean, Violet, Sunset, Rose, Lime, Royal Amethyst, Emerald Elite, Burgundy Luxe, Titanium and Neon Pulse. Each palette has dark/light accent pairs. AMOLED mode uses true black surfaces. System theme follows device preference.

## Typography
Initial recommendation: Plus Jakarta Sans for Latin UI, Noto Sans for Devanagari fallback and a user-selectable System option. Planned optional families: Inter, Manrope, DM Sans and a restrained display serif for headings. Font files are not bundled until license and glyph coverage are verified. All font choices must preserve Hindi glyph fallback and accessibility scaling.

## Motion
- Press response: subtle spring scale/ripple.
- Bottom navigation: floating dock with active tab expansion and label reveal.
- Navigation: brief fade/slide using emphasized easing.
- Player: album artwork transitions, play/pause morph, seek interaction feedback, queue sheet animation.
- Library: shimmer placeholders while loading.
- Lyrics (Phase 3): current-line emphasis and smooth scroll, optional word timing highlight.
- Floating quick actions are contextual and dismissible, not permanent obstructions.
- Standard / Reduced / Off motion preference must be supported before release.

## Blur and glass
Use blur sparingly for artwork ambience, mini-player surfaces and overlays. Always add a dark/light scrim and provide a flat-color fallback. Do not continuously animate large full-screen blur layers; measure GPU and battery costs. Prefer translucent tonal surfaces over blur where platform/device performance is constrained.

## Icons
Use Material Symbols Rounded by default where appropriate, with a consistent stroke/filled state. Keep icons semantically labelled and use the same size/weight grid. Original Lyrics Vault brand glyphs should be authored separately. Third-party icons require individual license and attribution checks.

## Layout tokens
4dp base grid; 20-24dp page gutters; 8/12/16/24/32dp spacing; 48dp minimum touch targets; 20-24dp standard icons; 16/22/28dp card radii; mini-player around 68dp; navigation dock around 64dp plus safe-area inset.


## Interaction and layout refinements — December 2026
- Home search is placed at the top of the Home content, before the hero card, and filters the local library immediately.
- App typography supports a persisted 85%–125% text scale. The scale is applied through Compose density so text remains responsive to the system's accessibility font scale.
- Destination changes use short fade/slide transitions; the Now Playing surface uses a subtle scale/slide expansion from the mini-player.
- Primary playback touch feedback uses a spring press response. Reduced-motion mode disables custom motion.
- While audio is playing, the Now Playing artwork receives a restrained animated halo; the artwork itself remains stable for readability.
- Artwork loads are downsampled to a bounded preview size and cross-fade into place to reduce memory spikes and visual popping.
- Queue rows can be reordered using the drag handle. Playback speed is available in Now Playing (0.5×–2×) and remembered locally.
- Home and Now Playing layouts must be checked on compact Android 15 screens, large text settings and edge-to-edge system bars before release.
