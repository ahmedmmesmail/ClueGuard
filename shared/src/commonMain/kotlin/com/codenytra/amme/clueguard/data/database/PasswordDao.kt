package com.codenytra.amme.clueguard.data.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import com.codenytra.amme.clueguard.data.model.BackupEntry
import com.codenytra.amme.clueguard.data.model.PasswordEntity
import com.codenytra.amme.clueguard.security.EncryptionManager
import com.codenytra.amme.clueguard.security.SecurityResult
import kotlinx.coroutines.flow.Flow

@Dao
interface PasswordDao {
    @Insert
    suspend fun insert(password: PasswordEntity)

    @Query("SELECT count(*) FROM passwordEntity")
    suspend fun count(): Int

    @Query("SELECT * FROM passwordEntity ORDER BY platform COLLATE NOCASE")
    fun getAllAsFlow(): Flow<List<PasswordEntity>>

    @Query("SELECT * FROM passwordEntity ORDER BY platform COLLATE NOCASE")
    suspend fun getAll(): List<PasswordEntity>

    @Query("SELECT * FROM passwordEntity WHERE id = :id")
    suspend fun findById(id: Int): PasswordEntity?

    @Query("DELETE FROM passwordEntity WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Update()
    suspend fun update(password: PasswordEntity)

    @Query("DELETE FROM passwordEntity")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(passwords: List<PasswordEntity>)
    {
        deleteAll()
        passwords.forEach { insert(it) }
    }

}
