package com.oatime.app;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface AppDao {

    // Akun
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void putUser(Entities.UserE u);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    Entities.UserE getUser(String email);

    // Profil pengobatan
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void putProfile(Entities.ProfileE p);

    @Query("SELECT * FROM profiles WHERE email = :email LIMIT 1")
    Entities.ProfileE getProfile(String email);

    @Query("DELETE FROM profiles WHERE email = :email")
    void delProfile(String email);

    // Jadwal obat
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void putSchedules(List<Entities.ScheduleE> list);

    @Query("SELECT * FROM schedules WHERE email = :email ORDER BY hour, minute")
    List<Entities.ScheduleE> getSchedules(String email);

    @Query("DELETE FROM schedules WHERE email = :email")
    void delSchedules(String email);

    // Konsumsi obat
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void putIntakes(List<Entities.IntakeE> list);

    @Query("SELECT * FROM intakes WHERE email = :email ORDER BY date, at")
    List<Entities.IntakeE> getIntakes(String email);

    @Query("DELETE FROM intakes WHERE email = :email")
    void delIntakes(String email);

    // Keluhan
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void putComplaints(List<Entities.ComplaintE> list);

    @Query("SELECT * FROM complaints WHERE email = :email ORDER BY whenAt")
    List<Entities.ComplaintE> getComplaints(String email);

    @Query("DELETE FROM complaints WHERE email = :email")
    void delComplaints(String email);

    // Resep
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void putPrescriptions(List<Entities.PrescriptionE> list);

    @Query("SELECT * FROM prescriptions WHERE email = :email ORDER BY date")
    List<Entities.PrescriptionE> getPrescriptions(String email);

    @Query("DELETE FROM prescriptions WHERE email = :email")
    void delPrescriptions(String email);
}
