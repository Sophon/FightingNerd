package io.github.sophon.wiki.app.service

import io.github.sophon.wiki.GetFiltersUseCase
import io.github.sophon.wiki.model.wiki.BBFilters
import io.github.sophon.wiki.model.Filter
import io.github.sophon.wiki.model.wiki.GGFilters
import io.github.sophon.wiki.model.wiki.MBFilters
import io.github.sophon.wiki.model.wiki.UniFilters
import io.github.sophon.wiki.model.wiki.VSAVFilters
import io.github.sophon.wiki.model.wiki.WavuFilters
import io.github.sophon.wiki.model.Game

internal class GetFiltersService : GetFiltersUseCase {
    override fun invoke(game: Game): Set<Filter> {
        val filters = when (game) {
            Game.Tekken8 -> setOf(
                WavuFilters.PowerCrush,
                WavuFilters.Heat,
                WavuFilters.Homing,
                WavuFilters.ThrowTekken,
                WavuFilters.Stance,
                WavuFilters.LowCrush,
                WavuFilters.HighCrush,
            )
            Game.Tag2 -> setOf(
                WavuFilters.Homing,
                WavuFilters.ThrowTekken,
                WavuFilters.Stance,
                WavuFilters.LowCrush,
                WavuFilters.HighCrush,
            )
            Game.Tekken5 -> setOf(
                WavuFilters.ThrowTekken,
                WavuFilters.Stance,
                WavuFilters.LowCrush,
                WavuFilters.HighCrush,
            )

            Game.BBCF,
            Game.BBTag,
                -> setOf(BBFilters.Invincible)
            Game.GGST,
            Game.GGXRD,
                -> setOf(GGFilters.Invincible)

            Game.MBTL -> setOf(MBFilters.Invincible)
            Game.Uni2 -> setOf(UniFilters.Invincible)
            Game.VSAV -> setOf(VSAVFilters.Invincible)

            Game.StreetFighter6,
            Game.MK1,
            Game.AVL,
            Game.Xko,
            Game.KoFXV,
            Game.COTW,
            Game.DBFZ,
            Game.GBVSR,
            Game.MTFS,
            Game.ROA2 -> emptySet()
        }
        return filters
    }
}
