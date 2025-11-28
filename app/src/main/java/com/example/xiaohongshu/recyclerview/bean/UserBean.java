package com.example.xiaohongshu.recyclerview.bean;

import android.os.Parcel;
import android.os.Parcelable;

public class UserBean implements Parcelable  {
    private Long id;
    private String name;

    private int age;
    private String image_url;


    public UserBean(Long id, String name, int age, String image_url) {
        this.id = id;
        this.name = name;

        this.image_url = image_url;
        this.age = age;
    }

    // 2. 从 Parcel 中读取数据的构造函数
    protected UserBean(Parcel in) {
        id = in.readLong();
        name = in.readString();
        age = in.readInt();
        image_url = in.readString();
    }

    // 3. 必须实现的 Creator 接口
    public static final Creator<UserBean> CREATOR = new Creator<UserBean>() {
        @Override
        public UserBean createFromParcel(Parcel in) {
            return new UserBean(in);
        }

        @Override
        public UserBean[] newArray(int size) {
            return new UserBean[size];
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
        dest.writeString(name);
        dest.writeInt(age);
        dest.writeString(image_url);
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setImage_url(String image_url) {
        this.image_url = image_url;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getImage_url() {
        return image_url;
    }

    @Override
    public String toString() {
        return "UserBean{" +
                "userId='" + id + '\'' +
                ", userName='" + name + '\'' +
                ", userAge=" + age +
                ", userAvatarUrl='" + image_url + '\'' +
                '}';
    }
}
