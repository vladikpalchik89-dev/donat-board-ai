package com.donatboardai;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "donors")
public class Donor {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "nickname")
    public String nickname;

    @ColumnInfo(name = "createdAt")
    public long createdAt;

    public Donor() {
    }

    public Donor(String nickname, long createdAt) {
        this.nickname = nickname;
        this.createdAt = createdAt;
    }
}
