package com.moons.dream.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.moons.dream.data.entity.DreamEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DreamDao {
    @Query("SELECT COUNT(*) FROM dreams")
    suspend fun count(): Int

    @Insert
    suspend fun insertAll(entries: List<DreamEntity>)

    @Query(
        """
        SELECT dreams.* FROM dreams
        JOIN dreams_fts ON dreams.rowid = dreams_fts.rowid
        WHERE dreams_fts MATCH :query
        ORDER BY dreams.keyword
        LIMIT 300
        """,
    )
    fun searchFts(query: String): Flow<List<DreamEntity>>

    @Query(
        """
        SELECT * FROM dreams
        WHERE keyword LIKE '%' || :query || '%'
        ORDER BY keyword
        LIMIT 300
        """,
    )
    fun searchLike(query: String): Flow<List<DreamEntity>>
}
