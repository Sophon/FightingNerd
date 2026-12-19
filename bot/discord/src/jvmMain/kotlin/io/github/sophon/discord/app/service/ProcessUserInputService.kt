package io.github.sophon.discord.app.service

import io.github.sophon.core.architecture.Result
import io.github.sophon.core.util.normalizeWhiteSpace
import io.github.sophon.discord.AUTOCOMPLETE_MOVE_FILL_CHAR
import io.github.sophon.discord.AUTOCOMPLETE_MOVE_FRAME_DATA_START
import io.github.sophon.discord.app.model.BotError
import io.github.sophon.discord.app.model.UserRequest
import io.github.sophon.discord.app.model.discord.Command
import io.github.sophon.discord.app.model.discord.DiscordCommandInteraction
import io.github.sophon.discord.app.model.discord.Message
import io.github.sophon.discord.app.model.response.BotResponse
import io.github.sophon.discord.app.model.response.IgnoreResponse
import io.github.sophon.discord.inPort.ProcessUserInputUseCase

/**
 * - flow: [flow-user_input.mmd](../../../docs/flow-user_input.mmd)
 */
internal class ProcessUserInputService(
    private val commandRouterService: CommandRouterService,
): ProcessUserInputUseCase {
    override suspend fun invoke(
        message: Message,
        botId: String,
    ): Result<BotResponse, BotError> {
        if (message.isValid(botId).not()) return Result.Success(IgnoreResponse)

        val messageContent = message.content
            .removePrefix(message.findMention(botId).orEmpty())
            .normalizeWhiteSpace()
            .trim()
        val firstWord = messageContent.substringBefore(" ")
        val command = Command.fromId(firstWord)
        val query = if (command == null) {
            messageContent
        } else {
            messageContent.substringAfter(delimiter = " ", missingDelimiterValue = "")
        }

        val userRequest = UserRequest(
            command = command,
            query = query,
            source = UserRequest.Source(
                username = message.author.username,
                id = message.author.id,
                channelId = message.channelId,
                serverName = message.serverName,
            ),
        )

        val result = commandRouterService(userRequest)
        return result
    }

    override suspend fun invoke(
        discordCommandInteraction: DiscordCommandInteraction,
    ): Result<BotResponse, BotError> {
        val command = Command.fromId(discordCommandInteraction.command)
        val query = discordCommandInteraction.argumentMap.toQuery(command)
        val userRequest = UserRequest(
            command = command,
            query = query,
            source = UserRequest.Source(
                username = discordCommandInteraction.username,
                id = discordCommandInteraction.userId,
                channelId = discordCommandInteraction.channelId,
                serverName = discordCommandInteraction.serverName.orEmpty(),
            ),
        )

        val result = commandRouterService(userRequest)
        return result
    }


    private fun Message.isValid(botId: String): Boolean {
        // ignoring other bots, even ourselves
        if (isFromBot) return false

        // trigger must start with tagging us
        val mention = findMention(botId) ?: return false

        // tag must be followed with a query
        val hasQuery = content.removePrefix(mention).isNotBlank()
        return hasQuery
    }

    private fun Message.findMention(botId: String): String? {
        val mention = listOf("<@$botId>", "<@!$botId>")
            .firstOrNull { content.startsWith(it) }
        return mention
    }

    private fun Map<String, String>.toQuery(command: Command?): String {
        val moveArgumentNameList = command?.argumentList.orEmpty()
            .filter { it.autoCompleteType == Command.Argument.AutoCompleteType.Move }
            .map { it.name }
        val decodedMap = mapValues { (name, value) ->
            val argumentValue = if (name in moveArgumentNameList) {
                value.decodeMoveLabel()
            } else {
                value
            }
            argumentValue
        }
        // character goes first, the wiki resolves the character before the move
        val orderedValueList = (listOfNotNull(decodedMap[ARG_CHARACTER]) + decodedMap.filterKeys { it != ARG_CHARACTER }.values)
        val query = orderedValueList
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .normalizeWhiteSpace()
            .trim()
        return query
    }

    // a choice edited after picking it (e.g. a trailing space) arrives as its label, not its value
    private fun String.decodeMoveLabel(): String {
        val decoded = if (contains(AUTOCOMPLETE_MOVE_FRAME_DATA_START)) {
            substringBefore(AUTOCOMPLETE_MOVE_FRAME_DATA_START)
                .trimEnd(AUTOCOMPLETE_MOVE_FILL_CHAR)
                .trim()
        } else {
            this
        }
        return decoded
    }
}


private const val ARG_CHARACTER = "character"
