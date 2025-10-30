package com.shevie232.posttest4

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface KTPDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(ktp: KTP)

    @Update
    fun update(ktp: KTP)

    @Delete
    fun delete(ktp: KTP)

    @Query("DELETE FROM KTP")
    fun deleteAll()

    @Query("SELECT * FROM KTP WHERE id = :id")
    fun getKTPById(id: Int): KTP

    @Query("SELECT * FROM KTP ORDER BY id ASC")
    fun getAllKTP(): LiveData<List<KTP>>
}