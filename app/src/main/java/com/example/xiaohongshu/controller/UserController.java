package com.example.xiaohongshu.controller;

import android.content.Context;

import com.example.xiaohongshu.recyclerview.bean.UserBean;
import com.example.xiaohongshu.data.database.MyDatabaseHelper;
import com.example.xiaohongshu.service.UserDao;

import java.util.List;

public class UserController {
    private UserDao userDao;
    public UserController(Context context) {
        MyDatabaseHelper dbHelper = new MyDatabaseHelper(context);
        this.userDao = dbHelper.getUserDao();
    }

    public long addUser(UserBean user) {
        return userDao.insert(user);
    }

    public List<UserBean> getAllNotes() {
        return userDao.queryAll();
    }

    public int updateUser(UserBean user) {
        return userDao.update(user);
    }

    public int deleteUser(Long userId) {
        return userDao.delete(userId);
    }

    public UserBean getUserById(Long userId) {
        return userDao.queryById(userId);
    }
}
