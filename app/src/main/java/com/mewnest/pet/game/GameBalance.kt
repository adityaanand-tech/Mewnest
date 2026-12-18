package com.mewnest.pet.game

/**
 * Single source of truth for all tunable game, timing, and animation constants.
 * Pure Kotlin (no Android imports).
 */
object GameBalance {
    // Frame clock
    const val TARGET_FPS = 60
    const val MIN_FRAME_INTERVAL_NANOS = 1_000_000_000L / TARGET_FPS
    const val MAX_FRAME_DELTA_SECONDS = 0.05f

    // Idle breathing (body scaleY 1.0 to 1.04 over 2.5 s)
    const val BREATH_PERIOD_SECONDS = 2.5f
    const val BREATH_SCALE_MIN = 1.0f
    const val BREATH_SCALE_MAX = 1.04f
    const val HEAD_BREATH_BOB_UNITS = 1.8f

    // Eye blinking (every 3 to 5 s, 120 ms closed)
    const val BLINK_MIN_INTERVAL_SECONDS = 3.0f
    const val BLINK_MAX_INTERVAL_SECONDS = 5.0f
    const val BLINK_DURATION_SECONDS = 0.12f

    // Tail wag around pivot
    const val TAIL_WAG_PERIOD_SECONDS = 1.6f
    const val TAIL_WAG_HAPPY_PERIOD_SECONDS = 0.9f
    const val TAIL_WAG_AMPLITUDE_DEGREES = 10f
    const val TAIL_WAG_HAPPY_AMPLITUDE_DEGREES = 16f
    const val TAIL_WAG_SLOW_AMPLITUDE_DEGREES = 5f

    // Ear twitch (every 8 to 12 s)
    const val EAR_TWITCH_MIN_INTERVAL_SECONDS = 8.0f
    const val EAR_TWITCH_MAX_INTERVAL_SECONDS = 12.0f
    const val EAR_TWITCH_DURATION_SECONDS = 0.28f
    const val EAR_TWITCH_AMPLITUDE_DEGREES = 7f

    // Floating effects (zzz, heart, sweat, crumbs, sparkle)
    const val EFFECT_FLOAT_PERIOD_SECONDS = 2.2f
    const val EFFECT_FLOAT_RISE_UNITS = 10f

    // Roaming & walk speeds (dp/s)
    const val WALK_SPEED_HAPPY = 84f
    const val WALK_SPEED_NEUTRAL = 58f
    const val WALK_SPEED_HUNGRY = 42f
    const val WALK_SPEED_SLEEPY = 30f
    const val WALK_SPEED_SAD = 34f
    const val WALK_SPEED_ANGRY = 54f

    const val IDLE_PAUSE_MIN_SECONDS = 1.0f
    const val IDLE_PAUSE_MAX_SECONDS = 4.0f
    const val WALK_STEP_FREQUENCY_HZ = 4.8f
    const val WALK_BOB_AMPLITUDE_DP = 4.5f
    const val HAPPY_HOP_AMPLITUDE_DP = 9.0f
    const val ARRIVAL_THRESHOLD_DP = 2.0f

    // Playfield safe rectangle & perspective depth scaling
    const val PET_BASE_SIZE_DP = 136f
    const val ROAM_MARGIN_HORIZONTAL_DP = 72f
    const val ROAM_BAND_TOP_FRACTION = 0.42f
    const val ROAM_BAND_BOTTOM_FRACTION = 0.80f
    const val DEPTH_SCALE_MIN = 0.85f
    const val DEPTH_SCALE_MAX = 1.05f

    // Action durations (seconds)
    const val EATING_DURATION_SECONDS = 2.5f
    const val PETTING_DURATION_SECONDS = 1.5f
    const val CLEANING_DURATION_SECONDS = 2.0f
    const val PLAYING_PAUSE_SECONDS = 0.8f

    // Stats & decay (0..100, floor 10 in v1.0)
    const val STAT_MIN = 10f
    const val STAT_MAX = 100f
    const val INITIAL_STAT_VALUE = 85f

    const val LOW_STAT_THRESHOLD = 25f
    const val ANGRY_HAPPINESS_THRESHOLD = 15f
    const val HAPPY_STAT_THRESHOLD = 70f
    const val AUTO_SLEEP_ENERGY_THRESHOLD = 20f

    // Decay per hour while awake
    const val HUNGER_DECAY_AWAKE_PER_HOUR = 8f
    const val HAPPINESS_DECAY_AWAKE_PER_HOUR = 6f
    const val ENERGY_DECAY_AWAKE_PER_HOUR = 5f
    const val CLEANLINESS_DECAY_AWAKE_PER_HOUR = 4f

    // Decay / recovery per hour while sleeping
    const val HUNGER_DECAY_SLEEP_PER_HOUR = 3f
    const val HAPPINESS_DECAY_SLEEP_PER_HOUR = 2f
    const val ENERGY_RECOVERY_SLEEP_PER_HOUR = 12f
    const val CLEANLINESS_DECAY_SLEEP_PER_HOUR = 1f

    // Offline & persistence limits
    const val MAX_OFFLINE_DECAY_HOURS = 24L
    const val MAX_OFFLINE_DECAY_MILLIS = MAX_OFFLINE_DECAY_HOURS * 60L * 60L * 1000L
    const val AUTO_SAVE_INTERVAL_MILLIS = 10_000L

    // Interaction stat effects & cooldowns
    const val FOOD_TREAT_HUNGER_GAIN = 15f
    const val FOOD_TREAT_HAPPINESS_GAIN = 10f
    const val FOOD_TREAT_ENERGY_COST = 1f

    const val FOOD_KIBBLE_HUNGER_GAIN = 25f
    const val FOOD_KIBBLE_HAPPINESS_GAIN = 2f
    const val FOOD_KIBBLE_ENERGY_COST = 2f

    const val FOOD_FISH_HUNGER_GAIN = 40f
    const val FOOD_FISH_HAPPINESS_GAIN = 5f
    const val FOOD_FISH_ENERGY_COST = 2f

    const val PET_HAPPINESS_GAIN = 5f
    const val PET_COOLDOWN_MILLIS = 5_000L

    const val BALL_HAPPINESS_GAIN = 15f
    const val BALL_ENERGY_COST = 8f
    const val BALL_HUNGER_COST = 3f
    const val BALL_THROW_TIME_SCALE = 0.35f

    const val CLEAN_CLEANLINESS_GAIN = 40f
    const val CLEAN_SCRUB_THRESHOLD_DP = 90f

    // Background reminders
    const val REMINDER_CHECK_INTERVAL_MINUTES = 60L
    const val REMINDER_COOLDOWN_HOURS = 4L
    const val REMINDER_COOLDOWN_MILLIS = REMINDER_COOLDOWN_HOURS * 60L * 60L * 1000L

    // Input limits
    const val MAX_PET_NAME_LENGTH = 20
}
