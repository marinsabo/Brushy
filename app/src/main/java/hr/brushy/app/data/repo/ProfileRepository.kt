package hr.brushy.app.data.repo

import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.DayRules
import hr.brushy.app.data.db.ChildProfileEntity
import hr.brushy.app.data.db.ProfileDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate

data class ChildProfile(val name: String, val birthYear: Int, val createdAt: Instant)

/** The single child profile (validate input with `ProfileRules` first). */
class ProfileRepository(private val dao: ProfileDao, private val clock: Clock) {
    val profile: Flow<ChildProfile?> = dao.observe().map { it?.toModel() }

    suspend fun get(): ChildProfile? = dao.get()?.toModel()

    /** Creates or updates the profile; the creation time is kept on updates. */
    suspend fun save(name: String, birthYear: Int) {
        val createdAt = dao.get()?.createdAt ?: clock.now().toEpochMilli()
        dao.upsert(ChildProfileEntity(name = name, birthYear = birthYear, createdAt = createdAt))
    }

    /** Local date the profile was created (bounds parent repairs and calendar months). */
    suspend fun createdOn(): LocalDate? = dao.get()?.let { DayRules.localDate(Instant.ofEpochMilli(it.createdAt), clock.zone()) }

    private fun ChildProfileEntity.toModel() = ChildProfile(name, birthYear, Instant.ofEpochMilli(createdAt))
}
