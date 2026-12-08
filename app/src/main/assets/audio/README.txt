Wake Up — Background Music Slot
================================

Place your background music file in THIS directory (or app/src/main/res/raw/):
  app/src/main/assets/audio/wake.mp3
  (or app/src/main/res/raw/wake.mp3)

Also supports bg_music.mp3 (.ogg, .wav, .m4a).

How it works:
- wake.mp3 is automatically loaded offline and loops smoothly across exploration and story scenes.
- Gradually fades out to complete silence before/during phone calls and recordings.
- Remains completely silent while a phone recording plays.
- Gradually fades back in to its previous volume after each call ends, continuing seamlessly.
