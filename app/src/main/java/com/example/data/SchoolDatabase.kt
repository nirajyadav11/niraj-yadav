package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SchoolProfileEntity::class,
        StaffEntity::class,
        SchoolClassEntity::class,
        StudentEntity::class,
        AttendanceEntity::class,
        GradeEntity::class,
        FeeInvoiceEntity::class,
        NoticeEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SchoolDatabase : RoomDatabase() {
    abstract fun schoolProfileDao(): SchoolProfileDao
    abstract fun staffDao(): StaffDao
    abstract fun schoolClassDao(): SchoolClassDao
    abstract fun studentDao(): StudentDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun gradeDao(): GradeDao
    abstract fun feeInvoiceDao(): FeeInvoiceDao
    abstract fun noticeDao(): NoticeDao

    companion object {
        @Volatile
        private var INSTANCE: SchoolDatabase? = null

        fun getInstance(context: Context): SchoolDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SchoolDatabase::class.java,
                    "scholarshq.db"
                ).build().also { INSTANCE = it }
            }
    }
}
