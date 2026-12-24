package com.example.mymandarin

/**
 * Defines the only supported translation routes.
 * ZH_HANT is a Mandarin display script, not a separate translation language.
 */
object TranslationPlan {
    private val translationTargets = listOf(Lang.DE, Lang.EN, Lang.ZH)

    fun targetsFor(source: Lang): List<Lang> {
        require(source != Lang.YUE) {
            "This legacy language entry is not supported. Choose German, English or Mandarin."
        }
        return translationTargets.filter { target ->
            target != source && !(source.isMandarin && target.isMandarin)
        }
    }
}
