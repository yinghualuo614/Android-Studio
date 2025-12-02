package com.example.xiaohongshu.controller;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.example.xiaohongshu.data.database.MyDatabaseHelper;
import com.example.xiaohongshu.recyclerview.bean.ImagesBlogsBean;
import com.example.xiaohongshu.service.ImagesBlogsDao;
import com.example.xiaohongshu.service.Impl.ImagesBlogsDaoImpl;

import java.util.List;

public class ImagesBlogsController {
    private ImagesBlogsDao imagesBlogsDao;

    public ImagesBlogsController(Context  context){
        MyDatabaseHelper dbHelper = new MyDatabaseHelper(context);
        this.imagesBlogsDao = new ImagesBlogsDaoImpl(dbHelper.getWritableDatabase());
    }

    public long addImagesBlog(ImagesBlogsBean imagesBlog){
        return imagesBlogsDao.insert(imagesBlog);
    }

    public List<ImagesBlogsBean> queryByBlogsId(Long blogId){
        return imagesBlogsDao.queryByBlogsId(blogId);
    }

    public int delete(Long imagesBlogId){
        return imagesBlogsDao.delete(imagesBlogId);
    }
}
