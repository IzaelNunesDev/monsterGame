package com.example.cardgame.data.model

import kotlinx.serialization.Serializable

@Serializable
data class GameState(
    val gameId: String,
    val players: List<Player>,
    val currentPlayerId: String,
    val gameLog: List<String>
)
