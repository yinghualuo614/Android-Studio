package com.example.xiaohongshu.service.Impl;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.xiaohongshu.data.database.MyDatabaseHelper;
import com.example.xiaohongshu.recyclerview.bean.BlogsBean;
import com.example.xiaohongshu.service.BlogsDao;

import java.util.ArrayList;
import java.util.List;

public class BlogsDaoImpl implements BlogsDao {
    private SQLiteDatabase db;

    public BlogsDaoImpl(SQLiteDatabase db) {
        this.db = db;
    }
    @Override
    public Long insert(BlogsBean blog) {
        ContentValues values = new ContentValues();
        values.put(MyDatabaseHelper.BLOGS_ID, blog.getId());
        values.put(MyDatabaseHelper.USER_ID, blog.getUserId());
        values.put(MyDatabaseHelper.BLOGS_TITLE, blog.getTitle());
        values.put(MyDatabaseHelper.BLOGS_DETAIL, blog.getDetail());
        values.put(MyDatabaseHelper.BLOGS_LIKES, blog.getLikes());
        values.put(MyDatabaseHelper.BLOGS_CREATED_AT, System.currentTimeMillis());
        return db.insert(MyDatabaseHelper.TABLE_BLOGS, null, values);
    }

    @Override
    public List<BlogsBean> queryAll() {
        List<BlogsBean> blogsList = new ArrayList<>();
        Cursor cursor = db.query(MyDatabaseHelper.TABLE_BLOGS, null, null, null, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                BlogsBean blog = new BlogsBean(
                        cursor.getLong(cursor.getColumnIndexOrThrow(MyDatabaseHelper.BLOGS_ID)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(MyDatabaseHelper.USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(MyDatabaseHelper.BLOGS_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(MyDatabaseHelper.BLOGS_DETAIL)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(MyDatabaseHelper.BLOGS_LIKES)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(MyDatabaseHelper.BLOGS_STATUS)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(MyDatabaseHelper.BLOGS_CREATED_AT))

                );
                blogsList.add(blog);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return blogsList;
    }

    @Override
    public int update(BlogsBean blog) {
        ContentValues values = new ContentValues();
        values.put(MyDatabaseHelper.BLOGS_TITLE, blog.getTitle());
        values.put(MyDatabaseHelper.BLOGS_DETAIL, blog.getDetail());
        values.put(MyDatabaseHelper.BLOGS_LIKES, blog.getLikes());
        values.put(MyDatabaseHelper.BLOGS_CREATED_AT, System.currentTimeMillis());
        String whereClause = MyDatabaseHelper.BLOGS_ID + " = ?";
        String[] whereArgs = {String.valueOf(blog.getId())};

        return db.update(MyDatabaseHelper.TABLE_BLOGS, values, whereClause, whereArgs);

    }

    @Override
    public int delete(Long blogId) {
        String whereClause = MyDatabaseHelper.BLOGS_ID + " = ?";
        String[] whereArgs = {String.valueOf(blogId)};

        return db.delete(MyDatabaseHelper.TABLE_BLOGS, whereClause, whereArgs);

    }

    @Override
    public BlogsBean queryById(int blogId) {

        BlogsBean blog = null;
        String[] columns = {
                MyDatabaseHelper.BLOGS_ID,
                MyDatabaseHelper.USER_ID,
                MyDatabaseHelper.BLOGS_TITLE,
                MyDatabaseHelper.BLOGS_DETAIL,
                MyDatabaseHelper.BLOGS_LIKES,
                MyDatabaseHelper.BLOGS_STATUS,
                MyDatabaseHelper.BLOGS_CREATED_AT
        };
        String selection = MyDatabaseHelper.BLOGS_ID + " = ?";
        String[] selectionArgs = {String.valueOf(blogId)};
        Cursor cursor = db.query(MyDatabaseHelper.TABLE_BLOGS, columns, selection, selectionArgs, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            blog = new BlogsBean(
                    cursor.getLong(cursor.getColumnIndexOrThrow(MyDatabaseHelper.BLOGS_ID)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(MyDatabaseHelper.USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(MyDatabaseHelper.BLOGS_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(MyDatabaseHelper.BLOGS_DETAIL)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(MyDatabaseHelper.BLOGS_LIKES)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(MyDatabaseHelper.BLOGS_STATUS)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(MyDatabaseHelper.BLOGS_CREATED_AT))
            );
            cursor.close();
        }

        return blog;
    }
}
