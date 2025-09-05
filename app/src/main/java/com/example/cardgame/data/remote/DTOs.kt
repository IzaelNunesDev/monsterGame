package com.example.cardgame.data.remote

import com.example.cardgame.data.model.GameState
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
sealed class WebSocketMessage {
    abstract val type: String
}

// Outgoing messages
@Serializable
@SerialName("PLAYER_ACTION")
data class PlayerAction(override val type: String = "PLAYER_ACTION", val payload: ActionPayload) : WebSocketMessage()

@Serializable
data class ActionPayload(val action: String, val target_player_id: String? = null)

@Serializable
@SerialName("ACTION_RESPONSE")
data class ActionResponse(override val type: String = "ACTION_RESPONSE", val payload: ContestPayload) : WebSocketMessage()

@Serializable
data class ContestPayload(val contested: Boolean)

@Serializable
@SerialName("CHOOSE_MONSTER")
data class ChooseMonster(override val type: String = "CHOOSE_MONSTER", val payload: ChooseMonsterPayload) : WebSocketMessage()

@Serializable
data class ChooseMonsterPayload(val monster_name: String)

// Incoming messages
@Serializable
@SerialName("GAME_START")
data class GameStart(override val type: String, val message: String) : WebSocketMessage()

@Serializable
@SerialName("PRIVATE_STATE")
data class PrivateState(override val type: String, val cards: List<String>) : WebSocketMessage()

@Serializable
@SerialName("GAME_STATE_UPDATE")
data class GameStateUpdate(override val type: String, val payload: GameState) : WebSocketMessage()

val webSocketSerializersModule = SerializersModule {
    polymorphic(WebSocketMessage::class) {
        subclass(PlayerAction::class)
        subclass(ActionResponse::class)
        subclass(ChooseMonster::class)
        subclass(GameStart::class)
        subclass(PrivateState::class)
        subclass(GameStateUpdate::class)
    }
}
