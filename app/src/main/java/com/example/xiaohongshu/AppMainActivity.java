package com.example.xiaohongshu;


import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.RadioGroup;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.example.xiaohongshu.activity.PublishActivity;
import com.example.xiaohongshu.controller.BlogsController;
import com.example.xiaohongshu.controller.ImagesBlogsController;
import com.example.xiaohongshu.data.database.MyDatabaseHelper;
import com.example.xiaohongshu.recyclerview.adapter.StaggeredAdapter;
import com.example.xiaohongshu.recyclerview.bean.BlogsBean;
import com.example.xiaohongshu.recyclerview.bean.ImagesBlogsBean;
import com.example.xiaohongshu.recyclerview.bean.UserBean;
import com.example.xiaohongshu.controller.UserController;

import java.util.ArrayList;
import java.util.List;


/**
 * create by WUzejian on 2025/11/16
 */
public class AppMainActivity extends AppCompatActivity {
    private RecyclerView mRecyclerView;
    private List<UserBean> mUserList;
    private UserController mUserController;

    private List<BlogsBean> mBlogList;
    private BlogsController mBlogController;

    private List<ImagesBlogsBean> mImagesBlogList;
    private ImagesBlogsController mImagesBlogController;

    private RadioGroup bottomRadioGroup;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mUserList = new ArrayList<>();
        mRecyclerView = findViewById(R.id.recyclerview);
        mBlogController = new BlogsController(AppMainActivity.this.getApplicationContext());
        mBlogList = mBlogController.getAllBlogs();
        MyDatabaseHelper dbHelper = new MyDatabaseHelper(this);

        // --- 在合适的地方手动调用 ---
        // 为了防止每次启动应用都重复添加数据，你可以先查询一下，如果没有数据再添加
        if (dbHelper.isUsersTableEmpty()) {
            dbHelper.generateRandomUsers(this, 20);
            Log.d("Database", "Initial data inserted.");
        } else {
            Log.d("Database", "Data already exists.");
        }



        StaggeredAdapter staggeredAdapter = new StaggeredAdapter(AppMainActivity.this.getApplicationContext(), mBlogList);
        //2列垂直瀑布流
        StaggeredGridLayoutManager staggeredLayoutManager =
                new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        mRecyclerView.setLayoutManager(staggeredLayoutManager);
        //创建Adapter并设置给RecyclerView
        mRecyclerView.setAdapter(staggeredAdapter);

        // 1. 找到底部的 RadioGroup
        bottomRadioGroup = findViewById(R.id.bottom_radio_group);
        // 2. 为底部 RadioGroup 设置选择变化监听器
        bottomRadioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                // 根据选中的 RadioButton 的 ID 来执行不同的操作
                if (checkedId == -1) {
                    // 如果没有选中任何选项，则返回
                    return;
                } else if (checkedId == R.id.rb_nav_home) {
                    // 处理“首页”被选中的逻辑
                    // 例如：更新 RecyclerView 的数据，显示首页内容
                    showToast("切换到首页");

                }
                else if (checkedId == R.id.rb_nav_discover) {
                    // 处理“发现”被选中的逻辑
                    // 例如：更新 RecyclerView 的数据，显示“发现”内容
                    showToast("切换到发现");
                }
                else if (checkedId == R.id.rb_nav_add) {
                    UserBean currentUser = new UserBean(1L, "张三", 25, "res/drawable/avator_1.jpeg");
                    // 处理“发布”被选中的逻辑
                    Intent intent = new Intent(AppMainActivity.this, PublishActivity.class);
                    intent.putExtra("EXTRA_USER_BEAN", currentUser);
                    // 2. 执行跳转
                    startActivity(intent);
                    // 3. (可选) 清除选中状态，这样跳转回来后底部导航栏不会停留在“发布”按钮上
                    bottomRadioGroup.clearCheck();

                }
                else if (checkedId == R.id.rb_nav_message) {
                    // 处理“消息”被选中的逻辑
                    // 例如：更新 RecyclerView 的数据，显示“消息”内容
                    showToast("切换到消息");
                }
                else if (checkedId == R.id.rb_nav_me) {
                    // 处理“我”被选中的逻辑
                    // 例如：更新 RecyclerView 的数据，显示“我”内容
                    showToast("切换到个人中心");
                }
            }
        });

    }
    private void showToast(String message) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show();
    }
}

