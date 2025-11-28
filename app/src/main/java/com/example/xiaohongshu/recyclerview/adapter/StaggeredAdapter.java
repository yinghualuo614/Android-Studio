package com.example.xiaohongshu.recyclerview.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.bumptech.glide.Glide;
import com.example.xiaohongshu.R;
import com.example.xiaohongshu.controller.ImagesBlogsController;
import com.example.xiaohongshu.controller.UserController;
import com.example.xiaohongshu.recyclerview.bean.BlogsBean;
import com.example.xiaohongshu.recyclerview.bean.ImagesBlogsBean;
import com.example.xiaohongshu.recyclerview.bean.UserBean;
import com.example.xiaohongshu.recyclerview.viewholder.ImageViewHolder;
import com.example.xiaohongshu.recyclerview.viewholder.UserViewHolder;

import java.io.File;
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
//    private List<UserBean> mUserList;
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
//        ViewGroup.LayoutParams lp = holder.itemView.getLayoutParams();
//        lp.height = heights.get(position);
//        holder.itemView.setLayoutParams(lp);
//        holder.imageView.setBackgroundResource(imgIds[position % imgIds.length]);
        //获取图片路径
//        String imagePath = imagePaths.get(position);
//
//        //使用Glide加载图片
//        Glide.with(holder.itemView.getContext())
//                .load(new File(imagePath)) // 将路径字符串转换为 File 对象
//                .centerCrop() // 图片缩放方式，保持比例并填充整个 ImageView
//                .placeholder(R.drawable.ic_launcher_background) // 加载过程中的占位图
//                .error(R.drawable.ic_launcher_foreground) // 加载失败时显示的图片
//                .into(holder.); // 将图片设置到 ImageView 中
        BlogsBean blogBean = mBlogList.get(position);
        UserBean userBean = mUserController.getUserById(blogBean.getUserId());
        // 1. 先获取图片列表，不要直接链式调用.get(0)
        List<ImagesBlogsBean> imagesBlogsBeans = mImagesBlogsController.queryByBlogsId(blogBean.getId());

        // 2. 检查列表是否为空
        if (imagesBlogsBeans != null && !imagesBlogsBeans.isEmpty()) {
            // 2.1 如果列表不为空，再安全地获取第一个元素
            ImagesBlogsBean imagesBlogsBean = imagesBlogsBeans.get(0);

            // 3. 调用ViewHolder的bindData方法绑定所有数据
            holder.bindData(userBean, blogBean, imagesBlogsBean);
        } else {
            // 2.2 如果列表为空，说明没有找到图片
            // 我们仍然需要调用bindData，但可以传入一个null或者一个空的ImagesBlogsBean
            // 这需要你的holder.bindData方法能够处理null的情况
            String imagePath = "res://avator_1";
            ImagesBlogsBean imagesBlogsBean = new ImagesBlogsBean(0L, blogBean.getId(), imagePath, System.currentTimeMillis());
            holder.bindData(userBean, blogBean, imagesBlogsBean);
        }

        // 调用ViewHolder的bindData方法绑定数据
//        holder.bindData(userBean, blogBean, imagesBlogsBean);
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

    // ViewHolder 保持不变，但建议将其作为 Adapter 的内部类
//    public static class ImageViewHolder extends RecyclerView.ViewHolder {
//        ImageView imageView;
//
//        public ImageViewHolder(@NonNull View itemView) {
//            super(itemView);
//            imageView = itemView.findViewById(R.id.iv_image); // 确保你的 item 布局中有一个 id 为 iv_image 的 ImageView
//        }
//    }
}
