package com.galaxyfirm.app.data.repository

import com.galaxyfirm.app.data.model.local.HistoryDao
import com.galaxyfirm.app.data.model.local.HistoryEntity

class HistoryRepository(private val historyDao: HistoryDao) {

    suspend fun getAllHistoryList(): List<HistoryEntity> {
        return historyDao.getAllHistoryList()
    }

    suspend fun cleanUpHistory() {
        historyDao.cleanUpHistory()
    }

    suspend fun insert(entity: HistoryEntity) {
        historyDao.insert(entity)
    }

    suspend fun update(entity: HistoryEntity) {
        historyDao.update(entity)
    }

    suspend fun delete(model: String, csc: String) {
        historyDao.delete(model, csc)
    }

    suspend fun deleteAll() {
        historyDao.deleteAll()
    }
}