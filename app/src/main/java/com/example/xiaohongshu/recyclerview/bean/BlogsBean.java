package com.example.xiaohongshu.recyclerview.bean;

import android.os.Parcel;
import android.os.Parcelable;

public class BlogsBean implements Parcelable {
    private Long id;
    private Long userId;
    private String title;
    private String detail;
    private int likes;

    private int status;
    private Long created_at;

    public BlogsBean(Long id, Long userId, String title, String detail, int likes, int status, Long created_at) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.detail = detail;
        this.likes = likes;
        this.status = status;
        this.created_at = created_at;
    }
    // 2. 新增：不包含 id 的构造函数，专门用于创建新博客准备插入数据库时使用
    // 3. 甚至可以为了更方便，提供一个更简洁的构造函数，默认 likes=0, status=1
    public BlogsBean(Long userId, String title, String detail, int status, Long created_at) {
        this.userId = userId;
        this.title = title;
        this.detail = detail;
        this.likes = 0; // 默认点赞数为0
        this.status = status; // 默认状态为正常
        this.created_at = created_at;
    }

    // Parcel构造方法（用于解析数据）
    protected BlogsBean(Parcel in) {
        if (in.readByte() == 0) {
            id = null;
        } else {
            id = in.readLong();
        }
        if (in.readByte() == 0) {
            userId = null;
        } else {
            userId = in.readLong();
        }
        title = in.readString();
        detail = in.readString();
        status = in.readInt();
        created_at = in.readLong();
    }

    // 必须实现的方法
    public static final Creator<BlogsBean> CREATOR = new Creator<BlogsBean>() {
        @Override
        public BlogsBean createFromParcel(Parcel in) {
            return new BlogsBean(in);
        }

        @Override
        public BlogsBean[] newArray(int size) {
            return new BlogsBean[size];
        }
    };


    public Long getId() {
        return id;
    }

    // Parcelable接口方法（直接返回0即可）
    @Override
    public int describeContents() {
        return 0;
    }

    // 写入数据到Parcel（顺序要和解析顺序一致）
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        if (id == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeLong(id);
        }
        if (userId == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeLong(userId);
        }
        dest.writeString(title);
        dest.writeString(detail);
        dest.writeInt(status);
        dest.writeLong(created_at);
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public Long getCreated_at() {
        return created_at;
    }

    public void setCreated_at(Long created_at) {
        this.created_at = created_at;
    }
    public int getStatus() {
        return status;
    }
    public void setStatus(int status) {
        this.status = status;
    }

}
