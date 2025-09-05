package com.example.cardgame.data.remote

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

interface MonsterCoupApi {
    suspend fun createGame(playerId: String): String
    suspend fun joinGame(gameId: String, playerId: String): Boolean
}

class MonsterCoupApiImpl : MonsterCoupApi {

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
    }

    private val baseUrl = "http://10.0.2.2:8080" // For Android emulator, 10.0.2.2 is localhost

    override suspend fun createGame(playerId: String): String {
        val response: HttpResponse = client.post("$baseUrl/create-game") {
            contentType(ContentType.Application.Json)
            // O backend espera um corpo JSON, então vamos enviar um
            // objeto simples. Se o backend espera um form parameter,
            // isso precisará ser ajustado.
            setBody(mapOf("player_id" to playerId))
        }
        // O backend retorna o game_id no corpo da resposta
        return response.bodyAsText().replace("\"", "")
    }

    override suspend fun joinGame(gameId: String, playerId: String): Boolean {
        val response: HttpResponse = client.post("$baseUrl/join-game/$gameId/$playerId")
        return response.status.isSuccess()
    }
}
