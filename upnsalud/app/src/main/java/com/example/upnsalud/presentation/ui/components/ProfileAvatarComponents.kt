package com.example.upnsalud.presentation.ui.components

import com.example.upnsalud.domain.model.Gender

fun avatarEmojiForGender(gender: Gender): String {
    return when (gender) {
        Gender.MALE -> "👨‍🎓"
        Gender.FEMALE -> "👩‍🎓"
        Gender.OTHER -> "🧑‍🎓"
        Gender.UNSPECIFIED -> "🧑‍🎓"
    }
}