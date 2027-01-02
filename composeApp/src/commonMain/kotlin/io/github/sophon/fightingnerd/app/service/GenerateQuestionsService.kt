package io.github.sophon.fightingnerd.app.service

import io.github.sophon.core.architecture.Result
import io.github.sophon.fightingnerd.app.model.AppError
import io.github.sophon.fightingnerd.app.model.COUNT_DISTRACTIONS
import io.github.sophon.fightingnerd.app.model.COUNT_QUESTIONS
import io.github.sophon.fightingnerd.app.model.game.Character
import io.github.sophon.fightingnerd.app.model.game.Move
import io.github.sophon.fightingnerd.app.model.Question
import io.github.sophon.fightingnerd.app.outPort.CharacterPort
import io.github.sophon.fightingnerd.app.outPort.MoveCountPort
import io.github.sophon.fightingnerd.app.outPort.MovePort
import io.github.sophon.fightingnerd.inPort.GenerateQuestionsUseCase
import kotlinx.coroutines.flow.first

internal class GenerateQuestionsService(
    private val characterPort: CharacterPort,
    private val movePort: MovePort,
    private val moveCountPort: MoveCountPort,
): GenerateQuestionsUseCase {
    override suspend fun invoke(
        gameId: String,
        characterId: String?,
    ): Result<List<Question>, AppError> {
        val result = if (characterId == null) {
            generateQuestionsForCharacters(gameId)
        } else {
            generateQuestionsForCharacter(gameId, characterId)
        }
        return result
    }


    private suspend fun generateQuestionsForCharacters(gameId: String): Result<List<Question>, AppError> {
        val playableCharacterList = characterPort.subscribeToCharacters(gameId)
            .first()
            .filter { character -> (moveCountPort.subscribeToMoveCount(gameId, character.id).first() > 0) }
        if (playableCharacterList.isEmpty()) return Result.Error(AppError.WikiError("$gameId has no moves"))

        val pickedCharacterList = List(COUNT_QUESTIONS) { playableCharacterList.random() }
        val moveListByCharacter = pickedCharacterList
            .distinct()
            .associateWith { character -> movePort.subscribeToMoves(gameId, character.id).first() }

        val questionList = pickedCharacterList.map { character ->
            val moveList = moveListByCharacter.getValue(character)
            moveList.random().toQuestion(character, moveList)
        }
        val result = Result.Success(questionList)
        return result
    }

    private suspend fun generateQuestionsForCharacter(
        gameId: String,
        characterId: String,
    ): Result<List<Question>, AppError> {
        val character = characterPort.subscribeToCharacters(gameId)
            .first()
            .firstOrNull { it.id == characterId }
            ?: return Result.Error(AppError.WikiError("$characterId not found"))

        val moveList = movePort.subscribeToMoves(gameId, characterId).first()
        if (moveList.isEmpty()) return Result.Error(AppError.WikiError("$characterId has no moves"))

        val questionList = List(COUNT_QUESTIONS) {
            moveList.random().toQuestion(character, moveList)
        }
        val result = Result.Success(questionList)
        return result
    }

    private fun Move.toQuestion(
        character: Character,
        moveList: List<Move>,
    ): Question {
        val distractionList = moveList
            .filter { move -> move != this }
            .shuffled()
            .take(COUNT_DISTRACTIONS)
        val options = (distractionList + this).shuffled()

        val question = Question(
            character = character,
            options = options,
            correctIndex = options.indexOf(this),
        )
        return question
    }
}
