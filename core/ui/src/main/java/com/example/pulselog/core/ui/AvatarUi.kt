package com.example.pulselog.core.ui

import androidx.annotation.DrawableRes
import com.example.pulselog.core.model.perferences.Avatar

@DrawableRes
fun Avatar.drawableRes(): Int = when (this) {
    Avatar.FOX -> R.drawable.avatar_fox
    Avatar.PANDA -> R.drawable.avatar_panda
    Avatar.OWL -> R.drawable.avatar_owl
    Avatar.CAT -> R.drawable.avatar_cat
    Avatar.FROG -> R.drawable.avatar_frog
    Avatar.BEAR -> R.drawable.avatar_bear
    Avatar.RABBIT -> R.drawable.avatar_rabbit
    Avatar.PENGUIN -> R.drawable.avatar_penguin
}

fun Avatar.label(): String = when (this) {
    Avatar.FOX -> "Fox"
    Avatar.PANDA -> "Panda"
    Avatar.OWL -> "Owl"
    Avatar.CAT -> "Cat"
    Avatar.FROG -> "Frog"
    Avatar.BEAR -> "Bear"
    Avatar.RABBIT -> "Rabbit"
    Avatar.PENGUIN -> "Penguin"
}
