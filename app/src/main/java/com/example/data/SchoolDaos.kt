package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SchoolProfileDao {
    @Query("SELECT * FROM school_profile WHERE id = 1")
    fun observeProfile(): Flow<SchoolProfileEntity?>

    @Query("SELECT * FROM school_profile WHERE id = 1")
    suspend fun getProfileOnce(): SchoolProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: SchoolProfileEntity)

    @Query("DELETE FROM school_profile")
    suspend fun clear()
}

@Dao
interface StaffDao {
    @Query("SELECT * FROM staff ORDER BY fullName ASC")
    fun observeAll(): Flow<List<StaffEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(staff: StaffEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<StaffEntity>): List<Long>

    @Update
    suspend fun update(staff: StaffEntity)

    @Delete
    suspend fun delete(staff: StaffEntity)

    @Query("DELETE FROM staff")
    suspend fun clear()
}

@Dao
interface SchoolClassDao {
    @Query("SELECT * FROM school_classes ORDER BY scheduleTime ASC, name ASC")
    fun observeAll(): Flow<List<SchoolClassEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(schoolClass: SchoolClassEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SchoolClassEntity>): List<Long>

    @Update
    suspend fun update(schoolClass: SchoolClassEntity)

    @Delete
    suspend fun delete(schoolClass: SchoolClassEntity)

    @Query("DELETE FROM school_classes")
    suspend fun clear()
}

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY gradeLevel ASC, fullName ASC")
    fun observeAll(): Flow<List<StudentEntity>>

    @Query("SELECT COUNT(*) FROM students")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(student: StudentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<StudentEntity>): List<Long>

    @Update
    suspend fun update(student: StudentEntity)

    @Delete
    suspend fun delete(student: StudentEntity)

    @Query("DELETE FROM students")
    suspend fun clear()
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance ORDER BY dateIso DESC, recordedAt DESC")
    fun observeAll(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE dateIso = :dateIso")
    fun observeByDate(dateIso: String): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: AttendanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<AttendanceEntity>)

    @Query("DELETE FROM attendance")
    suspend fun clear()
}

@Dao
interface GradeDao {
    @Query("SELECT * FROM grades ORDER BY dateIso DESC, id DESC")
    fun observeAll(): Flow<List<GradeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(grade: GradeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<GradeEntity>)

    @Update
    suspend fun update(grade: GradeEntity)

    @Delete
    suspend fun delete(grade: GradeEntity)

    @Query("DELETE FROM grades")
    suspend fun clear()
}

@Dao
interface FeeInvoiceDao {
    @Query("SELECT * FROM fee_invoices ORDER BY CASE status WHEN 'OVERDUE' THEN 0 WHEN 'PENDING' THEN 1 ELSE 2 END, dueDateIso ASC")
    fun observeAll(): Flow<List<FeeInvoiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(invoice: FeeInvoiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<FeeInvoiceEntity>)

    @Update
    suspend fun update(invoice: FeeInvoiceEntity)

    @Delete
    suspend fun delete(invoice: FeeInvoiceEntity)

    @Query("DELETE FROM fee_invoices")
    suspend fun clear()
}

@Dao
interface NoticeDao {
    @Query("SELECT * FROM notices ORDER BY pinned DESC, dateIso DESC, createdAt DESC")
    fun observeAll(): Flow<List<NoticeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notice: NoticeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<NoticeEntity>)

    @Update
    suspend fun update(notice: NoticeEntity)

    @Delete
    suspend fun delete(notice: NoticeEntity)

    @Query("DELETE FROM notices")
    suspend fun clear()
}
