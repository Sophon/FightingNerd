package io.github.sophon.wiki.adapter.outbound.sqldelight.gameProperties

import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.sophon.wiki.adapter.outbound.sqldelight.LazyWikiDB
import io.github.sophon.wiki.data.dreamCancel.Cotw_move
import io.github.sophon.wiki.data.dreamCancel.Kofxv_move
import io.github.sophon.wiki.model.CharacterGameProperties
import io.github.sophon.wiki.model.CharacterId
import io.github.sophon.wiki.model.MoveGameProperties
import io.github.sophon.wiki.model.game.COTWMoveProperties
import io.github.sophon.wiki.model.game.KOF15MoveProperties
import io.github.sophon.wiki.model.Game

internal class DreamCancelSqlDelightGameProperties(
    wikiDatabase: LazyWikiDB,
) : SqlDelightGameProperties {
    private val logger = KotlinLogging.logger {}

    private val database by wikiDatabase

    // KoF XV and COTW characters have no game properties
    override fun saveCharacterProperties(
        characterRowId: Long,
        properties: CharacterGameProperties,
    ) = Unit

    override fun saveMoveProperties(
        moveRowId: Long,
        properties: MoveGameProperties,
    ) {
        when (properties) {
            is KOF15MoveProperties -> database.kofxvMoveQueries.upsert(
                move_id = moveRowId,
                stun = properties.stun,
            )

            is COTWMoveProperties -> database.cotwMoveQueries.upsert(
                move_id = moveRowId,
                rev_damage = properties.revDamage,
            )

            else -> logger.warn { "no table for ${properties::class.simpleName}" }
        }
    }

    override fun loadCharacterProperties(game: Game): Map<Long, CharacterGameProperties> = emptyMap()

    override fun loadCharacterProperties(
        game: Game,
        characterRowId: Long,
    ): CharacterGameProperties? = null

    override fun loadMoveProperties(characterId: CharacterId): Map<Long, MoveGameProperties> {
        val propertiesByMoveRowId: Map<Long, MoveGameProperties> = when (characterId.game) {
            Game.KoFXV -> database.kofxvMoveQueries
                .selectByCharacter(game = characterId.game.id, natural_id = characterId.naturalId)
                .executeAsList()
                .associate { row -> row.move_id to row.toDomain() }

            Game.COTW -> database.cotwMoveQueries
                .selectByCharacter(game = characterId.game.id, natural_id = characterId.naturalId)
                .executeAsList()
                .associate { row -> row.move_id to row.toDomain() }

            else -> emptyMap()
        }
        return propertiesByMoveRowId
    }

    override fun loadMoveProperties(
        game: Game,
        moveRowId: Long,
    ): MoveGameProperties? {
        val properties: MoveGameProperties? = when (game) {
            Game.KoFXV -> database.kofxvMoveQueries
                .selectByMove(move_id = moveRowId)
                .executeAsOneOrNull()
                ?.toDomain()

            Game.COTW -> database.cotwMoveQueries
                .selectByMove(move_id = moveRowId)
                .executeAsOneOrNull()
                ?.toDomain()

            else -> null
        }
        return properties
    }
}

private fun Kofxv_move.toDomain(): KOF15MoveProperties {
    val properties = KOF15MoveProperties(
        stun = stun,
    )
    return properties
}

private fun Cotw_move.toDomain(): COTWMoveProperties {
    val properties = COTWMoveProperties(
        revDamage = rev_damage,
    )
    return properties
}
