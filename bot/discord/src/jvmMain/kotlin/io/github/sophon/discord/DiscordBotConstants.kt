package io.github.sophon.discord

import io.github.sophon.discord.app.model.response.BotResponse

internal const val BOT_NAME = "FightingNerd"
internal const val BOT_COLOR = 0x00A020F0
internal val BOT_DATA_SOURCE = BotResponse.DataSource(
    name = BOT_NAME,
    iconUrl = URL_IMG_FIGHTING_NERD,
    color = BOT_COLOR,
)

internal const val CONFIG_FILE_NAME = "discordConfig.json"
internal const val EMBED_MAX_LENGTH = 1_000
internal const val EMBED_MAX_BUTTONS = 25
internal const val EMBED_MAX_BUTTON_ACTION_LENGTH = 100
internal const val EMBED_BUTTON_DURATION_DEFAULT_S = 15
internal const val EMBED_BUTTON_DURATION_INF = 0
internal const val EMBED_LIST_MIN_COLUMN = 10
internal const val EMBED_LIST_PER_COLUMN = 20
internal const val COMMAND_MAX_SUGGESTIONS = 25

internal const val URL_REPO = "https://github.com/Sophon/FightingNerd"
internal const val URL_IMG_GITHUB = "https://i.imgur.com/PdgcKV2.png"
internal const val URL_IMG_FIGHTING_NERD = "https://raw.githubusercontent.com/Sophon/FightingNerd/dev/res/icons/fighting_nerd.png"

internal const val URL_KOFI = "https://ko-fi.com/sophon_"
internal const val URL_BUY_ME_COFFEE = "https://buymeacoffee.com/sophon"
internal const val URL_APP_STORE = "https://apps.apple.com/us/app/fighting-nerd/id6793185357"
internal const val URL_PLAY_STORE = "https://play.google.com/store/apps/details?id=io.github.sophon.fightingnerd"
internal const val URL_IMG_KOFI = "https://i.imgur.com/8MpFC8T.png"
internal const val URL_TOPGG = "https://top.gg/bot/1438716136790429776"

internal const val URL_INVITE = "https://discord.com/discovery/applications/1438716136790429776"
internal const val URL_IMG_DISCORD = "https://i.imgur.com/HtuRwva.png"

internal const val TIME_UPDATE_INTERVAL_H = 3
internal const val TIME_SERVER_COUNT_INTERVAL_H = 6
internal const val TIME_AUTO_EDIT_EMBED_S = 20
internal const val REQUEST_TIMEOUT_S = 60

internal const val BUILD_KEY_ENV = "ENV"
internal const val BUILD_VAL_PROD = "production"

internal const val URL_SCRIPT_LOBBY = "https://Sophon.github.io/lobby.html"
internal const val URL_STEAM_LOBBY = "steam://joinlobby/"

internal const val ENV_API_DISCORD = "discordBotApiKey"
internal const val ENV_API_EWGF = "ewgfApiKey"
internal const val ENV_WIKI_DATABASE_DIR = "WIKI_DATABASE_DIR"
internal const val LOCAL_DATABASE_DIR = "db"
internal const val ENV_STATS_DIR = "STATS_DIR"
internal const val LOCAL_STATS_DIR = "stats"

internal const val RNG_DONATION_PCT_COMMAND = 5
internal const val RNG_DONATION_PCT_FEEDBACK = 20

internal const val NUMBER_OF_CONCURRENT_REQUEST = 3

internal const val AUTOCOMPLETE_VALUE_DELIMITER = "::"
internal const val AUTOCOMPLETE_MOVE_FILL_CHAR = '_'
internal const val AUTOCOMPLETE_MOVE_FRAME_DATA_START = " [ "
