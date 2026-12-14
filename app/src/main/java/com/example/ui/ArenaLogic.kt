package com.example.ui

import com.example.data.StreamItem
import kotlin.math.max

object ArenaLogic {

    fun filterApprovedStreams(streams: List<StreamItem>): List<StreamItem> {
        return streams.filter { it.approved }
    }

    fun sortStreams(streams: List<StreamItem>): List<StreamItem> {
        return streams.sortedWith(
            compareByDescending<StreamItem> { it.verified }
                .thenByDescending { it.votes }
        )
    }

    fun selectPkContenders(sortedStreams: List<StreamItem>): Pair<StreamItem?, StreamItem?> {
        if (sortedStreams.isEmpty()) return null to null
        val verifiedStreams = sortedStreams.filter { it.verified }
        return if (verifiedStreams.size >= 2) {
            verifiedStreams[0] to verifiedStreams[1]
        } else {
            sortedStreams[0] to sortedStreams.getOrNull(1)
        }
    }

    fun resolveVideoDurationSeconds(stream: StreamItem?): Int {
        val minutes = (stream?.durationMinutes ?: 1).coerceAtLeast(1)
        return minutes * 60
    }

    fun calculatePkRatio(score1: Int, score2: Int): Float {
        val total = (score1 + score2).coerceAtLeast(1)
        return (score1.toFloat() / total.toFloat()).coerceIn(0.08f, 0.92f)
    }

    fun promoteWaitingStreamOnNext(sortedStreams: List<StreamItem>): List<StreamItem> {
        if (sortedStreams.size <= 25) return sortedStreams
        val tenthVotes = sortedStreams[9].votes
        val promotedTargetVotes = tenthVotes + 1
        val updated = sortedStreams.toMutableList()
        val waiting26 = updated[25]
        updated[25] = waiting26.copy(votes = max(waiting26.votes, promotedTargetVotes))
        return sortStreams(updated)
    }
}
