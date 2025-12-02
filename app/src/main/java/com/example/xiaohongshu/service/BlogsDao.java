package com.example.xiaohongshu.service;

import com.example.xiaohongshu.recyclerview.bean.BlogsBean;


import java.util.List;

public interface BlogsDao {
    Long insert(BlogsBean blog);
    List<BlogsBean> queryAll();
    int update(BlogsBean blog);
    int delete(Long blogId);
    BlogsBean queryById(int blogId);
}
