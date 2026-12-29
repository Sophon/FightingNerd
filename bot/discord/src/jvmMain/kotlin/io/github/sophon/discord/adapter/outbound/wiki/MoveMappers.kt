package io.github.sophon.discord.adapter.outbound.wiki

import io.github.sophon.discord.app.model.discord.Command
import io.github.sophon.discord.app.model.discord.EncodedCharacter
import io.github.sophon.discord.app.model.frameData.MoveId
import io.github.sophon.discord.app.model.frameData.MoveType
import io.github.sophon.discord.app.model.response.BotResponse
import io.github.sophon.discord.app.model.response.MoveResponse
import io.github.sophon.wiki.model.Character
import io.github.sophon.wiki.model.Filter
import io.github.sophon.wiki.model.Move
import io.github.sophon.wiki.model.MoveGameProperties
import io.github.sophon.wiki.model.wiki.WavuFilters
import io.github.sophon.wiki.model.game.AVLMoveProperties
import io.github.sophon.wiki.model.game.BBMoveProperties
import io.github.sophon.wiki.model.game.COTWMoveProperties
import io.github.sophon.wiki.model.game.DBFZMoveProperties
import io.github.sophon.wiki.model.game.GBVSRMoveProperties
import io.github.sophon.wiki.model.game.GGMoveProperties
import io.github.sophon.wiki.model.game.GGXrdMoveProperties
import io.github.sophon.wiki.model.game.KOF15MoveProperties
import io.github.sophon.wiki.model.game.MBTLMoveProperties
import io.github.sophon.wiki.model.game.MKMoveProperties
import io.github.sophon.wiki.model.game.MTFSMoveProperties
import io.github.sophon.wiki.model.game.SF6MoveProperties
import io.github.sophon.wiki.model.game.T8Properties
import io.github.sophon.wiki.model.game.Uni2MoveProperties
import io.github.sophon.wiki.model.game.VSAVMoveProperties
import io.github.sophon.wiki.model.Game

internal fun Move.toDomain(character: Character): MoveResponse {
    val isAlwaysExpanded = (character.id.game in setOf(Game.Tekken8, Game.Tag2, Game.Tekken5))
    val secondaryFields = toSecondaryFields()
    val buttonSet = toButtonList(
        character = character,
        hasDetails = (isAlwaysExpanded.not() && (secondaryFields.isNotEmpty() || notes.isNotEmpty())),
    )
        .takeIf { it.isNotEmpty() }
        ?.let { buttonList -> BotResponse.ButtonSet(buttonList = buttonList) }

    val moveResponse = MoveResponse(
        game = character.id.game,
        input = input,
        url = urls.wikiUrl,
        characterName = character.displayName,
        characterUrl = character.wikiUrl,
        moveName = name,
        characterPortrait = character.images?.portrait,
        primaryFields = toPrimaryFields(),
        dataSource = character.toDataSource(),
        secondaryFields = secondaryFields,
        noteList = notes,
        aliasList = aliases,
        videoUrl = urls.videoUrl,
        hitboxImageList = urls.hitboxImageList,
        imageList = urls.moveImageList,
        stance = (gameProperties as? T8Properties)?.stance,
        forceExpand = isAlwaysExpanded,
        buttonSet = buttonSet,
    )

    return moveResponse
}

internal fun MoveType.toFilter(filterSet: Set<Filter>): Filter {
    val filter = when (this) {
        MoveType.PC -> WavuFilters.PowerCrush
        MoveType.HEAT -> WavuFilters.Heat
        MoveType.HOMING -> WavuFilters.Homing
        MoveType.THROW -> filterSet.firstOrNull { it is Filter.Throw } ?: Filter.Throw()
    }

    return filter
}

private fun Move.toButtonList(
    character: Character,
    hasDetails: Boolean,
): List<BotResponse.EmbedButton> {
    val detailsButton = if (hasDetails) {
        BotResponse.EmbedButton(
            label = "Details",
            action = BotResponse.EmbedButton.Action.Expand(
                moveId = MoveId(
                    game = character.id.game,
                    characterId = character.id.naturalId,
                    input = input,
                ),
            ),
        )
    } else {
        null
    }
    val hasImages = (urls.hitboxImageList.isNotEmpty() || urls.moveImageList.isNotEmpty())
    // the Media command posts the media itself - a Text button's custom_id can't fit every URL
    val encodedCharacter = EncodedCharacter(characterId = character.id.naturalId, gameId = character.id.game.id)
    val mediaAction = BotResponse.EmbedButton.Action.Command(
        command = Command.Media,
        query = "${encodedCharacter.encode()} $input",
    )
    val imagesButton = if (hasImages) {
        BotResponse.EmbedButton(label = "Images", action = mediaAction)
    } else {
        null
    }
    val videoButton = if (urls.videoUrl != null) {
        BotResponse.EmbedButton(label = "Video", action = mediaAction)
    } else {
        null
    }
    val buttonList = listOfNotNull(detailsButton, imagesButton, videoButton)

    return buttonList
}

private fun Move.toPrimaryFields(): List<BotResponse.Field> {
    val coreFieldList = listOf(
        mandatoryFieldOf("Startup", startup),
        mandatoryFieldOf("Hit", onHit),
        mandatoryFieldOf("Block", onBlock),
        mandatoryFieldOf("Counter", onCH),
        mandatoryFieldOf("Damage", damage),
    )
    val gameFieldList = when (val properties = gameProperties) {
        is T8Properties -> properties.toPrimaryFields(this)

        is GGMoveProperties -> properties.toPrimaryFields(this)
        is GGXrdMoveProperties -> properties.toPrimaryFields(this)
        is BBMoveProperties -> properties.toPrimaryFields(this)
        is GBVSRMoveProperties -> properties.toPrimaryFields(this)
        is MTFSMoveProperties -> properties.toPrimaryFields(this)

        is SF6MoveProperties -> properties.toPrimaryFields(this)
        is AVLMoveProperties -> properties.toPrimaryFields(this)
        is MKMoveProperties -> properties.toPrimaryFields(this)

        is MBTLMoveProperties -> properties.toPrimaryFields(this)
        is Uni2MoveProperties -> properties.toPrimaryFields(this)
        is VSAVMoveProperties -> properties.toPrimaryFields(this)

        is KOF15MoveProperties -> properties.toPrimaryFields(this)

        else -> (toDefaultPrimaryFields() + properties?.toPrimaryFields().orEmpty())
    }
    val fieldList = (coreFieldList + gameFieldList)

    return fieldList
}

private fun Move.toSecondaryFields(): List<BotResponse.Field> {
    val fieldList = when (val properties = gameProperties) {
        is GGMoveProperties -> properties.toSecondaryFields(this)
        is GGXrdMoveProperties -> properties.toSecondaryFields(this)
        is BBMoveProperties -> properties.toSecondaryFields(this)
        is GBVSRMoveProperties -> properties.toSecondaryFields(this)

        is SF6MoveProperties -> properties.toSecondaryFields()
        is AVLMoveProperties -> properties.toSecondaryFields(this)

        else -> listOf()
    }

    return fieldList
}

private fun Move.toDefaultPrimaryFields(): List<BotResponse.Field> {
    val fieldList = listOfNotNull(
        fieldOf("Guard", guard),
        fieldOf("Active", active),
        fieldOf("Cancel", cancel),
        fieldOf("Recovery", recovery),
        fieldOf("Invul", invulnerability),
    )

    return fieldList
}

private fun MoveGameProperties.toPrimaryFields(): List<BotResponse.Field> {
    val fieldList = when (this) {
        is DBFZMoveProperties -> toPrimaryFields()

        is COTWMoveProperties -> toPrimaryFields()

        else -> listOf()
    }

    return fieldList
}

//region Wavu
private fun T8Properties.toPrimaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOf(
        mandatoryFieldOf("Guard", move.guard),
        mandatoryFieldOf("Recovery", move.recovery),
    )

    return fieldList
}
//endregion

//region DustLoop
private fun GGMoveProperties.toPrimaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOf(
        mandatoryFieldOf("Guard", move.guard),
        mandatoryFieldOf("Active", move.active),
        mandatoryFieldOf("Recovery", move.recovery),
        mandatoryFieldOf("Invul", move.invulnerability),
    )

    return fieldList
}

private fun GGMoveProperties.toSecondaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOfNotNull(
        fieldOf("Cancel", move.cancel),
        fieldOf("Level", level),
        fieldOf("Risc gain", riscGain),
        fieldOf("Risc loss", riscLoss),
        fieldOf("Wall damage", wallDamage),
        fieldOf("Input tension", inputTension),
        fieldOf("Chip ratio", chipRatio),
        fieldOf("OTG", otgType),
        fieldOf("Prorate", prorate),
    )

    return fieldList
}

private fun GGXrdMoveProperties.toPrimaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOf(
        mandatoryFieldOf("Guard", move.guard),
        mandatoryFieldOf("Active", move.active),
        mandatoryFieldOf("Recovery", move.recovery),
        mandatoryFieldOf("Invul", move.invulnerability),
    )

    return fieldList
}

private fun GGXrdMoveProperties.toSecondaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOfNotNull(
        fieldOf("Cancel", move.cancel),
        fieldOf("Roman", roman),
        fieldOf("Level", level),
        fieldOf("Risc gain", riscGain),
        fieldOf("Risc loss", riscLoss),
        fieldOf("Prorate", prorate),
        fieldOf("Tension", tension),
    )

    return fieldList
}

private fun BBMoveProperties.toPrimaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOf(
        mandatoryFieldOf("Guard", move.guard),
        mandatoryFieldOf("Active", move.active),
        mandatoryFieldOf("Recovery", move.recovery),
        mandatoryFieldOf("Attribute", attribute),
        mandatoryFieldOf("Invul", move.invulnerability),
    )

    return fieldList
}

private fun BBMoveProperties.toSecondaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOfNotNull(
        fieldOf("Cancel", move.cancel),
        fieldOf("Level", level),
        fieldOf("Starter", starter),
        fieldOf("P1", p1),
        fieldOf("P2", p2),
        fieldOf("Ground hit", groundHit),
        fieldOf("Ground CH", groundCH),
        fieldOf("Air hit", airHit),
        fieldOf("Air CH", airCH),
    )

    return fieldList
}

private fun DBFZMoveProperties.toPrimaryFields(): List<BotResponse.Field> {
    val fieldList = listOfNotNull(
        fieldOf("Level", level),
        fieldOf("Attribute", attribute),
        fieldOf("Smash", smash),
        fieldOf("Ki gain", kiGain),
        fieldOf("Prorate", prorate),
        fieldOf("Blockstun", blockStun),
        fieldOf("Ground hit", groundHit),
        fieldOf("Air hit", airHit),
    )

    return fieldList
}

private fun GBVSRMoveProperties.toPrimaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOf(
        mandatoryFieldOf("Guard", move.guard),
        mandatoryFieldOf("Active", move.active),
        mandatoryFieldOf("Recovery", move.recovery),
        mandatoryFieldOf("Invul", move.invulnerability),
    )

    return fieldList
}

private fun GBVSRMoveProperties.toSecondaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOfNotNull(
        fieldOf("Cancel", move.cancel),
        fieldOf("Level", level),
        fieldOf("Meter", meter),
        fieldOf("Cooldown", cooldown),
        fieldOf("Class", cls),
    )

    return fieldList
}

private fun MTFSMoveProperties.toPrimaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOfNotNull(
        mandatoryFieldOf("Guard", move.guard),
        mandatoryFieldOf("Active", move.active),
        mandatoryFieldOf("Recovery", move.recovery),
        mandatoryFieldOf("Invul", move.invulnerability),
        fieldOf("Cancel", move.cancel),
        fieldOf("Simple input", simpleInput),
        fieldOf("Level", level),
        fieldOf("Prorate", prorate),
        fieldOf("Meter gain", meterGain),
        fieldOf("Untech", untechAmount),
        fieldOf("Hitbox", hitboxCaption),
    )

    return fieldList
}
//endregion

//region SuperCombo
private fun SF6MoveProperties.toPrimaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOf(
        mandatoryFieldOf("Active", move.active),
        mandatoryFieldOf("Recovery", move.recovery),
        mandatoryFieldOf("Cancel", move.cancel),
        mandatoryFieldOf("Guard", move.guard),
    )

    return fieldList
}

private fun SF6MoveProperties.toSecondaryFields(): List<BotResponse.Field> {
    val fieldList = listOfNotNull(
        fieldOf("Perfect parry", perfParryAdv),
        fieldOf("Blockstun", blockStun),
        fieldOf("Hitstop", hitStop),
        fieldOf("DRc OH", DRcOH),
        fieldOf("DRc OB", DRcOB),
        fieldOf("DR DMG OH", driveDmgOnHit),
        fieldOf("DR DMG OB", driveDmgOnBlock),
        fieldOf("JGL st | inc | lim", mergedValueOf(jugStart, jugIncrease, jugLimit)),
    )

    return fieldList
}

private fun AVLMoveProperties.toPrimaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOf(
        mandatoryFieldOf("Active", move.active),
        mandatoryFieldOf("Recovery", move.recovery),
        mandatoryFieldOf("Guard", move.guard),
        mandatoryFieldOf("Flow", flow),
    )

    return fieldList
}

private fun AVLMoveProperties.toSecondaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOfNotNull(
        fieldOf("Cancel", move.cancel),
        fieldOf("Invul", move.invulnerability),
        fieldOf("Flow dmg", chiDamage),
    )

    return fieldList
}

private fun MKMoveProperties.toPrimaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOfNotNull(
        mandatoryFieldOf("Active", move.active),
        mandatoryFieldOf("Recovery", move.recovery),
        mandatoryFieldOf("Cancel", move.cancel),
        mandatoryFieldOf("Chip", chip),
        mandatoryFieldOf("Guard", move.guard),
        mandatoryFieldOf("OFB", flawlessBlockAdv),
        mandatoryFieldOf("Cost", cost),
        fieldOf("Invul", move.invulnerability),
        fieldOf("Hit cancel", hitCancelAdv),
        fieldOf("Block cancel", blockCancelAdv),
        fieldOf("Punish", punish),
    )

    return fieldList
}
//endregion

//region Mizuumi
private fun MBTLMoveProperties.toPrimaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOfNotNull(
        mandatoryFieldOf("Guard", move.guard),
        mandatoryFieldOf("Cancel", move.cancel),
        mandatoryFieldOf("Property", mizuumiProperty),
        mandatoryFieldOf("Cost", cost),
        mandatoryFieldOf("Attribute", attribute),
        mandatoryFieldOf("Active", move.active),
        mandatoryFieldOf("Recovery", move.recovery),
        mandatoryFieldOf("Overall", overall),
        mandatoryFieldOf("Invul", move.invulnerability),
        fieldOf("Input info", inputInfo),
        fieldOf("Subtitle", subtitle),
        fieldOf("Min damage", minDamage),
        fieldOf("Landing", landing),
    )

    return fieldList
}

private fun Uni2MoveProperties.toPrimaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOf(
        mandatoryFieldOf("Guard", move.guard),
        mandatoryFieldOf("Active", move.active),
        mandatoryFieldOf("Recovery", move.recovery),
        mandatoryFieldOf("Cancel", move.cancel),
        mandatoryFieldOf("Attribute", attribute),
        mandatoryFieldOf("Invul", move.invulnerability),
        mandatoryFieldOf("Property", mizuumiProperty),
    )

    return fieldList
}

private fun VSAVMoveProperties.toPrimaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOfNotNull(
        mandatoryFieldOf("Active", move.active),
        mandatoryFieldOf("Recovery", move.recovery),
        mandatoryFieldOf("Renda", renda),
        mandatoryFieldOf("Guard", move.guard),
        mandatoryFieldOf("Cancel", move.cancel),
        mandatoryFieldOf("Invul", move.invulnerability),
        mandatoryFieldOf("W-dmg", whiteDmg),
        mandatoryFieldOf("Gauge", meter),
        mandatoryFieldOf("Reaction", reaction),
        fieldOf("Curse time", curseTime),
    )

    return fieldList
}
//endregion

//region DreamCancel
private fun KOF15MoveProperties.toPrimaryFields(move: Move): List<BotResponse.Field> {
    val fieldList = listOf(
        mandatoryFieldOf("Guard", move.guard),
        mandatoryFieldOf("Active", move.active),
        mandatoryFieldOf("Cancel", move.cancel),
        mandatoryFieldOf("Recovery", move.recovery),
        mandatoryFieldOf("Invul", move.invulnerability),
        mandatoryFieldOf("Stun", stun),
    )

    return fieldList
}

private fun COTWMoveProperties.toPrimaryFields(): List<BotResponse.Field> {
    val fieldList = listOfNotNull(
        fieldOf("REV damage", revDamage),
    )

    return fieldList
}
//endregion