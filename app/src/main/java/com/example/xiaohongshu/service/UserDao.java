package com.example.xiaohongshu.service;

import com.example.xiaohongshu.recyclerview.bean.UserBean;

import java.util.List;

public interface UserDao {
    long insert(UserBean user);
    List<UserBean> queryAll();
    int update(UserBean user);
    int delete(Long userId);
    UserBean queryById(Long userId);
}
