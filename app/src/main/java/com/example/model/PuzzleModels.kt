package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonYellow

enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    fun opposite(): Direction = when (this) {
        UP -> DOWN
        DOWN -> UP
        LEFT -> RIGHT
        RIGHT -> LEFT
    }
}

data class GridPos(val col: Int, val row: Int) {
    operator fun plus(dir: Direction): GridPos = GridPos(col + dir.dx, row + dir.dy)
    operator fun minus(dir: Direction): GridPos = GridPos(col - dir.dx, row - dir.dy)
}

enum class NeonColor(val core: Color, val glow: Color) {
    CYAN(NeonCyan, Color(0x6600E5FF)),
    GREEN(NeonGreen, Color(0x662EFF5B)),
    YELLOW(NeonYellow, Color(0x66FFE600)),
    PINK(NeonPink, Color(0x66FF40B4)),
    PURPLE(NeonPurple, Color(0x66A855F7)),
    CORAL(NeonCoral, Color(0x66FF3B6B)),
    BLUE(NeonBlue, Color(0x662979FF)),
    EMERALD(NeonEmerald, Color(0x6612C956))
}

data class ArrowEntity(
    val id: Int,
    val cells: List<GridPos>,
    val direction: Direction,
    val color: NeonColor
) {
    val head: GridPos get() = cells.last()
    val tail: GridPos get() = cells.first()
}

enum class DifficultyTier(
    val displayName: String,
    val levelRange: IntRange,
    val accentColor: Color
) {
    EASY("Easy", 1..10, NeonGreen),
    NORMAL("Normal", 11..50, NeonCyan),
    MEDIUM("Medium", 51..200, NeonYellow),
    HARD("Hard", 201..500, NeonPink),
    EXPERT("Expert", 501..1000, NeonPurple),
    MASTER("Master", 1001..2500, NeonCoral);

    companion object {
        fun fromLevel(level: Int): DifficultyTier = when (level) {
            in 1..10 -> EASY
            in 11..50 -> NORMAL
            in 51..200 -> MEDIUM
            in 201..500 -> HARD
            in 501..1000 -> EXPERT
            else -> MASTER
        }
    }
}

data class PuzzleLevel(
    val levelNumber: Int,
    val cols: Int,
    val rows: Int,
    val arrows: List<ArrowEntity>,
    val tier: DifficultyTier,
    val isChallenge: Boolean
)

data class KingdomChapter(
    val id: Int,
    val title: String,
    val subtitle: String,
    val startLevel: Int,
    val endLevel: Int,
    val accentColor: Color,
    val storyText: String,
    val speaker: StorySpeaker
)

enum class StorySpeaker {
    PRINCE, PRINCESS, EVIL_QUEEN
}

object StoryChapters {
    val chapters = listOf(
        KingdomChapter(
            id = 1,
            title = "Neon Meadow",
            subtitle = "Levels 1 – 50",
            startLevel = 1,
            endLevel = 50,
            accentColor = NeonGreen,
            storyText = "The Evil Queen locked the realm in tangled neon mazes! Guide the Prince through the Meadow gates to begin the rescue.",
            speaker = StorySpeaker.PRINCE
        ),
        KingdomChapter(
            id = 2,
            title = "Cyan Citadel",
            subtitle = "Levels 51 – 200",
            startLevel = 51,
            endLevel = 200,
            accentColor = NeonCyan,
            storyText = "The fortress bridges shimmer with locked pathways. Clear every directional arrow to open the Citadel towers!",
            speaker = StorySpeaker.PRINCE
        ),
        KingdomChapter(
            id = 3,
            title = "Emerald Labyrinth",
            subtitle = "Levels 201 – 500",
            startLevel = 201,
            endLevel = 500,
            accentColor = NeonEmerald,
            storyText = "You think simple paths can stop me? Deeper in the Labyrinth, my arrows twist and lock each other tight!",
            speaker = StorySpeaker.EVIL_QUEEN
        ),
        KingdomChapter(
            id = 4,
            title = "Starlight Bridge",
            subtitle = "Levels 501 – 800",
            startLevel = 501,
            endLevel = 800,
            accentColor = NeonYellow,
            storyText = "I can see your neon light from the high tower, brave Prince! Keep solving — the Starlight Bridge leads toward me!",
            speaker = StorySpeaker.PRINCESS
        ),
        KingdomChapter(
            id = 5,
            title = "Crystal Spire",
            subtitle = "Levels 801 – 1200",
            startLevel = 801,
            endLevel = 1200,
            accentColor = NeonBlue,
            storyText = "The Crystal Spire hums with Master-grade puzzles. Every 5th gate holds a royal challenge chest!",
            speaker = StorySpeaker.PRINCE
        ),
        KingdomChapter(
            id = 6,
            title = "Violet Abyss",
            subtitle = "Levels 1201 – 1600",
            startLevel = 1201,
            endLevel = 1600,
            accentColor = NeonPurple,
            storyText = "No hero has ever escaped the Violet Abyss. Turn back before your hearts shatter in the neon dark!",
            speaker = StorySpeaker.EVIL_QUEEN
        ),
        KingdomChapter(
            id = 7,
            title = "Shadow Fortress",
            subtitle = "Levels 1601 – 1999",
            startLevel = 1601,
            endLevel = 1999,
            accentColor = NeonPink,
            storyText = "Almost there! Only the Shadow Fortress gates remain before the Obsidian Throne at Level 2000!",
            speaker = StorySpeaker.PRINCESS
        ),
        KingdomChapter(
            id = 8,
            title = "Obsidian Throne",
            subtitle = "Level 2000 Final Battle",
            startLevel = 2000,
            endLevel = 2000,
            accentColor = NeonCoral,
            storyText = "Level 2000: Break the Evil Queen's final neon seal to rescue the Princess and restore light to Arrow Kingdom!",
            speaker = StorySpeaker.EVIL_QUEEN
        )
    )

    fun currentChapterForLevel(level: Int): KingdomChapter {
        return chapters.lastOrNull { level >= it.startLevel } ?: chapters.first()
    }
}
