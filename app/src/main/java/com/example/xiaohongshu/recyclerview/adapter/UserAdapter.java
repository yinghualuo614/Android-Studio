package com.example.xiaohongshu.recyclerview.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.xiaohongshu.R;
import com.example.xiaohongshu.controller.ImagesBlogsController;
import com.example.xiaohongshu.controller.UserController;
import com.example.xiaohongshu.recyclerview.bean.BlogsBean;
import com.example.xiaohongshu.recyclerview.bean.ImagesBlogsBean;
import com.example.xiaohongshu.recyclerview.bean.UserBean;
import com.example.xiaohongshu.recyclerview.viewholder.UserViewHolder;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserViewHolder>{
    private UserController mUserController;
    private ImagesBlogsController mImagesBlogsController;
    private List<UserBean> mUserList;
    private List<BlogsBean> mBlogList;

    // 构造方法：接收数据集
    public UserAdapter(List<BlogsBean> mBlogList) {
        this.mBlogList = mBlogList;
    }
    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemRootView = LayoutInflater.from(parent.getContext()).inflate(R.layout.recycler_item_user, parent, false);
        //创建返回的ViewHolder
        return new UserViewHolder(itemRootView);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        BlogsBean blogBean = mBlogList.get(position);
        UserBean userBean = mUserController.getUserById(blogBean.getUserId());
        ImagesBlogsBean imagesBlogsBean = mImagesBlogsController.queryByBlogsId(blogBean.getId()).get(0);
        // 调用ViewHolder的bindData方法绑定数据
        holder.bindData(userBean, blogBean, imagesBlogsBean);
    }

    @Override
    public int getItemCount() {
        return 0;
    }
    // 数据更新（后续刷新列表用）
    public void updateData(List<UserBean> newUserList) {
        this.mUserList = newUserList;
        // 通知RecyclerView数据已变更
        notifyDataSetChanged();
    }
}
