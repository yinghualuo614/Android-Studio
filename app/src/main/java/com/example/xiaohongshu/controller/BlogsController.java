package com.example.xiaohongshu.controller;

import android.content.Context;

import com.example.xiaohongshu.data.database.MyDatabaseHelper;
import com.example.xiaohongshu.recyclerview.bean.BlogsBean;
import com.example.xiaohongshu.service.BlogsDao;

import java.util.List;

public class BlogsController {
    private BlogsDao blogsDao;
    public BlogsController(Context context) {
        MyDatabaseHelper dbHelper = new MyDatabaseHelper(context);
        this.blogsDao = dbHelper.getBlogsDao();
    }

    public Long addBlog(BlogsBean blog) {
        return blogsDao.insert(blog);
    }

    public List<BlogsBean> getAllBlogs() {
        return blogsDao.queryAll();
    }

    public int updateBlog(BlogsBean blog) {
        return blogsDao.update(blog);
    }

    public int deleteBlog(Long blogId) {
        return blogsDao.delete(blogId);
    }

    public BlogsBean getBlogById(int blogId) {
        return blogsDao.queryById(blogId);
    }
}
