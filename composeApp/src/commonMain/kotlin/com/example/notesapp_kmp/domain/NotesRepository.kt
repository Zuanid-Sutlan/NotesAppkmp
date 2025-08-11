package com.example.notesapp_kmp.domain

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.annotations.SupabaseExperimental
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.selectAsFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.time.Instant


@Serializable
data class Note(
    val id: Int,
    val body: String
)

sealed interface NotesRepository {

    suspend fun retrieveMessages(): Flow<List<Note>>

    suspend fun createMessage(content: String): Note

    suspend fun deleteMessage(id: Int)

}

internal class NotesRepositoryImpl(private val client: SupabaseClient): NotesRepository {

    private val table = client.postgrest["notes"]

    @OptIn(SupabaseExperimental::class)
    override suspend fun retrieveMessages(): Flow<List<Note>> = table.selectAsFlow(Note::id)

    override suspend fun createMessage(content: String): Note {
        val msg = table.insert(buildJsonObject {
            put("body", content)
        }) { select() }.decodeSingle<Note>()
        return msg
    }

    override suspend fun deleteMessage(id: Int) {
        table.delete {
            filter {
                Note::id eq id
            }
        }
    }

}