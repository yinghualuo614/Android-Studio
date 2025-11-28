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
        if (mCurrentUser == null) {
            Toast.makeText(this, "用户信息不存在，无法发布", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = etTitle.getText().toString().trim();
        String detail = etContent.getText().toString().trim();

        if (title.isEmpty() || detail.isEmpty()) {
            Toast.makeText(this, "标题和内容不能为空", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. 确定笔记状态
        int status = isDraft ? 0 : 1; // 0: 草稿, 1: 公开
        if (!isDraft && rgPublishScope.getVisibility() == View.VISIBLE) {
            int checkedId = rgPublishScope.getCheckedRadioButtonId();
            if (checkedId == R.id.rb_private) {
                status = 2; // 2: 私密
            }
        }

        // 2. 创建 Blog 对象
        BlogsBean newBlog = new BlogsBean(mCurrentUser.getId(), title, detail, status, System.currentTimeMillis());

        // 3. 将 Blog 插入数据库，并获取自动生成的 blogId
        Long newBlogId = mBlogController.addBlog(newBlog);

        if (newBlogId != null && newBlogId > 0) {
            Log.d(TAG, "博客插入成功，ID: " + newBlogId);

            // 4. 如果有选择的图片路径，将图片信息插入数据库
            if (!mSelectedImagePaths.isEmpty()) {
                for (String imagePath : mSelectedImagePaths) {
                    ImagesBlogsBean imageBlog = new ImagesBlogsBean(newBlogId, imagePath, System.currentTimeMillis());
                    mImagesBlogController.addImagesBlog(imageBlog);
                }
                mSelectedImagePaths.clear(); // 清空列表
                imagePreviewAdapter.notifyDataSetChanged(); // 刷新预览
                rvImagePreview.setVisibility(View.GONE); // 隐藏预览
            }

            // 5. 保存成功，提示并返回
            String message = isDraft ? "草稿保存成功" : "笔记发布成功";
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            finish(); // 关闭当前编辑页面
        } else {
            Toast.makeText(this, "保存失败，请稍后重试", Toast.LENGTH_SHORT).show();
        }
    }
}