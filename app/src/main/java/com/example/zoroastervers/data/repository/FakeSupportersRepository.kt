package com.example.zoroastervers.data.repository

import com.example.zoroastervers.data.models.Supporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakeSupportersRepository : SupportersRepository {

    private val _supporters = MutableStateFlow(
        listOf(
            Supporter(id = "1", name = "Arash", initials = "AR", email = null, badges = emptyList()),
            Supporter(id = "2", name = "Mandana", initials = "MN", email = null, badges = emptyList()),
            Supporter(id = "3", name = "Shahrzad", initials = "SZ", email = null, badges = emptyList()),
            Supporter(id = "4", name = "Luka", initials = "LK", email = null, badges = emptyList()),
            Supporter(id = "5", name = "Jamasp", initials = "JD", email = null, badges = listOf("🏆"))
        )
    )

    override fun getSupporters(): Flow<List<Supporter>> = _supporters.asStateFlow()

    override suspend fun addSupporter(supporter: Supporter) {
        delay(500) // Simulate network delay
        _supporters.update { it + supporter }
    }
}
