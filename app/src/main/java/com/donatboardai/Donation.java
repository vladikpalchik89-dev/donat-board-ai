package com.donatboardai;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "donations",
        foreignKeys = @ForeignKey(
                entity = Donor.class,
                parentColumns = "id",
                childColumns = "donorId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = @Index("donorId")
)
public class Donation {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "donorId")
    public long donorId;

    @ColumnInfo(name = "amountKopecks")
    public long amountKopecks;

    @ColumnInfo(name = "timestamp")
    public long timestamp;

    public Donation() {
    }

    public Donation(long donorId, long amountKopecks, long timestamp) {
        this.donorId = donorId;
        this.amountKopecks = amountKopecks;
        this.timestamp = timestamp;
    }
}
