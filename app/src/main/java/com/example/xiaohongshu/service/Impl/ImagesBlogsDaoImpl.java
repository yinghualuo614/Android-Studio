package com.example.xiaohongshu.service.Impl;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.xiaohongshu.data.database.MyDatabaseHelper;
import com.example.xiaohongshu.recyclerview.bean.ImagesBlogsBean;
import com.example.xiaohongshu.service.ImagesBlogsDao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ImagesBlogsDaoImpl implements ImagesBlogsDao {
    private SQLiteDatabase db;

    public ImagesBlogsDaoImpl(SQLiteDatabase db) {
        this.db = db;
    }
    @Override
    public long insert(ImagesBlogsBean imagesBlog) {
        ContentValues values = new ContentValues();
        values.put(MyDatabaseHelper.BLOGS_IMAGE_ID, imagesBlog.getId());
        values.put(MyDatabaseHelper.BLOGS_ID, imagesBlog.getBlogId());
        values.put(MyDatabaseHelper.BLOGS_IMAGE_URL, imagesBlog.getImageUrl());
        values.put(MyDatabaseHelper.BLOGS_IMAGE_CREATED_AT, imagesBlog.getCreatedAt());

        return db.insert(MyDatabaseHelper.TABLE_BLOGS_IMAGES, null, values);
    }

    @Override
    public List<ImagesBlogsBean> queryByBlogsId(Long blogId) {
        List<ImagesBlogsBean> imagesBlogsList = new ArrayList<>();
        String[] columns = {
                MyDatabaseHelper.BLOGS_IMAGE_ID,
                MyDatabaseHelper.BLOGS_ID,
                MyDatabaseHelper.BLOGS_IMAGE_URL,
                MyDatabaseHelper.BLOGS_IMAGE_CREATED_AT
        };
        String selection = MyDatabaseHelper.BLOGS_ID + " = ?";
        String[] selectionArgs = {String.valueOf(blogId)};
        Cursor cursor = db.query(MyDatabaseHelper.TABLE_BLOGS_IMAGES, columns, selection, selectionArgs, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                ImagesBlogsBean imagesBlog = new ImagesBlogsBean(
                        cursor.getLong(cursor.getColumnIndexOrThrow(MyDatabaseHelper.BLOGS_IMAGE_ID)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(MyDatabaseHelper.BLOGS_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(MyDatabaseHelper.BLOGS_IMAGE_URL)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(MyDatabaseHelper.BLOGS_IMAGE_CREATED_AT))
                );
                imagesBlogsList.add(imagesBlog);
            }while (cursor.moveToNext());
            cursor.close();
        }

        return imagesBlogsList;
    }

    @Override
    public int delete(Long noteId) {
        return 0;
    }
}
