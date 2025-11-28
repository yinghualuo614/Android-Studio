package com.example.xiaohongshu.recyclerview.bean;

public class BlogsBean {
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

    public Long getId() {
        return id;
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
