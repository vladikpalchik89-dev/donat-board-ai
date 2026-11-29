package com.donatboardai;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import java.util.List;

@Dao
public interface DonorDao {

    @Query("SELECT d.id AS id, d.nickname AS nickname, " +
            "COALESCE(SUM(dn.amountKopecks), 0) AS totalKopecks, " +
            "COUNT(dn.id) AS donationsCount " +
            "FROM donors d LEFT JOIN donations dn ON dn.donorId = d.id " +
            "GROUP BY d.id " +
            "HAVING SUM(dn.amountKopecks) > 0 " +
            "ORDER BY totalKopecks DESC, d.nickname COLLATE NOCASE ASC")
    LiveData<List<DonorSummary>> observeDonors();

    @Query("SELECT COALESCE(SUM(amountKopecks), 0) FROM donations")
    LiveData<Long> observeTotal();

    @Query("SELECT COUNT(DISTINCT donorId) FROM donations")
    LiveData<Integer> observeDonorCount();

    @Query("SELECT dn.id AS id, dn.donorId AS donorId, d.nickname AS nickname, " +
            "dn.amountKopecks AS amountKopecks, dn.timestamp AS timestamp " +
            "FROM donations dn INNER JOIN donors d ON d.id = dn.donorId " +
            "ORDER BY dn.timestamp DESC, dn.id DESC")
    LiveData<List<DonationRow>> observeAllDonations();

    @Query("SELECT dn.id AS id, dn.donorId AS donorId, d.nickname AS nickname, " +
            "dn.amountKopecks AS amountKopecks, dn.timestamp AS timestamp " +
            "FROM donations dn INNER JOIN donors d ON d.id = dn.donorId " +
            "WHERE dn.donorId = :donorId " +
            "ORDER BY dn.timestamp DESC, dn.id DESC")
    LiveData<List<DonationRow>> observeDonations(long donorId);

    @Query("SELECT * FROM donors WHERE nickname = :nickname COLLATE NOCASE LIMIT 1")
    Donor findDonorByNickname(String nickname);

    @Query("SELECT * FROM donors WHERE id = :donorId")
    Donor findDonorById(long donorId);

    @Query("SELECT COUNT(*) FROM donors WHERE nickname = :nickname COLLATE NOCASE AND id != :donorId")
    int countOtherDonorsWithNickname(String nickname, long donorId);

    @Query("SELECT COUNT(*) FROM donations WHERE donorId = :donorId")
    int countDonations(long donorId);

    @Insert
    long insertDonor(Donor donor);

    @Insert
    long insertDonation(Donation donation);

    @Update
    void updateDonor(Donor donor);

    @Query("DELETE FROM donations WHERE id = :id")
    void deleteDonationById(long id);

    @Query("DELETE FROM donors WHERE id = :donorId")
    void deleteDonorById(long donorId);

    @Query("DELETE FROM donations")
    void deleteAllDonations();

    @Query("DELETE FROM donors")
    void deleteAllDonors();

    @Transaction
    default void deleteDonationAndCleanup(long donationId, long donorId) {
        deleteDonationById(donationId);
        if (countDonations(donorId) == 0) {
            deleteDonorById(donorId);
        }
    }

    @Transaction
    default void deleteDonorWithDonations(long donorId) {
        deleteDonorById(donorId);
    }

    @Transaction
    default void clearAll() {
        deleteAllDonations();
        deleteAllDonors();
    }
}
