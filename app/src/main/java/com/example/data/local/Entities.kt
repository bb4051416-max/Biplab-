package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import com.example.data.model.ReferredFriend
import com.example.data.model.TransactionRecord
import com.example.data.model.TxStatus
import com.example.data.model.TxType
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val amount: Double,
    val type: String,
    val status: String,
    val dateLabel: String,
    val timeLabel: String,
    val timestampMillis: Long,
    val referenceId: String,
    val cashbackEarned: Double,
    val categoryTag: String,
) {
    fun toDomain() = TransactionRecord(
        id = id,
        title = title,
        subtitle = subtitle,
        amount = amount,
        type = runCatching { TxType.valueOf(type) }.getOrDefault(TxType.DEBIT),
        status = runCatching { TxStatus.valueOf(status) }.getOrDefault(TxStatus.SUCCESS),
        dateLabel = dateLabel,
        timeLabel = timeLabel,
        timestampMillis = timestampMillis,
        referenceId = referenceId,
        cashbackEarned = cashbackEarned,
        categoryTag = categoryTag,
    )
}

fun TransactionRecord.toEntity() = TransactionEntity(
    id = id,
    title = title,
    subtitle = subtitle,
    amount = amount,
    type = type.name,
    status = status.name,
    dateLabel = dateLabel,
    timeLabel = timeLabel,
    timestampMillis = timestampMillis,
    referenceId = referenceId,
    cashbackEarned = cashbackEarned,
    categoryTag = categoryTag,
)

@Entity(tableName = "referrals")
data class ReferralEntity(
    @PrimaryKey val id: String,
    val name: String,
    val maskedPhone: String,
    val joinedDate: String,
    val status: String,
    val bonusEarned: Double,
) {
    fun toDomain() = ReferredFriend(
        id = id,
        name = name,
        maskedPhone = maskedPhone,
        joinedDate = joinedDate,
        status = status,
        bonusEarned = bonusEarned,
    )
}

fun ReferredFriend.toEntity() = ReferralEntity(
    id = id,
    name = name,
    maskedPhone = maskedPhone,
    joinedDate = joinedDate,
    status = status,
    bonusEarned = bonusEarned,
)

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<TransactionEntity>)
}

@Dao
interface ReferralDao {
    @Query("SELECT * FROM referrals ORDER BY id ASC")
    fun observeAll(): Flow<List<ReferralEntity>>

    @Query("SELECT COUNT(*) FROM referrals")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ReferralEntity>)
}
