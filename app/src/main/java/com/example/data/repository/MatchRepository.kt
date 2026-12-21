package com.example.data.repository

import com.example.data.local.MatchDao
import com.example.data.local.MatchEntity
import com.example.data.local.MatchEventEntity
import com.example.data.local.MatchStateCodec
import com.example.data.model.ActiveMatch
import com.example.data.model.MatchStatus
import com.example.data.model.SportType
import com.example.data.model.TimelineEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MatchRepository(private val matchDao: MatchDao) {

    val allMatches: Flow<List<ActiveMatch>> = matchDao.observeAllMatches().map { entities ->
        entities.map { entity -> entity.toDomain(emptyList()) }
    }

    suspend fun loadFullMatch(matchId: Long): ActiveMatch? {
        val entity = matchDao.getMatchById(matchId) ?: return null
        val events = matchDao.getEventsForMatch(matchId).map { it.toDomain() }
        return entity.toDomain(events)
    }

    suspend fun saveMatch(match: ActiveMatch): Long {
        val now = System.currentTimeMillis()
        val serialized = when (match.sport) {
            SportType.CRICKET -> MatchStateCodec.encodeCricket(match.cricket ?: return match.id)
            SportType.FOOTBALL -> MatchStateCodec.encodeFootball(match.football ?: return match.id)
        }
        val entity = MatchEntity(
            id = match.id,
            sport = match.sport.name,
            tournamentTitle = match.tournamentTitle,
            venue = match.venue,
            teamAName = match.teamAName,
            teamAShort = match.teamAShort,
            teamBName = match.teamBName,
            teamBShort = match.teamBShort,
            status = match.status.name,
            summaryText = match.shortSummaryLine,
            serializedState = serialized,
            createdAtMs = match.createdAtMs,
            updatedAtMs = now
        )
        return matchDao.upsertMatch(entity)
    }

    suspend fun addEvent(matchId: Long, event: TimelineEvent) {
        matchDao.insertEvent(
            MatchEventEntity(
                id = event.id,
                matchId = matchId,
                badge = event.badge,
                title = event.title,
                subtitle = event.subtitle,
                teamIndex = event.teamIndex,
                kind = event.kind,
                timestampMs = event.timestampMs
            )
        )
    }

    suspend fun removeEvent(eventId: String) {
        matchDao.deleteEventById(eventId)
    }

    suspend fun deleteMatch(matchId: Long) {
        matchDao.deleteEventsForMatch(matchId)
        matchDao.deleteMatchById(matchId)
    }

    private fun MatchEntity.toDomain(events: List<TimelineEvent>): ActiveMatch {
        val sportType = SportType.entries.firstOrNull { it.name == sport } ?: SportType.CRICKET
        val matchStatus = MatchStatus.entries.firstOrNull { it.name == status } ?: MatchStatus.LIVE
        return ActiveMatch(
            id = id,
            sport = sportType,
            tournamentTitle = tournamentTitle,
            venue = venue,
            teamAName = teamAName,
            teamAShort = teamAShort,
            teamBName = teamBName,
            teamBShort = teamBShort,
            status = matchStatus,
            createdAtMs = createdAtMs,
            updatedAtMs = updatedAtMs,
            cricket = if (sportType == SportType.CRICKET) MatchStateCodec.decodeCricket(serializedState) else null,
            football = if (sportType == SportType.FOOTBALL) MatchStateCodec.decodeFootball(serializedState) else null,
            events = events
        )
    }

    private fun MatchEventEntity.toDomain(): TimelineEvent {
        return TimelineEvent(
            id = id,
            badge = badge,
            title = title,
            subtitle = subtitle,
            teamIndex = teamIndex,
            kind = kind,
            timestampMs = timestampMs
        )
    }
}
