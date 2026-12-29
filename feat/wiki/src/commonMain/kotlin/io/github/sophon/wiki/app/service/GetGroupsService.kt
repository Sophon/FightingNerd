package io.github.sophon.wiki.app.service

import io.github.sophon.wiki.GetGroupsUseCase
import io.github.sophon.wiki.model.wiki.AVLGroups
import io.github.sophon.wiki.model.wiki.BBCFGroups
import io.github.sophon.wiki.model.wiki.BBTagGroups
import io.github.sophon.wiki.model.wiki.COTWGroups
import io.github.sophon.wiki.model.wiki.DBFZGroups
import io.github.sophon.wiki.model.wiki.DreamCancelGroups
import io.github.sophon.wiki.model.wiki.GBVSRGroups
import io.github.sophon.wiki.model.wiki.GGSTGroups
import io.github.sophon.wiki.model.wiki.GGXrdGroups
import io.github.sophon.wiki.model.Group
import io.github.sophon.wiki.model.wiki.KofGroups
import io.github.sophon.wiki.model.wiki.MBGroups
import io.github.sophon.wiki.model.wiki.MTFSGroups
import io.github.sophon.wiki.model.wiki.MizuumiGroups
import io.github.sophon.wiki.model.wiki.RoaGroups
import io.github.sophon.wiki.model.wiki.SFGroups
import io.github.sophon.wiki.model.wiki.UniGroups
import io.github.sophon.wiki.model.wiki.WavuGroups
import io.github.sophon.wiki.model.Game

/**
 * [extras] are Tekken stances - each becomes its own group after the generic ones.
 */
internal class GetGroupsService : GetGroupsUseCase {
    @Suppress("LongMethod", "CyclomaticComplexMethod")
    override fun invoke(
        game: Game,
        extras: List<String>,
    ): List<Group> {
        val groups = when (game) {
            Game.Tekken8 -> listOf(
                WavuGroups.Heat,
                WavuGroups.Neutral,
                WavuGroups.Forward,
                WavuGroups.DownForward,
                WavuGroups.Down,
                WavuGroups.DownBack,
                WavuGroups.Back,
                WavuGroups.Up,
                WavuGroups.Motion,
                WavuGroups.Crouch,
                WavuGroups.WS,
            ) + extras.map { WavuGroups.Stance(it) }
            Game.Tag2 -> listOf(
                WavuGroups.Neutral,
                WavuGroups.Forward,
                WavuGroups.DownForward,
                WavuGroups.Down,
                WavuGroups.DownBack,
                WavuGroups.Back,
                WavuGroups.Up,
                WavuGroups.Motion,
                WavuGroups.Crouch,
                WavuGroups.WS,
            ) + extras.map { WavuGroups.Stance(it) }
            Game.Tekken5 -> listOf(
                WavuGroups.Neutral,
                WavuGroups.Forward,
                WavuGroups.DownForward,
                WavuGroups.Down,
                WavuGroups.DownBack,
                WavuGroups.Back,
                WavuGroups.Up,
                WavuGroups.Motion,
                WavuGroups.Crouch,
                WavuGroups.WS,
            ) + extras.map { WavuGroups.Stance(it) }

            Game.StreetFighter6 -> listOf(
                SFGroups.Normal,
                SFGroups.Throw,
                SFGroups.Special,
                SFGroups.Drive,
                SFGroups.Super,
                SFGroups.Taunt,
            )
            Game.AVL -> listOf(
                AVLGroups.Normal,
                AVLGroups.Special,
                AVLGroups.Flow,
                AVLGroups.Super,
            )

            Game.KoFXV -> listOf(
                DreamCancelGroups.Normal,
                KofGroups.Rush,
                KofGroups.Throw,
                DreamCancelGroups.Special,
                KofGroups.Climax,
            )
            Game.COTW -> listOf(
                DreamCancelGroups.Normal,
                COTWGroups.Combination,
                COTWGroups.Throw,
                COTWGroups.Rev,
                COTWGroups.FeintDodge,
                DreamCancelGroups.Special,
                COTWGroups.HiddenGear,
            )

            Game.GGST -> listOf(
                GGSTGroups.Normal,
                GGSTGroups.Universal,
                GGSTGroups.Special,
                GGSTGroups.Super,
            )
            Game.BBCF -> listOf(
                BBCFGroups.Normal,
                BBCFGroups.Universal,
                BBCFGroups.Special,
                BBCFGroups.Super,
                BBCFGroups.Exceed,
                BBCFGroups.Astral,
            )
            Game.GGXRD -> listOf(
                GGXrdGroups.Normal,
                GGXrdGroups.Universal,
                GGXrdGroups.Special,
                GGXrdGroups.Overdrive,
                GGXrdGroups.InstantKill,
            )
            Game.BBTag -> listOf(
                BBTagGroups.Normal,
                BBTagGroups.Universal,
                BBTagGroups.Skill,
                BBTagGroups.ExtraSkill,
                BBTagGroups.PartnerSkill,
                BBTagGroups.DistortionSkill,
                BBTagGroups.DistortionSkillDuo,
                BBTagGroups.AstralHeat,
            )
            Game.DBFZ -> listOf(
                DBFZGroups.Normal,
                DBFZGroups.Special,
                DBFZGroups.Assist,
                DBFZGroups.Super,
            )
            Game.GBVSR -> listOf(
                GBVSRGroups.Normal,
                GBVSRGroups.Universal,
                GBVSRGroups.Special,
                GBVSRGroups.Unique,
                GBVSRGroups.Super,
            )
            Game.MTFS -> listOf(
                MTFSGroups.Normal,
                MTFSGroups.Special,
                MTFSGroups.Unique,
                MTFSGroups.Assist,
                MTFSGroups.Super,
                MTFSGroups.Tokon,
            )

            Game.MBTL -> listOf(
                MizuumiGroups.Normal,
                MBGroups.Universal,
                MizuumiGroups.Special,
                MBGroups.Super,
            )
            Game.Uni2 -> listOf(
                UniGroups.Normal,
                UniGroups.Universal,
                UniGroups.Special,
                UniGroups.Super,
            )
            Game.VSAV -> listOf(
                MizuumiGroups.Normal,
                MizuumiGroups.Special,
            )

            Game.ROA2 -> listOf(
                RoaGroups.Normal,
                RoaGroups.Strong,
                RoaGroups.Aerial,
                RoaGroups.Special,
                RoaGroups.Throw,
            )

            Game.MK1,
            Game.Xko -> emptyList()
        }
        return groups
    }
}

