package com.example.xiaohongshu.recyclerview.viewholder;

import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.xiaohongshu.R;
import com.example.xiaohongshu.recyclerview.bean.BlogsBean;
import com.example.xiaohongshu.recyclerview.bean.ImagesBlogsBean;
import com.example.xiaohongshu.recyclerview.bean.UserBean;

import java.io.File;


/**
 * create by WUzejian on 2025/11/17
 */
public class UserViewHolder extends RecyclerView.ViewHolder {
    public ImageView ivAvatar;
    public TextView tvName;
    public TextView tvTitle;
    public ImageView ivImage;
    public TextView tvLike;

    public UserViewHolder(@NonNull View itemView) {
        super(itemView);
        // 绑定视图ID
        ivAvatar = itemView.findViewById(R.id.iv_avatar);
        tvName = itemView.findViewById(R.id.tv_name);
        tvTitle = itemView.findViewById(R.id.tv_title);
        ivImage = itemView.findViewById(R.id.iv_image);
        tvLike = itemView.findViewById(R.id.tv_like);


    }

    // 绑定数据到视图
    public void bindData(UserBean user, BlogsBean  blog, ImagesBlogsBean imagesBlog) {
        //设置第一张图片
        ivImage.setImageURI(Uri.fromFile(new File(imagesBlog.getImageUrl())));
//        // 设置头像（实际开发中推荐用Glide/Picasso加载网络图片）
//        ivAvatar.setImageResource(user.getAvatarResId());
//        ivAvatar.setImageURI(Uri.fromFile(new File(user.getImage_url())));
        // 获取数据库中存储的字符串（比如 "res://avatar_17"）
        String avatarPath = user.getImage_url();

// 1. 检查是否是我们约定的 res:// 格式
        if (avatarPath != null && avatarPath.startsWith("res://")) {
            // 2. 提取资源名称（比如从 "res://avatar_17" 中提取 "avatar_17"）
            String resName = avatarPath.substring("res://".length());

            // 3. 根据资源名称，获取对应的资源 ID
            int avatarResId = ivAvatar.getContext().getResources()
                    .getIdentifier(resName, "drawable", ivAvatar.getContext().getPackageName());

            // 4. 加载资源（如果资源ID有效）
            if (avatarResId != 0) {
                // 直接用 setImageResource 加载资源ID
                ivAvatar.setImageResource(avatarResId);

                // 或者用 Glide（推荐，支持占位图/错误图）
                // Glide.with(ivAvatar.getContext())
                //      .load(avatarResId)
                //      .into(ivAvatar);
            } else {
                // 找不到资源时，显示默认头像
                ivAvatar.setImageResource(R.drawable.avator_1);
            }
        } else {
            // 不是 res:// 格式，显示默认头像
            ivAvatar.setImageResource(R.drawable.avator_2);
        }
        // 设置用户名
        tvName.setText(user.getName());
        // 设置标题
        tvTitle.setText(blog.getTitle());
        // 显示点赞数
        String likeText = "❤️ " + blog.getLikes();
        tvLike.setText(likeText);
    }
}
