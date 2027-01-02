package io.github.sophon.wiki

import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.core.architecture.Result
import io.github.sophon.wiki.model.Character
import io.github.sophon.wiki.model.CharacterId
import io.github.sophon.wiki.model.Default
import io.github.sophon.wiki.model.Filter
import io.github.sophon.wiki.model.Group
import io.github.sophon.wiki.model.Move
import io.github.sophon.wiki.model.WikiConfig
import io.github.sophon.wiki.model.WikiEvent
import io.github.sophon.wiki.model.WikiError
import io.github.sophon.wiki.model.Game
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

/**
 * Applies the host's [WikiConfig]. Every game that isn't enabled gets its data deleted.
 */
interface ConfigureWikiUseCase {
    suspend operator fun invoke(wikiConfig: WikiConfig): EmptyResult<WikiError>
}

interface GetAvailableGamesUseCase {
    operator fun invoke(): Flow<Set<Game>>
}

interface GetCharacterListUseCase {
    operator fun invoke(): Flow<List<Character>>
    operator fun invoke(game: Game): Flow<List<Character>>
}

interface GetCharacterUseCase {
    suspend operator fun invoke(characterId: CharacterId): Result<Character, WikiError>
    suspend operator fun invoke(query: String): Result<Character, WikiError>
}

interface GetFiltersUseCase {
    operator fun invoke(game: Game): Set<Filter>
}

interface GetGroupsUseCase {
    operator fun invoke(
        game: Game,
        extras: List<String> = emptyList(),
    ): List<Group> = listOf(Default)
}

interface GetMoveCountUseCase {
    operator fun invoke(characterId: CharacterId): Flow<Int>
}

interface GetMoveListUseCase {
    operator fun invoke(characterId: CharacterId): Flow<List<Move>>
}

interface GetMoveUseCase {
    suspend operator fun invoke(characterId: CharacterId, input: String): Result<Move, WikiError>
}

interface GetUpdateTimeStampUseCase {
    operator fun invoke(game: Game): Flow<Instant?>
}

/**
 * Stored inputs are normalized by their wiki - a user's `1,1,3` has to become `113` the same way before it can match.
 */
interface NormalizeMoveInputUseCase {
    operator fun invoke(game: Game, input: String): String
}

/**
 * Downloads and saves the characters and moves of every enabled game, following the [WikiEvent.Refresh] lifecycle
 * per game. [WikiEvent.Refresh.Progress] only comes from games that download move lists per character - one after
 * each character, whether its move list succeeded or not.
 * Waits for the config if the wiki isn't configured yet.
 *
 * The flow is cold - the refresh runs while it's collected and stops when the collection is cancelled.
 * Overlapping collections run one after another - two refreshes never write at the same time.
 */
interface RefreshDataUseCase {
    operator fun invoke(): Flow<WikiEvent.Refresh>

    /**
     * Same as the parameterless refresh, limited to the games of [gameSet] that are enabled.
     */
    operator fun invoke(gameSet: Set<Game>): Flow<WikiEvent.Refresh>
}

/**
 * Everything happening in the wiki, whoever started it - every refresh, not just the subscriber's own.
 *
 * Hot, no replay - a late subscriber only gets what's emitted after it subscribed, so it can see
 * a [WikiEvent.Refresh.Progress] without the [WikiEvent.Refresh.Started] before it.
 */
interface SubscribeToWikiEventsUseCase {
    operator fun invoke(): Flow<WikiEvent>
}
