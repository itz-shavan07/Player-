# Lyrics Vault — UX Interaction Specification

**Target:** Android 15 phone-first layout  
**Iteration:** Premium interaction and layout pass  
**Status:** Implemented on feature branch; CI and physical-device QA pending.

## 1. Home screen hierarchy
1. App identity and settings action remain in the top app bar.
2. Search field is the first content element below the app bar.
3. Hero / library access card follows the search field.
4. Recent or matching tracks appear below the hero.
5. Mini-player sits immediately above the bottom navigation while a track is active.

Search filters local track title, artist and album metadata. The dedicated Search destination remains available for a focused search experience.

## 2. Typography
- User-selectable app text scale: 85%, 90%, 95%, 100%, 105%, 110%, 115%, 120%, 125%.
- Default: 100%.
- Setting is stored locally and multiplies the device font scale rather than replacing accessibility settings.
- QA must check text wrapping, button labels and song titles at the smallest and largest scale.

## 3. Player interaction
- Tapping the mini-player opens Now Playing with a short fade, slide and scale transition.
- Main Play/Pause control uses a spring press response.
- Artwork stays square, crops consistently, cross-fades when it changes and uses a restrained animated halo while playback is active.
- Artwork swipe left/right changes track; this must be verified against horizontal scrolling and accessibility behavior.
- Playback speed choices: 0.5×, 0.75×, 1×, 1.25×, 1.5×, 1.75× and 2×. Last selected speed is stored on device.
- Existing shuffle, repeat, seek, previous/next and queue controls remain.

## 4. Queue interaction
- Queue items are displayed in a bottom sheet.
- Drag handle moves an item up/down within the queue.
- Remove and Clear actions remain available.
- QA must verify that the currently playing item remains correct after reordering and that the queue survives sheet dismissal.

## 5. Motion and accessibility
- Screen switching: short fade/vertical slide.
- Mini-player expansion: subtle fade/scale/vertical movement.
- Primary play control: spring press feedback.
- Artwork halo: only visible while playing and motion effects are enabled.
- Reduced-motion setting disables custom motion.
- Touch targets, TalkBack labels, font scaling and contrast require physical-device verification.

## 6. Performance and artwork
- Artwork decoding is downsampled to a bounded preview dimension before rendering.
- Artwork replacement uses a short cross-fade.
- Full-screen blur and halo effects must be checked on Android 15 for frame drops, heat and battery impact. Provide reduced-motion and blur-off fallbacks.

## 7. Android 15 acceptance checklist
- [ ] Home search field appears above the hero card and filters tracks correctly.
- [ ] Search field remains usable with the keyboard open.
- [ ] Text scale persists after app restart and does not clip controls.
- [ ] Mini-player opens Now Playing and closes correctly.
- [ ] Play/Pause, seek, previous/next, shuffle and repeat work.
- [ ] Playback speed changes actual audio speed and persists after restart.
- [ ] Queue drag reorder, remove and clear work without changing the wrong current track.
- [ ] Artwork loads for files with and without embedded artwork.
- [ ] Artwork halo and transitions respect Reduced Motion.
- [ ] Notification, lock-screen, audio focus and background playback work.
- [ ] No crash on permission denial or revocation.
