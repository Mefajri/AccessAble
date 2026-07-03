package com.fajri.accesable.repository

import com.fajri.accesable.database.ReminderDao
import com.fajri.accesable.database.ReminderEntity
import com.fajri.accesable.database.TransactionDao
import com.fajri.accesable.database.TransactionEntity
import com.fajri.accesable.database.ContactDao
import com.fajri.accesable.database.ContactEntity
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val transactionDao: TransactionDao,
    private val reminderDao: ReminderDao,
    private val contactDao: ContactDao
) {
    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
    val allReminders: Flow<List<ReminderEntity>> = reminderDao.getAllReminders()
    val allContacts: Flow<List<ContactEntity>> = contactDao.getAllContacts()

    suspend fun insertTransaction(transaction: TransactionEntity) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun deleteTransaction(id: Int) {
        transactionDao.deleteTransaction(id)
    }

    suspend fun clearAllTransactions() {
        transactionDao.deleteAll()
    }

    suspend fun insertReminder(reminder: ReminderEntity) {
        reminderDao.insertReminder(reminder)
    }

    suspend fun updateReminder(reminder: ReminderEntity) {
        reminderDao.updateReminder(reminder)
    }

    suspend fun deleteReminder(id: Int) {
        reminderDao.deleteReminder(id)
    }

    suspend fun insertContact(contact: ContactEntity) {
        contactDao.insertContact(contact)
    }

    suspend fun deleteContact(id: Int) {
        contactDao.deleteContact(id)
    }
}
