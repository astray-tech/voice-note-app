package com.anoweb.voice2notes.data.local.convertors

import com.anoweb.voice2notes.data.local.entity.FolderEntity
import com.anoweb.voice2notes.data.model.Folder


/**
 * Author: Mahmood Ahmad
 */


fun FolderEntity.toFolder(recordingCount: Int = 0): Folder {
    return Folder(
        id = this.id,
        name = this.name,
        createdAt = this.createdAt,
        dateCreated = this.dateCreated,
        timeCreated = this.timeCreated,
        isDefault = this.isDefault,
        recordingCount = recordingCount
    )
}

fun Folder.toEntity(): FolderEntity {
    return FolderEntity(
        id = this.id,
        name = this.name,
        createdAt = this.createdAt,
        dateCreated = this.dateCreated,
        timeCreated = this.timeCreated,
        isDefault = this.isDefault
    )
}