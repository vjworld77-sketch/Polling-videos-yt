package com.example

import com.example.data.ArenaConstants
import com.example.data.StreamItem
import com.example.data.YouTubeUrlParser
import com.example.ui.ArenaLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArenaLogicTest {

    @Test
    fun youtubeUrlParser_extractsFromAllSupportedFormats() {
        assertEquals("dQw4w9WgXcQ", YouTubeUrlParser.extractVideoId("dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", YouTubeUrlParser.extractVideoId("https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=30s"))
        assertEquals("dQw4w9WgXcQ", YouTubeUrlParser.extractVideoId("https://youtube.com/live/dQw4w9WgXcQ?feature=share"))
        assertEquals("dQw4w9WgXcQ", YouTubeUrlParser.extractVideoId("https://www.youtube.com/embed/dQw4w9WgXcQ?autoplay=1"))
        assertEquals("dQw4w9WgXcQ", YouTubeUrlParser.extractVideoId("https://www.youtube.com/shorts/dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", YouTubeUrlParser.extractVideoId("https://youtu.be/dQw4w9WgXcQ?si=abc"))
        assertNull(YouTubeUrlParser.extractVideoId("not-a-valid-id"))
        assertNull(YouTubeUrlParser.extractVideoId(""))
    }

    @Test
    fun pkDurationOptions_matchExactRequestedList() {
        assertEquals(
            listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 15, 20, 30, 60, 120),
            ArenaConstants.PK_DURATION_OPTIONS
        )
    }

    @Test
    fun filterApprovedStreams_excludesPendingRowsUntilMarkedOkInSheet() {
        val all = listOf(
            StreamItem("1", "aaaaaaaaaaa", "Pending A", 100, verified = true, durationMinutes = 5, approved = false),
            StreamItem("2", "bbbbbbbbbbb", "Approved B", 50, verified = false, durationMinutes = 15, approved = true),
            StreamItem("3", "ccccccccccc", "Approved C", 80, verified = true, durationMinutes = 120, approved = true)
        )
        val approved = ArenaLogic.filterApprovedStreams(all)
        assertEquals(2, approved.size)
        assertEquals(listOf("2", "3"), approved.map { it.id })
    }

    @Test
    fun resolveVideoDurationSeconds_usesThatVideosSelectedMinutes() {
        val videoA = StreamItem("1", "aaaaaaaaaaa", "Video A", 100, verified = true, durationMinutes = 15, approved = true)
        val videoB = StreamItem("2", "bbbbbbbbbbb", "Video B", 90, verified = true, durationMinutes = 5, approved = true)
        assertEquals(900, ArenaLogic.resolveVideoDurationSeconds(videoA))
        assertEquals(300, ArenaLogic.resolveVideoDurationSeconds(videoB))
        assertEquals(7200, ArenaLogic.resolveVideoDurationSeconds(videoA.copy(durationMinutes = 120)))
    }

    @Test
    fun selectPkContenders_prefersTwoVerifiedStreamsWhenAvailable() {
        val streams = listOf(
            StreamItem("1", "aaaaaaaaaaa", "Unverified High", 500, verified = false),
            StreamItem("2", "bbbbbbbbbbb", "Verified A", 20, verified = true),
            StreamItem("3", "ccccccccccc", "Verified B", 15, verified = true),
            StreamItem("4", "ddddddddddd", "Unverified Mid", 100, verified = false)
        )
        val sorted = ArenaLogic.sortStreams(streams)
        val (first, second) = ArenaLogic.selectPkContenders(sorted)
        assertEquals("2", first?.id)
        assertEquals("3", second?.id)
    }

    @Test
    fun selectPkContenders_fallsBackToTopTwoOverallWhenFewerThanTwoVerified() {
        val streams = listOf(
            StreamItem("1", "aaaaaaaaaaa", "Unverified High", 500, verified = false),
            StreamItem("2", "bbbbbbbbbbb", "Verified Only", 10, verified = true),
            StreamItem("3", "ccccccccccc", "Unverified Mid", 100, verified = false)
        )
        val sorted = ArenaLogic.sortStreams(streams)
        val (first, second) = ArenaLogic.selectPkContenders(sorted)
        assertEquals("2", first?.id)
        assertEquals("1", second?.id)
    }

    @Test
    fun calculatePkRatio_clampsBetween8And92Percent() {
        assertEquals(0.5f, ArenaLogic.calculatePkRatio(50, 50), 0.001f)
        assertEquals(0.08f, ArenaLogic.calculatePkRatio(0, 100), 0.001f)
        assertEquals(0.92f, ArenaLogic.calculatePkRatio(100, 0), 0.001f)
    }

    @Test
    fun promoteWaitingStreamOnNext_boosts26thStreamAbove10th() {
        val streams = (1..27).map { i ->
            StreamItem(
                id = "$i",
                videoId = "vid000000${i.toString().padStart(2, '0')}",
                channel = "Channel $i",
                votes = 100 - i,
                verified = false
            )
        }
        val sorted = ArenaLogic.sortStreams(streams)
        val promoted = ArenaLogic.promoteWaitingStreamOnNext(sorted)
        val boostedStream = promoted.first { it.id == "26" }
        assertEquals(91, boostedStream.votes)
        val rankOf26 = promoted.indexOfFirst { it.id == "26" } + 1
        assertEquals(10, rankOf26)
    }
}
