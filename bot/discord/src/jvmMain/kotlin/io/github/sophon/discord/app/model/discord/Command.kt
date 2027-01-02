package io.github.sophon.discord.app.model.discord

sealed class Command(
    val name: String,
    val description: String,
    val argumentList: List<Argument> = listOf()
) {
    //region Core
    object Tip : Command(name = "Tip", description = "Support the developer <3")
    object Donate : Command(name = "Donate", description = "Support the developer <3")
    object Repo : Command(name = "Repo", description = "Links the project repository")
    object Invite : Command(name = "Invite", description = "Links the bot Discord invite")
    object Help : Command(name = "Help", description = "Shows command examples")
    object Modules : Command(name = "Modules", description = "Lists bot feature modules")
    object Commands : Command(name = "Commands", description = "Lists all commands")
    object Permissions : Command(name = "Permissions", description = "Lists required bot permissions")
    object Join : Command(
        name = "Join",
        description = "Makes Steam lobby links clickable",
        argumentList = listOf(
            Argument(
                name = "url",
                description = "Starts with steam://joinlobby/",
            ),
            Argument(
                name = "password",
                description = "Lobby password",
                isRequired = false,
            ),
            Argument(
                name = "name",
                description = "Lobby name",
                isRequired = false,
            )
        )
    )
    //endregion

    //region Admin commands
    object Feedback : Command(
        name = "Feedback",
        description = "Sends feedback to the developer",
        argumentList = listOf(
            Argument(
                name = "feedback",
                description = "Bug, suggestion or question",
            ),
        )
    )
    object Reply : Command(
        name = "Reply",
        description = "Replies to the feedback sender in the originating server",
        argumentList = listOf(
            Argument(
                name = "recipient",
                description = "username-id-channelId",
            ),
            Argument(
                name = "message",
                description = "Text to send"
            )
        )
    )
    object Ban : Command(
        name = "Ban",
        description = "Bans a user from using FEEDBACK",
        argumentList = listOf(
            Argument(
                name = "user",
                description = "username-id-channelId",
            )
        )
    )
    object Unban : Command(
        name = "Unban",
        description = "Unbans a user from using FEEDBACK",
        argumentList = listOf(
            Argument(
                name = "user",
                description = "username-id-channelId",
            )
        )
    )
    object Banlist : Command(name = "Banlist", description = "Lists banned users")
    object Refresh : Command(
        name = "Refresh",
        description = "Refreshes the wiki - one game, or all when none is given",
        argumentList = listOf(
            Argument(
                name = "game",
                description = "Game ID - see MODULES",
                autoCompleteType = Argument.AutoCompleteType.Other,
                isRequired = false,
            ),
        ),
    )
    //endregion

    object Fd : Command(
        name = "Fd",
        description = "Shows a move's frame data from its input or name",
        argumentList = listOf(
            Argument(
                name = "character",
                description = "Name or alias",
                autoCompleteType = Argument.AutoCompleteType.Character,
            ),
            Argument(
                name = "move",
                description = "Input, name or alias",
                autoCompleteType = Argument.AutoCompleteType.Move,
            ),
        ),
    )

    object Char : Command(
        name = "Char",
        description = "Shows data of a character",
        argumentList = listOf(
            Argument(
                name = "character",
                description = "Name or alias",
                autoCompleteType = Argument.AutoCompleteType.Character,
            ),
        ),
    )

    object Alias : Command(
        name = "Alias",
        description = "Lists character aliases",
        argumentList = listOf(
            Argument(
                name = "game",
                description = "Game ID - see MODULES",
                autoCompleteType = Argument.AutoCompleteType.Other,
            ),
        )
    )

    //TODO: implement when there's time
//    object Invincible : Command(
//        name = "Invincible",
//        description = "Shows invincible moves",
//        argumentList = listOf(
//            Argument(
//                name = "character",
//                description = "Name or alias",
//                autoCompleteType = Argument.AutoCompleteType.Character,
//            ),
//        ),
//    )

    object Startup : Command(
        name = "Startup",
        description = "Lists moves within a startup range",
        argumentList = listOf(
            Argument(
                name = "character",
                description = "Name or alias",
                autoCompleteType = Argument.AutoCompleteType.Character,
            ),
            Argument(
                name = "min",
                description = "minimum (can be +/-inf)",
            ),
            Argument(
                name = "max",
                description = "maximum (can be +/-inf)",
                isRequired = false,
            ),
        ),
    )

    object OnHit : Command(
        name = "OnHit",
        description = "Lists moves within an on-hit range",
        argumentList = listOf(
            Argument(
                name = "character",
                description = "Name or alias",
                autoCompleteType = Argument.AutoCompleteType.Character,
            ),
            Argument(
                name = "min",
                description = "minimum (can be +/-inf)",
            ),
            Argument(
                name = "max",
                description = "maximum (can be +/-inf)",
                isRequired = false,
            ),
        ),
    )

    object OnBlock : Command(
        name = "OnBlock",
        description = "Lists moves within an on-block range",
        argumentList = listOf(
            Argument(
                name = "character",
                description = "Name or alias",
                autoCompleteType = Argument.AutoCompleteType.Character,
            ),
            Argument(
                name = "min",
                description = "minimum (can be -/+inf)",
            ),
            Argument(
                name = "max",
                description = "maximum (can be -/+inf)",
                isRequired = false,
            ),
        ),
    )

    object OnCounter : Command(
        name = "OnCounter",
        description = "Lists moves within an on-counter-hit range",
        argumentList = listOf(
            Argument(
                name = "character",
                description = "Name or alias",
                autoCompleteType = Argument.AutoCompleteType.Character,
            ),
            Argument(
                name = "min",
                description = "minimum (can be +/-inf)",
            ),
            Argument(
                name = "max",
                description = "maximum (can be +/-inf)",
                isRequired = false,
            ),
        ),
    )

    object Gl: Command(
        name = "Gl",
        description = "Explains an FGC term",
        argumentList = listOf(
            Argument(
                name = "term",
                description = "FGC term",
            ),
        )
    )

    object Media : Command(
        name = "Media",
        description = "Links move media - images or videos",
        argumentList = listOf(
            Argument(
                name = "character",
                description = "Name or alias",
                autoCompleteType = Argument.AutoCompleteType.Character,
            ),
            Argument(
                name = "move",
                description = "Input, name or alias",
                autoCompleteType = Argument.AutoCompleteType.Move,
            ),
        ),
    )

    //region Wavu
    object Pc : Command(
        name = "Pc",
        description = "Lists Tekken POWER CRUSH moves",
        argumentList = listOf(
            Argument(
                name = "character",
                description = "Name or alias",
                autoCompleteType = Argument.AutoCompleteType.Character,
            ),
        ),
    )
    object Heat : Command(
        name = "Heat",
        description = "Lists Tekken HEAT moves",
        argumentList = listOf(
            Argument(
                name = "character",
                description = "Name or alias",
                autoCompleteType = Argument.AutoCompleteType.Character,
            ),
        ),
    )
    object Homing : Command(
        name = "Homing",
        description = "Lists Tekken HOMING moves",
        argumentList = listOf(
            Argument(
                name = "character",
                description = "Name or alias",
                autoCompleteType = Argument.AutoCompleteType.Character,
            ),
        ),
    )
    object Stance : Command(
        name = "Stance",
        description = "Lists character stances or moves of a stance",
        argumentList = listOf(
            Argument(
                name = "character",
                description = "Name or alias",
                autoCompleteType = Argument.AutoCompleteType.Character,
            ),
            Argument(
                name = "stance",
                description = "Specific stance, leave empty to see all stances",
                isRequired = false,
                autoCompleteType = Argument.AutoCompleteType.Other,
            ),
        ),
    )
    object Throws : Command(
        name = "Throws",
        description = "Lists throws of a character",
        argumentList = listOf(
            Argument(
                name = "character",
                description = "Name or alias",
                autoCompleteType = Argument.AutoCompleteType.Character,
            ),
        ),
    )
    object Strings : Command(
        name = "Strings",
        description = "Lists Tekken FOLLOWUPS of a starter",
        argumentList = listOf(
            Argument(
                name = "character",
                description = "Name or alias",
                autoCompleteType = Argument.AutoCompleteType.Character,
            ),
            Argument(
                name = "move",
                description = "Starting input",
            ),
        ),
    )
    //endregion

    //region DragDown
    object SpecialROA : Command(
        name = "SpecialROA",
        description = "ROA2 special moves",
        argumentList = listOf(
            Argument(
                name = "character",
                description = "Name or alias",
                autoCompleteType = Argument.AutoCompleteType.Character,
            )
        )
    )
    //endregion

    //region EWGF
    object Ewgf : Command(
        name = "EWGF",
        description = "Performs an EWGF operation",
        argumentList = listOf(
            Argument(
                name = "operation",
                description = "help, register, update, unregister or @player",
                isRequired = false,
            ),
            Argument(
                name = "polarisid",
                description = "Tekken ID - the 12-character code",
                isRequired = false,
            )
        )
    )
    //endregion


    data class Argument(
        val name: String,
        val description: String,
        val isRequired: Boolean = true,
        val autoCompleteType: AutoCompleteType = AutoCompleteType.None,
    ) {
        enum class AutoCompleteType {
            Character,
            Move,
            Other,
            None,
        }
    }

    companion object {
        val entries: List<Command> by lazy {
            Command::class.sealedSubclasses
                .mapNotNull { it.objectInstance }
        }

        fun fromId(id: String): Command? {
            return entries.find { it.name.equals(id, ignoreCase = true) }
        }
    }
}