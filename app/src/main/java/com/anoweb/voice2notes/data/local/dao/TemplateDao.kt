package com.anoweb.voice2notes.data.local.dao

import androidx.room.*
import com.anoweb.voice2notes.data.local.entity.Template
import com.anoweb.voice2notes.data.model.TemplateType
import kotlinx.coroutines.flow.Flow


/**
 * Author: Mahmood Ahmad
 */


@Dao
interface TemplateDao {

    @Query("SELECT * FROM templates ORDER BY updatedAt DESC")
    fun getAllTemplates(): Flow<List<Template>>

    @Query("SELECT * FROM templates WHERE templateType = :type ORDER BY updatedAt DESC")
    fun getTemplatesByType(type: TemplateType): Flow<List<Template>>

    @Query("SELECT * FROM templates WHERE id = :id")
    fun getTemplateById(id: Long): Flow<Template?>

    @Insert
    suspend fun insertTemplate(template: Template): Long

    @Update
    suspend fun updateTemplate(template: Template)

    @Delete
    suspend fun deleteTemplate(template: Template)

    @Query("DELETE FROM templates WHERE id = :id")
    suspend fun deleteTemplateById(id: Long)

    @Query("SELECT * FROM templates WHERE title LIKE '%' || :searchQuery || '%' OR notes LIKE '%' || :searchQuery || '%'")
    fun searchTemplates(searchQuery: String): Flow<List<Template>>
}

