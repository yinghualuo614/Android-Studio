package com.example.xiaohongshu.recyclerview.adapter;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroup.LayoutParams;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.xiaohongshu.R;
import com.example.xiaohongshu.activity.DetailActivity;
import com.example.xiaohongshu.controller.ImagesBlogsController;
import com.example.xiaohongshu.controller.UserController;
import com.example.xiaohongshu.recyclerview.bean.BlogsBean;
import com.example.xiaohongshu.recyclerview.bean.ImagesBlogsBean;
import com.example.xiaohongshu.recyclerview.bean.UserBean;
import com.example.xiaohongshu.recyclerview.viewholder.UserViewHolder;

import java.util.ArrayList;
import java.util.List;

/**
 * create by WUzejian on 2025/11/17
 */
public class StaggeredAdapter extends RecyclerView.Adapter<UserViewHolder> {

    private List<String> imagePaths;
    private LayoutInflater mInflater;

    private List<Integer> heights;

    private UserController mUserController;
    private ImagesBlogsController mImagesBlogsController;
    private List<BlogsBean> mBlogList;

    public StaggeredAdapter(Context context, List<BlogsBean> mBlogList) {
        this.mBlogList = mBlogList;
        mUserController = new UserController(context);
        mImagesBlogsController = new ImagesBlogsController(context);
        mInflater = LayoutInflater.from(context);
        this.heights = new ArrayList<>();
        // 为每张图片生成一个随机高度，以实现瀑布流效果
        for (int i = 0; i < mBlogList.size(); i++) {
            this.heights.add((int) (300 + Math.random() * 300));// ignore_security_alert [ByDesign7.4]WeakPRNG
        }
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.recycler_item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(UserViewHolder holder, int position) {
        // --- 核心修改开始 ---
        // 恢复动态设置Item高度的代码，并增加空安全检查
        if (heights != null && position < heights.size()) {
            LayoutParams lp = holder.itemView.getLayoutParams();
            lp.height = heights.get(position);
            holder.itemView.setLayoutParams(lp);
        }
        // --- 核心修改结束 ---

        BlogsBean blogBean = mBlogList.get(position);
        UserBean userBean = mUserController.getUserById(blogBean.getUserId());
        ImagesBlogsBean imagesBlogsBean = getImageByBlogId(blogBean);
        holder.bindData(userBean, blogBean, imagesBlogsBean);

        // --- 抽取图片点击跳转详情页的代码 ---
        // --- 核心修改：调用抽取的点击跳转函数 ---
        setImageClickToDetail(holder, userBean, blogBean, imagesBlogsBean);
    }


    private ImagesBlogsBean getImageByBlogId(BlogsBean blogBean){
        // 1. 先获取图片列表，不要直接链式调用.get(0)
        List<ImagesBlogsBean> imagesBlogsBeans = mImagesBlogsController.queryByBlogsId(blogBean.getId());
        ImagesBlogsBean imagesBlogsBean;
        // 2. 检查列表是否为空
        if (imagesBlogsBeans != null && !imagesBlogsBeans.isEmpty()) {
            // 2.1 如果列表不为空，再安全地获取第一个元素
            imagesBlogsBean = imagesBlogsBeans.get(0);

            // 3. 调用ViewHolder的bindData方法绑定所有数据

        } else {
            // 2.2 如果列表为空，说明没有找到图片
            // 我们仍然需要调用bindData，但可以传入一个null或者一个空的ImagesBlogsBean
            // 这需要你的holder.bindData方法能够处理null的情况
            String imagePath = "res://avator_1";
            imagesBlogsBean = new ImagesBlogsBean(0L, blogBean.getId(), imagePath, System.currentTimeMillis());

        }
        return imagesBlogsBean;
    }
    // --- 新增：图片点击跳转详情页的独立函数 ---
    /**
     * 给图片设置点击事件，跳转详情页并传递数据
     * @param holder ViewHolder（用于获取ImageView和上下文）
     * @param userBean 作者信息
     * @param blogBean 博客信息
     * @param imagesBlogsBean 图片信息
     */
    private void setImageClickToDetail(UserViewHolder holder, UserBean userBean, BlogsBean blogBean, ImagesBlogsBean imagesBlogsBean) {
        // 给ImageView设置点击事件
        holder.ivImage.setOnClickListener(v -> {
            // 1. 创建Intent（从当前Item上下文跳转到DetailActivity）
            Intent intent = new Intent(holder.itemView.getContext(), DetailActivity.class);

            // 核心修复：添加 FLAG_ACTIVITY_NEW_TASK 标志
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            // 2. 打包Parcelable数据（需确保3个Bean都已实现Parcelable）
            Bundle bundle = new Bundle();
            bundle.putParcelable("KEY_BLOG", blogBean);       // 传递博客数据
            bundle.putParcelable("KEY_USER", userBean);       // 传递作者数据
            bundle.putParcelable("KEY_IMAGE", imagesBlogsBean); // 传递图片数据

            // 3. 给Intent设置数据
            intent.putExtras(bundle);

            // 4. 启动详情页 + 执行过渡动画（优化：判断上下文是否为Activity，避免类型转换崩溃）
            Context context = holder.itemView.getContext();
            context.startActivity(intent);
            if (context instanceof Activity) {
                // 只有Activity上下文才能调用overridePendingTransition（动画生效）
                ((Activity) context).overridePendingTransition(
                        R.anim.detail_slide_in_right,    // 详情页从右滑入
                        R.anim.detail_list_slide_out_left // 列表页轻微左移（修正后的正确文件名）
                );
            }
        });
    }

    @Override
    public int getItemCount() {
        return mBlogList == null ? 0 : mBlogList.size();
    }

    // 5. (可选) 提供一个更新数据的方法，方便在图片上传或删除后刷新列表
    public void updateData(List<String> newImagePaths) {
        this.imagePaths = newImagePaths;
        // 重新生成高度列表
        this.heights.clear();
        for (int i = 0; i < newImagePaths.size(); i++) {
            this.heights.add((int) (300 + Math.random() * 300));
        }
        notifyDataSetChanged(); // 通知 RecyclerView 数据已改变
    }
}