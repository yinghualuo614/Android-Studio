package com.example.xiaohongshu.recyclerview.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.xiaohongshu.R;
import java.io.File;
import java.util.List;

public class ImagePreviewAdapter extends RecyclerView.Adapter<ImagePreviewAdapter.PreviewViewHolder> {

    private final Context context;
    private final List<String> imagePaths; // 这个列表可以包含文件路径或 "res://" 字符串

    public ImagePreviewAdapter(Context context, List<String> imagePaths) {
        this.context = context;
        this.imagePaths = imagePaths;
    }

    @NonNull
    @Override
    public PreviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_image_preview, parent, false);
        return new PreviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PreviewViewHolder holder, int position) {
        String path = imagePaths.get(position);
        holder.bindData(path);
    }

    @Override
    public int getItemCount() {
        return imagePaths == null ? 0 : imagePaths.size();
    }

    public static class PreviewViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPreview;

        public PreviewViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPreview = itemView.findViewById(R.id.iv_preview);
        }

        public void bindData(String path) {
            if (path == null) {
                // 如果路径为 null，加载默认图片
                ivPreview.setImageResource(R.drawable.avator_11);
                return;
            }

            // --- 核心修改：增加路径类型判断 ---
            if (path.startsWith("res://")) {
                // 1. 处理 "res://" 格式的资源
                String resourceName = path.substring("res://".length());
                int resId = itemView.getContext().getResources()
                        .getIdentifier(resourceName, "drawable", itemView.getContext().getPackageName());
                if (resId != 0) {
                    ivPreview.setImageResource(resId); // 使用 setImageResource
                } else {
                    ivPreview.setImageResource(R.drawable.avator_7); // 加载失败时的默认图
                }
            } else {
                // 2. 处理普通文件路径，使用你原来的方式
                File imageFile = new File(path);
                if (imageFile.exists()) {
                    ivPreview.setImageURI(Uri.fromFile(imageFile));
                } else {
                    // 如果文件不存在，加载默认图片
                    ivPreview.setImageResource(R.drawable.avator_17);
                }
            }
        }
    }
}