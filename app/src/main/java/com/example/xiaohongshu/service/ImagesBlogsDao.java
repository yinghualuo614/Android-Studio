package com.example.xiaohongshu.service;

import com.example.xiaohongshu.recyclerview.bean.ImagesBlogsBean;

import java.util.List;

public interface ImagesBlogsDao {
    long insert(ImagesBlogsBean blog);
    List<ImagesBlogsBean> queryByBlogsId(Long blogId);

    int delete(Long noteId);
}
