package com.example.cardgame.data.remote

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.websocket.*
import io.ktor.serialization.kotlinx.*
import io.ktor.websocket.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.serialization.json.Json

class WebSocketClient {

    private val json = Json {
        serializersModule = webSocketSerializersModule
        classDiscriminator = "type"
        ignoreUnknownKeys = true
    }

    private val client = HttpClient(CIO) {
        install(WebSockets) {
            contentConverter = KotlinxWebsocketSerializationConverter(json)
        }
    }

    private var session: DefaultClientWebSocketSession? = null

    suspend fun connect(gameId: String, playerId: String) {
        if (session != null) return
        try {
            session = client.webSocketSession(
                method = io.ktor.http.HttpMethod.Get,
                host = "10.0.2.2",
                port = 8080,
                path = "/ws/$gameId/$playerId"
            )
        } catch (e: Exception) {
            // Handle connection error
            e.printStackTrace()
        }
    }

    suspend fun send(message: WebSocketMessage) {
        try {
            session?.sendSerialized(message)
        } catch (e: Exception) {
            // Handle send error
            e.printStackTrace()
        }
    }

    fun observeMessages(): Flow<WebSocketMessage> {
        return session?.incoming?.consumeAsFlow()?.mapNotNull {
            try {
                session?.converter?.deserialize(it) as? WebSocketMessage
            } catch (e: Exception) {
                // Handle deserialization error
                e.printStackTrace()
                null
            }
        } ?: kotlinx.coroutines.flow.emptyFlow()
    }

    suspend fun close() {
        session?.close()
        session = null
    }
}
