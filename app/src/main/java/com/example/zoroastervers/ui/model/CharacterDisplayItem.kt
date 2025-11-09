package com.example.zoroastervers.ui.model

import com.example.zoroastervers.network.model.Character

/**
 * UI model for character display items
 */
data class CharacterDisplayItem(
    val id: String,
    val name: String,
    val slug: String,
    val description: String,
    val characterType: String, // Required parameter
    val portraitUrl: String?, // Required parameter
    val colorTheme: String, // Required parameter
    val significance: String? = null, // Legacy field
    val profileImageUrl: String? = null, // Legacy field
    val biography: String? = null, // Legacy field
    val birthDate: String? = null,
    val deathDate: String? = null,
    val relatedBooksCount: Int = 0
) {
    companion object {
        /**
         * Create CharacterDisplayItem from Character
         */
        fun fromCharacter(character: Character): CharacterDisplayItem {
            return CharacterDisplayItem(
                id = character.id,
                name = character.name,
                slug = character.slug,
                description = character.description ?: "",
                characterType = character.occupation ?: "Unknown", // Map occupation to characterType
                portraitUrl = character.profileImageUrl, // Use profileImageUrl field from network model
                colorTheme = "#000000", // Default color theme since not in network model
                significance = character.significance,
                profileImageUrl = character.profileImageUrl,
                biography = character.biography,
                birthDate = character.birthDate,
                deathDate = character.deathDate,
                relatedBooksCount = character.relatedBooks?.size ?: 0 // Use relatedBooks size
            )
        }
    }
}