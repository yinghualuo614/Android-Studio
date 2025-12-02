package com.example.xiaohongshu.activity;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.bumptech.glide.Glide;
import com.example.xiaohongshu.R;
import com.example.xiaohongshu.controller.ImagesBlogsController;
import com.example.xiaohongshu.recyclerview.bean.BlogsBean;
import com.example.xiaohongshu.recyclerview.bean.ImagesBlogsBean;
import com.example.xiaohongshu.recyclerview.bean.UserBean;
import java.util.ArrayList;
import java.util.List;

public class DetailActivity extends AppCompatActivity {

    private ViewPager2 vpDetailImages; // 多图滑动控件
    private TextView tvDetailImageCount; // 多图计数
    private TextView tvDetailTitle;
    private TextView tvDetailContent;
    private TextView tvDetailAuthor;
    private ImageView ivDetailAvatar; // 作者头像（之前布局有，补充初始化）

    // 多图适配器（内部类，适配ViewPager2）
    private ImagePagerAdapter imagePagerAdapter;
    private List<ImagesBlogsBean> imageList = new ArrayList<>(); // 图片集合

    private ImagesBlogsController imagesBlogsController;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // 初始化视图（新增ViewPager2、头像等）
        initViews();

        // 接收传递过来的数据（Blog和User）
        receiveData();
    }

    private void initViews() {
        imagesBlogsController  = new ImagesBlogsController(this);
        // 多图相关
        vpDetailImages = findViewById(R.id.iv_detail_images);
        tvDetailImageCount = findViewById(R.id.tv_detail_image_count);
        // 文字内容相关
        tvDetailTitle = findViewById(R.id.tv_detail_title);
        tvDetailContent = findViewById(R.id.tv_detail_content);
        tvDetailAuthor = findViewById(R.id.tv_detail_nickname);
        // 作者头像（补充初始化，之前布局有但代码没加）
        ivDetailAvatar = findViewById(R.id.iv_detail_avatar);

        // 核心：返回图标初始化 + 点击事件（返回上一层）
        // ==============================================
        ImageView ivDetailBack = findViewById(R.id.iv_detail_back);
        ivDetailBack.setOnClickListener(v -> {
            // 关键：关闭当前Activity，返回上一页
            finish();
            // 可选：添加返回动画（和打开时的动画对应，体验更好）
//            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            overridePendingTransition(
                    R.anim.detail_list_slide_in_left,  // 列表页恢复（修正后文件名）
                    R.anim.detail_slide_out_left       // 详情页退出（不变）
            );
        });

        // 初始化ViewPager2适配器
        imagePagerAdapter = new ImagePagerAdapter();
        vpDetailImages.setAdapter(imagePagerAdapter);

        // 监听ViewPager2滑动，更新多图计数
        vpDetailImages.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                // 格式：当前索引+1 / 总数量（position从0开始）
                tvDetailImageCount.setText((position + 1) + "/" + imageList.size());
            }
        });
    }

    private void receiveData() {
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            BlogsBean blog = bundle.getParcelable("KEY_BLOG");
            UserBean user = bundle.getParcelable("KEY_USER");

            if (blog != null && user != null) {
                // 1. 绑定基础数据（标题、内容、作者、头像）
                bindBaseData(blog, user);

                // 2. 核心：通过 blog 的 id 查询对应的图片集合
                queryImagesByBlogId(blog.getId());
            }
        }
    }

    /**
     * 绑定基础数据（标题、内容、作者、头像）
     */
    private void bindBaseData(BlogsBean blog, UserBean user) {
        tvDetailTitle.setText(blog.getTitle());
        tvDetailContent.setText(blog.getDetail());
        tvDetailAuthor.setText(user.getName()); // 原代码加了"作者："，按布局默认昵称风格去掉

        // 加载作者头像（补充，之前布局有但代码没加）
        Glide.with(this)
                .load(user.getImage_url()) // 假设UserBean有getAvatarUrl()方法，没有就换对应的头像字段
                .placeholder(R.drawable.avator_1)
                .centerCrop()
                .into(ivDetailAvatar);
    }

    /**
     * 核心方法：通过 blogId 查询对应的图片集合
     * 这里分两种情况：模拟数据（测试用）/ 真实接口（项目用）
     */
    private void queryImagesByBlogId(Long blogId) {
        // ==============================================
        // 情况1：模拟数据（测试用，直接创建假图片集合）
        // ==============================================
        imageList.clear(); // 清空旧数据
        // 模拟3张图片（实际项目替换成真实图片URL）
//        imageList.add(new ImagesBlogsBean(blogId, "res/drawable/avator_1.jpeg", System.currentTimeMillis()));
//        imageList.add(new ImagesBlogsBean(blogId, "res/drawable/avator_10.jpeg", System.currentTimeMillis()));
//        imageList.add(new ImagesBlogsBean(blogId, "res/drawable/avator_11.jpeg", System.currentTimeMillis()));

        imageList = imagesBlogsController.queryByBlogsId(blogId);
        // 更新适配器和计数
        imagePagerAdapter.notifyDataSetChanged();
        tvDetailImageCount.setText("1/" + imageList.size()); // 初始显示第1张

        // ==============================================
        // 情况2：真实项目（调用接口查询，替换上面的模拟代码）
        // ==============================================
        /*
        // 假设你有一个图片查询接口，传入blogId获取图片集合
        ApiService.queryImagesByBlogId(blogId, new Callback<List<ImagesBlogsBean>>() {
            @Override
            public void onSuccess(List<ImagesBlogsBean> images) {
                runOnUiThread(() -> {
                    imageList.clear();
                    imageList.addAll(images);
                    imagePagerAdapter.notifyDataSetChanged();
                    tvDetailImageCount.setText("1/" + imageList.size());
                });
            }

            @Override
            public void onFailure(String error) {
                // 接口请求失败，显示默认图片
                imageList.clear();
                imageList.add(new ImagesBlogsBean("", blogId)); // 空URL，会显示占位图
                imagePagerAdapter.notifyDataSetChanged();
                tvDetailImageCount.setText("1/1");
            }
        });
        */
    }

    /**
     * ViewPager2的适配器（内部类，适配多图展示）
     */
    private class ImagePagerAdapter extends RecyclerView.Adapter<ImagePagerAdapter.ImageViewHolder> {

        @Override
        public ImageViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            // 加载单个图片的布局（简单的ImageView）
            ImageView imageView = new ImageView(DetailActivity.this);
            imageView.setLayoutParams(new RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.MATCH_PARENT
            ));
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            return new ImageViewHolder(imageView);
        }

        @Override
        public void onBindViewHolder(ImageViewHolder holder, int position) {
            ImagesBlogsBean image = imageList.get(position);
            // 用Glide加载图片（支持占位图、错误图）
            Glide.with(DetailActivity.this)
                    .load(image.getImageUrl()) // 图片URL
                    .centerCrop()
                    .placeholder(R.drawable.avator_1) // 占位图
                    .error(R.drawable.avator_1) // 加载失败图
                    .into(holder.ivImage);
        }

        @Override
        public int getItemCount() {
            return imageList.size(); // 图片集合大小
        }

        // ViewHolder（持有单个图片的ImageView）
        class ImageViewHolder extends RecyclerView.ViewHolder {
            ImageView ivImage;

            public ImageViewHolder(ImageView itemView) {
                super(itemView);
                ivImage = itemView;
            }
        }
    }
    // 修正物理返回键的动画文件名
//    @Override
//    public void onBackPressed() {
//        super.onBackPressed();
//        overridePendingTransition(
//                R.anim.detail_list_slide_in_left,
//                R.anim.detail_slide_out_left
//        );
//    }
}