package com.example.xiaohongshu;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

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

public class AppMainActivity extends AppCompatActivity {
    private static final String TAG = "AppMainActivity";

    private RecyclerView mRecyclerView;
    private StaggeredAdapter mStaggeredAdapter;
    private SwipeRefreshLayout mSwipeRefreshLayout; // 添加 SwipeRefreshLayout 引用
    private RadioGroup bottomRadioGroup;

    private List<BlogsBean> mBlogList;
    private BlogsController mBlogController;

    // 1. 添加 ActivityResultLauncher 成员变量，用于接收发布结果
    private ActivityResultLauncher<Intent> publishActivityLauncher;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化控制器和数据列表
        mBlogController = new BlogsController(AppMainActivity.this.getApplicationContext());
        mBlogList = new ArrayList<>(); // 先初始化一个空列表

        // 初始化视图
        initViews();

        // 2. 注册 ActivityResultLauncher
        registerPublishResultLauncher();

        // 初始化数据库 (你的代码保持不变)
        MyDatabaseHelper dbHelper = new MyDatabaseHelper(this);
        if (dbHelper.isUsersTableEmpty()) {
            dbHelper.generateRandomUsers(this, 20);
            Log.d("Database", "Initial data inserted.");
        } else {
            Log.d("Database", "Data already exists.");
        }

        // 首次加载数据
        loadBlogData();

        // 设置底部导航栏监听器
        setupBottomNavigationListener();
    }

    /**
     * 初始化所有视图
     */
    private void initViews() {
        mRecyclerView = findViewById(R.id.recyclerview);
        mSwipeRefreshLayout = findViewById(R.id.swipe_refresh_layout); // 找到 SwipeRefreshLayout
        bottomRadioGroup = findViewById(R.id.bottom_radio_group);

        // 配置 RecyclerView
        mStaggeredAdapter = new StaggeredAdapter(AppMainActivity.this.getApplicationContext(), mBlogList);
        StaggeredGridLayoutManager staggeredLayoutManager =
                new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        mRecyclerView.setLayoutManager(staggeredLayoutManager);
        mRecyclerView.setAdapter(mStaggeredAdapter);

        // 3. 配置 SwipeRefreshLayout
        setupSwipeRefresh();
    }

    /**
     * 配置下拉刷新
     */
    private void setupSwipeRefresh() {
        // 设置刷新时的颜色
        mSwipeRefreshLayout.setColorSchemeResources(
                android.R.color.holo_blue_light,
                android.R.color.holo_green_light,
                android.R.color.holo_orange_light,
                android.R.color.holo_red_light
        );

        // 4. 设置下拉刷新监听器
        mSwipeRefreshLayout.setOnRefreshListener(this::loadBlogData);
    }

    /**
     * 注册用于接收 PublishActivity 结果的 Launcher
     */
    private void registerPublishResultLauncher() {
        publishActivityLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    // 当 PublishActivity 以 RESULT_OK 结束时，触发数据刷新
                    if (result.getResultCode() == RESULT_OK) {
                        Log.d(TAG, "Received publish success signal. Refreshing data...");
                        Toast.makeText(this, "发布成功，正在刷新...", Toast.LENGTH_SHORT).show();
                        // 延迟一小段时间再刷新，让用户能看到提示
                        mSwipeRefreshLayout.postDelayed(this::loadBlogData, 500);
                    }
                }
        );
    }

    /**
     * 从数据库加载博客数据
     */
    private void loadBlogData() {
        // 显示刷新动画
        if (!mSwipeRefreshLayout.isRefreshing()) {
            mSwipeRefreshLayout.setRefreshing(true);
        }

        // 模拟网络或数据库加载延迟（可选，为了更好的用户体验）
        mSwipeRefreshLayout.postDelayed(() -> {
            // 从数据库获取最新的博客列表
            List<BlogsBean> newBlogList = mBlogController.getAllBlogs();

            // 更新数据列表
            mBlogList.clear();
            if (newBlogList != null) {
                mBlogList.addAll(newBlogList);
            }

            // 通知适配器数据已更改
            mStaggeredAdapter.notifyDataSetChanged();

            // 停止刷新动画
            if (mSwipeRefreshLayout.isRefreshing()) {
                mSwipeRefreshLayout.setRefreshing(false);
            }
        }, 800); // 800毫秒的延迟
    }

    /**
     * 设置底部导航栏的监听器
     */
    private void setupBottomNavigationListener() {
        bottomRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == -1) {
                return;
            }
            if (checkedId == R.id.rb_nav_home) {
                showToast("切换到首页");
                // 可以在这里重新加载首页数据
            }
            else if (checkedId == R.id.rb_nav_discover) {
                showToast("切换到发现");
            }


            else if (checkedId == R.id.rb_nav_add) {
                // 5. 修改：使用 publishActivityLauncher 启动 PublishActivity
                UserBean currentUser = new UserBean(1L, "张三", 25, "res/drawable/avator_1.jpeg");
                Intent intent = new Intent(AppMainActivity.this, PublishActivity.class);
                intent.putExtra("EXTRA_USER_BEAN", currentUser);
                publishActivityLauncher.launch(intent); // 使用 launcher 启动
                bottomRadioGroup.clearCheck(); // 清除选中状态
                // 关键：调用进入动画（参数1：当前页进入动画，参数2：上一页退出动画）
                overridePendingTransition(R.anim.publish_slide_up, R.anim.publish_slide_stay);
            }
                else if (checkedId == R.id.rb_nav_message) {
                showToast("切换到消息");
            }
                else if (checkedId == R.id.rb_nav_me) {
                showToast("切换到个人中心");
            }
        });
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}