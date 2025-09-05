package com.example.cardgame.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Player(
    val id: String,
    val coins: Int,
    val cards: List<Card>,
    val revealedCards: List<Card>
)

@Serializable
data class Card(
    val name: String,
    val isRevealed: Boolean
)
