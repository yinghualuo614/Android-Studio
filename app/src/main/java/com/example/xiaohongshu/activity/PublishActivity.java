package com.example.xiaohongshu.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.xiaohongshu.R;
import com.example.xiaohongshu.controller.BlogsController;
import com.example.xiaohongshu.controller.ImagesBlogsController;
import com.example.xiaohongshu.recyclerview.adapter.ImagePreviewAdapter;
import com.example.xiaohongshu.recyclerview.bean.BlogsBean;
import com.example.xiaohongshu.recyclerview.bean.ImagesBlogsBean;
import com.example.xiaohongshu.recyclerview.bean.UserBean;

import java.util.ArrayList;
import java.util.List;

public class PublishActivity extends AppCompatActivity {
    private static final String TAG = "PublishActivity";

    // View
    private EditText etTitle, etContent;
    private Button btnDraft, btnPublish;
    private LinearLayout llAddImg, llLocation;
    private RadioGroup rgPublishScope;
    private RecyclerView rvImagePreview;

    // Data
    private UserBean mCurrentUser;
    private List<String> mSelectedImagePaths;
    private ImagePreviewAdapter imagePreviewAdapter;

    // Controller
    private BlogsController mBlogController;
    private ImagesBlogsController mImagesBlogController;

    // Activity Result Launchers
    private ActivityResultLauncher<Intent> pickImageLauncher;
    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publish);

        // 初始化控制器
        mBlogController = new BlogsController(this);
        mImagesBlogController = new ImagesBlogsController(this);

        // 初始化视图
        initViews();

        // 初始化数据
        initData();

        // 注册 Activity Result Launchers (必须在 onCreate 中完成)
        registerActivityResultLaunchers();

        // 设置点击事件
        setupListeners();

        // 初始化返回按钮（根据你的布局id修改）
        ImageView ivBack = findViewById(R.id.iv_publish_back);
        ivBack.setOnClickListener(v -> {
            finish(); // 关闭发布页
            // 关键：调用退出动画（参数1：上一页进入动画，参数2：当前页退出动画）
            overridePendingTransition(R.anim.publish_slide_right, R.anim.publish_slide_left);
        });
    }

    /**
     * 初始化视图
     */
    private void initViews() {
        etTitle = findViewById(R.id.et_title);
        etContent = findViewById(R.id.et_content);
        btnDraft = findViewById(R.id.btn_draft);
        btnPublish = findViewById(R.id.btn_publish);
        llAddImg = findViewById(R.id.ll_add_img);
        llLocation = findViewById(R.id.ll_location);
        rgPublishScope = findViewById(R.id.rg_publish_scope);
        rvImagePreview = findViewById(R.id.rv_image_preview);
    }

    /**
     * 初始化数据和适配器
     */
    private void initData() {
        // 获取传入的用户信息
        Intent intent = getIntent();
        mCurrentUser = intent.getParcelableExtra("EXTRA_USER_BEAN");

        if (mCurrentUser != null) {
            Log.d("PublishActivity", "收到的用户信息: " + mCurrentUser.toString());
        } else {
            Log.d("PublishActivity", "没有收到 UserBean 对象。");
            // 如果没有用户信息，可以考虑跳转登录或提示
        }

        // 初始化图片路径列表和预览适配器
        mSelectedImagePaths = new ArrayList<>();
        imagePreviewAdapter = new ImagePreviewAdapter(this, mSelectedImagePaths);

        // 配置 RecyclerView
        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        rvImagePreview.setLayoutManager(layoutManager);
        rvImagePreview.setAdapter(imagePreviewAdapter);
    }

    /**
     * 注册 Activity Result Launchers
     */
    private void registerActivityResultLaunchers() {
        // 1. 注册权限请求
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        // 权限通过后，启动相册
                        openGallery();
                    } else {
                        Toast.makeText(this, "需要存储权限才能选择图片", Toast.LENGTH_SHORT).show();
                    }
                });

        // 2. 注册图片选择结果回调
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            Log.d(TAG, "Selected Image Uri: " + imageUri.toString());
                            // 将 Uri 转换为路径
                            String imagePath = getPathFromUri(imageUri);
                            if (imagePath != null) {
                                Log.d(TAG, "Image Path: " + imagePath);
                                // 更新数据和UI
                                mSelectedImagePaths.add(imagePath);
                                imagePreviewAdapter.notifyItemInserted(mSelectedImagePaths.size() - 1);
                                rvImagePreview.scrollToPosition(mSelectedImagePaths.size() - 1);
                                rvImagePreview.setVisibility(View.VISIBLE);
                                Toast.makeText(this, "已选择 " + mSelectedImagePaths.size() + " 张图片", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this, "图片路径解析失败", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });
    }

    /**
     * 设置所有视图的点击监听器
     */
    private void setupListeners() {
        // 添加图片按钮
        llAddImg.setOnClickListener(v -> pickImageFromGallery());

        // 标记地点
        llLocation.setOnClickListener(v -> Toast.makeText(this, "选择地点", Toast.LENGTH_SHORT).show());

        // 发布按钮
        btnPublish.setOnClickListener(v -> {
            rgPublishScope.setVisibility(View.VISIBLE);
            // 模拟选择后发布，实际应用中可以用对话框
            saveNote(false);
        });

        // 存草稿按钮
        btnDraft.setOnClickListener(v -> {
            rgPublishScope.setVisibility(View.GONE);
            saveNote(true);
        });
    }

    /**
     * 开始选择图片的流程
     */
    private void pickImageFromGallery() {
        // 1. 动态申请权限 (Android 13+ 需要 READ_MEDIA_IMAGES)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES);
                return;
            }
        } else {
            // 对于旧版本，可以考虑申请 READ_EXTERNAL_STORAGE
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
                return;
            }
        }

        // 2. 权限已授予，直接打开相册
        openGallery();
    }

    /**
     * 打开系统相册
     */
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*"); // 只选择图片
        pickImageLauncher.launch(intent);
    }

    /**
     * 辅助方法：将 Uri 转换为文件路径
     * @param uri 图片的 Uri
     * @return 对应的文件路径字符串
     */
    private String getPathFromUri(Uri uri) {
        String path = null;
        // 适配 Android 10+ 分区存储
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            String[] projection = {MediaStore.Images.Media.DATA};
            Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                path = cursor.getString(columnIndex);
                cursor.close();
            }
        } else {
            // 旧版本直接通过 Uri 解析路径
            String[] projection = {MediaStore.Images.Media.DATA};
            Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                path = cursor.getString(columnIndex);
                cursor.close();
            }
        }
        return path;
    }

    /**
     * 保存笔记到数据库
     * @param isDraft 是否为草稿操作
     */
    private void saveNote(boolean isDraft) {
        // 1. 校验用户信息
        if (mCurrentUser == null) {
            Toast.makeText(this, "用户信息不存在，无法发布", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. 校验标题和内容（草稿也需填写标题/内容，若需允许空内容可删除此判断）
        String title = etTitle.getText().toString().trim();
        String detail = etContent.getText().toString().trim();
        if (title.isEmpty() || detail.isEmpty()) {
            Toast.makeText(this, "标题和内容不能为空", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. 确定笔记状态（核心：用状态区分草稿/公开/私密，而非是否保存）
        int status;
        if (isDraft) {
            status = 0; // 0: 草稿（仅自己可见，待后续编辑）
        } else {
            // 非草稿时，根据 RadioGroup 选择确定公开/私密
            if (rgPublishScope.getVisibility() == View.VISIBLE) {
                int checkedId = rgPublishScope.getCheckedRadioButtonId();
                status = (checkedId == R.id.rb_private) ? 2 : 1; // 2: 私密, 1: 公开
            } else {
                status = 1; // 默认公开（若未显示 RadioGroup，兜底为公开）
            }
        }

        // 4. 创建 Blog 对象（统一保存，状态已包含在对象中）
        BlogsBean newBlog = new BlogsBean(
                mCurrentUser.getId(),  // 关联当前用户
                title,                // 标题
                detail,               // 内容
                status,               // 状态（0/1/2）
                System.currentTimeMillis() // 创建时间
        );

        // 5. 插入数据库（核心：无论草稿/发布，都执行插入操作）
        Long newBlogId = mBlogController.addBlog(newBlog);
        if (newBlogId == null || newBlogId <= 0) {
            Toast.makeText(this, "保存失败，请稍后重试", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "博客保存成功，ID: " + newBlogId + "，状态: " + getStatusName(status));

        // 6. 处理图片（若有选中图片，关联博客ID保存）
        if (!mSelectedImagePaths.isEmpty()) {
            for (String imagePath : mSelectedImagePaths) {
                ImagesBlogsBean imageBlog = new ImagesBlogsBean(
                        newBlogId,                // 关联当前博客
                        imagePath,                // 图片路径
                        System.currentTimeMillis() // 图片添加时间
                );
                mImagesBlogController.addImagesBlog(imageBlog);
            }
            // 清空选择的图片（避免重复保存）
            mSelectedImagePaths.clear();
            imagePreviewAdapter.notifyDataSetChanged();
            rvImagePreview.setVisibility(View.GONE);
        }

        // 7. 保存成功后的反馈
        String message = isDraft ? "草稿保存成功" : "笔记发布成功";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

        // 8. 关键：设置返回结果（无论草稿/发布，都通知主页面刷新；或根据需求区分）
        // 若主页面需区分“发布”和“保存草稿”的刷新逻辑，可设置不同结果码
        setResult(isDraft ? RESULT_FIRST_USER : RESULT_OK);

        // 9. 关闭页面（返回主页面）
        finish();

    }

    /**
     * 辅助方法：根据状态值获取状态名称（用于日志调试）
     */
    private String getStatusName(int status) {
        if (status == 0) {
            return "草稿";
        } else if (status == 1) {
            return "公开";
        } else if (status == 2) {
            return "私密";
        } else {
            return "未知";
        }
    }
}