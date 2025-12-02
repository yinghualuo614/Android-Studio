package com.example.xiaohongshu.recyclerview.bean;

import android.os.Parcel;
import android.os.Parcelable;

public class ImagesBlogsBean implements Parcelable {
    private Long id;
    private Long blogId;
    private String imageUrl;
    private Long createdAt;
    public ImagesBlogsBean(Long id, Long blogId, String imageUrl, Long createdAt) {
        this.id = id;
        this.blogId = blogId;
        this.imageUrl = imageUrl;
        this.createdAt = createdAt;
    }
    public ImagesBlogsBean( Long blogId, String imageUrl, Long createdAt) {
        this.blogId = blogId;
        this.imageUrl = imageUrl;
        this.createdAt = createdAt;
    }

    // 2. 从 Parcel 中读取数据的构造函数
    protected ImagesBlogsBean(Parcel in) {
        id = in.readLong();
        blogId = in.readLong();
        imageUrl = in.readString();
        createdAt = in.readLong();
    }

    // 3. 必须实现的 Creator 接口
    public static final Creator<ImagesBlogsBean> CREATOR = new Creator<ImagesBlogsBean>() {
        @Override
        public ImagesBlogsBean createFromParcel(Parcel in) {
            return new ImagesBlogsBean(in);
        }

        @Override
        public ImagesBlogsBean[] newArray(int size) {
            return new ImagesBlogsBean[size];
        }
    };

    // 4. 必须实现的 describeContents 方法，通常返回 0
    @Override
    public int describeContents() {
        return 0;
    }

    // 5. 将对象写入 Parcel 的方法
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeLong(blogId);
        dest.writeString(imageUrl);
        dest.writeLong(createdAt);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBlogId() {
        return blogId;
    }

    public void setBlogId(Long blogId) {
        this.blogId = blogId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }
}
