package com.example.xiaohongshu.service.Impl;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.xiaohongshu.recyclerview.bean.UserBean;
import com.example.xiaohongshu.data.database.MyDatabaseHelper;
import com.example.xiaohongshu.service.UserDao;

import java.util.ArrayList;
import java.util.List;

public class UserDaoImpl implements UserDao {
    private SQLiteDatabase db;

    public UserDaoImpl(SQLiteDatabase db) {
        this.db = db;
    }
    @Override
    public long insert(UserBean user) {
        ContentValues values = new ContentValues();
        values.put(MyDatabaseHelper.USER_ID, user.getId());
        values.put(MyDatabaseHelper.USER_NAME, user.getName());
        values.put(MyDatabaseHelper.USER_AGE, user.getAge());
        values.put(MyDatabaseHelper.USER_AVATAR, user.getImage_url());
        return db.insert(MyDatabaseHelper.TABLE_USERS, null, values);
    }

    @Override
    public List<UserBean> queryAll() {
        List<UserBean> userList = new ArrayList<>();
        Cursor cursor = db.query(MyDatabaseHelper.TABLE_USERS, null, null, null, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                UserBean user = new UserBean(
                        cursor.getLong(cursor.getColumnIndexOrThrow(MyDatabaseHelper.USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(MyDatabaseHelper.USER_NAME)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(MyDatabaseHelper.USER_AGE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(MyDatabaseHelper.USER_AVATAR))
                );
                userList.add(user);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return userList;
    }

    @Override
    public int update(UserBean user) {
        ContentValues values = new ContentValues();
        values.put(MyDatabaseHelper.USER_NAME, user.getName());
        values.put(MyDatabaseHelper.USER_AGE, user.getAge());
        values.put(MyDatabaseHelper.USER_AVATAR, user.getImage_url());
        String whereClause = MyDatabaseHelper.USER_ID + " = ?";
        String[] whereArgs = {String.valueOf(user.getId())};
        return db.update(MyDatabaseHelper.TABLE_USERS, values, whereClause, whereArgs);
    }

    @Override
    public int delete(Long userId) {
        String whereClause = MyDatabaseHelper.USER_ID + " = ?";
        String[] whereArgs = {String.valueOf(userId)};
        return db.delete(MyDatabaseHelper.TABLE_USERS, whereClause, whereArgs);
    }

    @Override
    public UserBean queryById(Long userId) {
        UserBean user = null;
        String[] columns = {
                MyDatabaseHelper.USER_ID,
                MyDatabaseHelper.USER_NAME,
                MyDatabaseHelper.USER_AGE,
                MyDatabaseHelper.USER_AVATAR
        };
        String selection = MyDatabaseHelper.USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};

        Cursor cursor = db.query(MyDatabaseHelper.TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            user = new UserBean(
                    cursor.getLong(cursor.getColumnIndexOrThrow(MyDatabaseHelper.USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(MyDatabaseHelper.USER_NAME)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(MyDatabaseHelper.USER_AGE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(MyDatabaseHelper.USER_AVATAR))
            );
            cursor.close();
        }
        return user;
    }
}
