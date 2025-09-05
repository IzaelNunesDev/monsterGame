package com.example.cardgame.data.repository

import com.example.cardgame.data.model.GameState
import com.example.cardgame.data.remote.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map

class GameRepository(
    private val api: MonsterCoupApi,
    private val webSocketClient: WebSocketClient
) {

    suspend fun createGame(playerId: String): String {
        return api.createGame(playerId)
    }

    suspend fun joinGame(gameId: String, playerId: String): Boolean {
        val success = api.joinGame(gameId, playerId)
        if (success) {
            webSocketClient.connect(gameId, playerId)
        }
        return success
    }

    fun observeGameState(): Flow<GameState> {
        return webSocketClient.observeMessages()
            .filterIsInstance<GameStateUpdate>()
            .map { it.payload }
    }

    fun observePrivateState(): Flow<PrivateState> {
        return webSocketClient.observeMessages()
            .filterIsInstance<PrivateState>()
    }

    fun observeGameStart(): Flow<GameStart> {
        return webSocketClient.observeMessages()
            .filterIsInstance<GameStart>()
    }

    suspend fun sendAction(action: String, targetPlayerId: String? = null) {
        val payload = ActionPayload(action, targetPlayerId)
        webSocketClient.send(PlayerAction(payload = payload))
    }

    suspend fun sendContestResponse(contested: Boolean) {
        val payload = ContestPayload(contested)
        webSocketClient.send(ActionResponse(payload = payload))
    }

    suspend fun sendMonsterChoice(monsterName: String) {
        val payload = ChooseMonsterPayload(monsterName)
        webSocketClient.send(ChooseMonster(payload = payload))
    }

    suspend fun closeConnection() {
        webSocketClient.close()
    }
}
