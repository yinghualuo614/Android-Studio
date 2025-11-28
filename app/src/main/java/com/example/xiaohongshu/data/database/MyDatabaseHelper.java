package com.example.xiaohongshu.data.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.widget.Toast;

import com.example.xiaohongshu.R;
import com.example.xiaohongshu.controller.UserController;
import com.example.xiaohongshu.recyclerview.bean.UserBean;
import com.example.xiaohongshu.service.BlogsDao;
import com.example.xiaohongshu.service.ImagesBlogsDao;
import com.example.xiaohongshu.service.Impl.BlogsDaoImpl;
import com.example.xiaohongshu.service.Impl.ImagesBlogsDaoImpl;
import com.example.xiaohongshu.service.Impl.UserDaoImpl;
import com.example.xiaohongshu.service.UserDao;

public class MyDatabaseHelper extends SQLiteOpenHelper {

    // 数据库文件名
    public static final String DATABASE_NAME = "BlogApp.db";
    // 数据库版本号
    private static final int DATABASE_VERSION = 1;

    // 表名
    //用户表
    public static final String TABLE_USERS = "users";
    // 列名
    public static final String USER_ID = "userId";
    public static final String USER_NAME = "userName";

    public static final String USER_AGE = "userAge";

    public static final String USER_AVATAR = "userAvatarUrl";

    //博客表
    public static final String TABLE_BLOGS = "blogs";
    public static final String BLOGS_ID = "blogId";
    public static final String BLOGS_TITLE = "blogTitle";
    public static final String BLOGS_DETAIL = "blogsDetail";

    public static final String BLOGS_LIKES = "blogsLikes";

    public static final String BLOGS_STATUS = "blogsStatus";

    public static final String BLOGS_CREATED_AT = "blogsCreatedAt";

    //博客图片表
    public static final String TABLE_BLOGS_IMAGES = "blogs_images";
    public static final String BLOGS_IMAGE_ID = "blogsImageId";
    public static final String BLOGS_IMAGE_URL = "blogsImageUrl";
    public static final String BLOGS_IMAGE_CREATED_AT = "blogsImageCreatedAt";

    // 创建表的 SQL 语句
    private static final String TABLE_CREATE_USERS =
            "CREATE TABLE " + TABLE_USERS + " (" +
                    USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    USER_NAME + " TEXT NOT NULL, " +
                    USER_AGE+ " INTEGER , " +
                    USER_AVATAR + " TEXT " +
                    ");";

    // 博客表 SQL
    private static final String TABLE_CREATE_BLOGS =
            "CREATE TABLE " + TABLE_BLOGS + " (" +
            BLOGS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            USER_ID + " INTEGER NOT NULL, " +
            BLOGS_TITLE + " TEXT NOT NULL, " +
            BLOGS_DETAIL + " TEXT, " +
            BLOGS_LIKES + " INTEGER DEFAULT 0, " +
            BLOGS_STATUS + " INTEGER DEFAULT 0, " +
            BLOGS_CREATED_AT + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY ("+ USER_ID + ") REFERENCES " + TABLE_USERS + "(" + USER_ID + ") ON DELETE CASCADE)";

    // 图片表 SQL
    private static final String TABLE_CREATE_IMAGES =
            "CREATE TABLE " + TABLE_BLOGS_IMAGES + " (" +
            BLOGS_IMAGE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            BLOGS_ID +" INTEGER NOT NULL, " +
            BLOGS_IMAGE_URL + " TEXT NOT NULL, " +
            BLOGS_IMAGE_CREATED_AT + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY ("+ BLOGS_ID + ") REFERENCES " + TABLE_BLOGS + "(" + BLOGS_ID + ") ON DELETE CASCADE)";
    private Context context;
    public MyDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 首次创建数据库时调用，执行建表语句
        db.execSQL(TABLE_CREATE_USERS);
        db.execSQL(TABLE_CREATE_BLOGS);
        db.execSQL(TABLE_CREATE_IMAGES);

    }

    /**
     * - 数据库升级：当应用更新，数据库版本号增加时，自动调用 onUpgrade() 方法，让你可以在此执行数据迁移、修改表结构等操作。
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 数据库版本升级时调用
        Log.w(MyDatabaseHelper.class.getName(),
                "Upgrading database from version " + oldVersion + " to "
                        + newVersion + ", which will destroy all old data");
        // 简单的升级策略：删除旧表，创建新表（会丢失数据）
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BLOGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BLOGS_IMAGES);
        onCreate(db);

        // 在实际项目中，应实现更复杂的数据迁移逻辑
        // 例如，当从版本1升级到版本2时，可能需要添加新列：
        // if (oldVersion < 2) {
        //     db.execSQL("ALTER TABLE " + TABLE_NOTES + " ADD COLUMN priority INTEGER DEFAULT 0");
        // }
    }

    /**
     * 数据库降级处理
     */
    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
//        // 方式1：删除旧表，重新创建低版本表结构（数据会丢失，适合开发）
//        // 注意：需先删除所有表（按实际表名修改）
//        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
//        // 调用onCreate创建低版本表结构
//        onCreate(db);
//        // 最后必须调用setVersion，将数据库版本更新为新版本（避免重复触发降级）
//        db.setVersion(newVersion);


        // 假设：从版本2降级到版本1，版本2比版本1多了一个"COLUMN_PHONE"字段
        // 目标：保留原有数据，删除新增的字段（版本1没有的字段）

        // 步骤1：创建临时表，存储版本2的数据
        db.execSQL("CREATE TABLE " + TABLE_USERS + "_temp ("
                + USER_ID + " INTEGER PRIMARY KEY, "
                + USER_NAME + " TEXT, "
                + USER_AGE + " INTEGER, "
                + USER_AVATAR + " TEXT, "
                + "phone TEXT)"); // 版本2新增的字段

        // 步骤2：将版本2的数据复制到临时表
        db.execSQL("INSERT INTO " + TABLE_USERS + "_temp SELECT * FROM " + TABLE_USERS);

        // 步骤3：删除原表
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);

        // 步骤4：创建版本1的表结构（无phone字段）
        onCreate(db);

        // 步骤5：将临时表中版本1需要的数据复制回原表（忽略phone字段）
        db.execSQL("INSERT INTO " + TABLE_USERS + " (" + USER_ID + ", " + USER_NAME + ","+ USER_AGE + ", " + USER_AVATAR + ")"
                + " SELECT " + USER_ID + ", " + USER_NAME + ","+ USER_AGE + ", " + USER_AVATAR + " FROM " + TABLE_USERS + "_temp");

        // 步骤6：删除临时表
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS + "_temp");

        // 步骤7：更新数据库版本为目标版本
        db.setVersion(newVersion);

        Toast.makeText(context, "数据库已降级到Version 1 " + newVersion, Toast.LENGTH_SHORT).show();
    }

    public UserDao getUserDao() {
        // getWritableDatabase() 会确保数据库已创建和打开
        return new UserDaoImpl(getWritableDatabase());
    }

    public BlogsDao getBlogsDao() {
        // getWritableDatabase() 会确保数据库已创建和打开
        return new BlogsDaoImpl(getWritableDatabase());
    }

    public ImagesBlogsDao getImagesBlogsDao() {
        // getWritableDatabase() 会确保数据库已创建和打开
        return new ImagesBlogsDaoImpl(getWritableDatabase());
    }


    // 假设你的数据库帮助类是 MyDatabaseHelper
    public void insertUser(UserBean user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
//        UserController userController = new UserController(context);
        // userid 从1开始，这里直接用传入的userid
        values.put(MyDatabaseHelper.USER_ID, user.getId());
        values.put(MyDatabaseHelper.USER_NAME, user.getName());
        values.put(MyDatabaseHelper.USER_AGE, user.getAge());
        values.put(MyDatabaseHelper.USER_AVATAR, user.getImage_url());
        // 执行插入
        db.insert(MyDatabaseHelper.TABLE_USERS, null, values);
        db.close();
    }

    // 示例：生成 count 个随机用户（userid从1开始）
    public void generateRandomUsers(Context context, int count) {
        // 示例：生成 count 个随机用户（userid从1开始）
            MyDatabaseHelper dbHelper = new MyDatabaseHelper(context);
            // 模拟随机用户名
            String[] randomNames = {"小明", "小红", "小刚", "小丽", "小华", "小亮", "小美", "小强"};

            for (int i = 0; i < count; i++) {
                // userid 从1开始，递增
                long userId = i + 1;
                // 随机选用户名
                String userName = randomNames[(int) (Math.random() * randomNames.length)];
                // 随机生成年龄（18-30岁）
                int userAge = 18 + (int) (Math.random() * 13);

                // --- 重点修改部分 ---
                // 1. 随机生成一个 1 到 20 之间的整数
                int randomAvatarNumber = 1 + (int) (Math.random() * 20);

                // 2. 根据随机数动态构建图片名称的字符串，例如 "avatar_5"
                String avatarFileName = "avatar_" + randomAvatarNumber;

                // 3. 使用 getIdentifier() 方法根据字符串名称获取资源 ID
                //    第一个参数是资源名称，第二个是资源类型（"drawable"），第三个是应用包名
                int avatarResId = context.getResources().getIdentifier(avatarFileName, "drawable", context.getPackageName());

                // 4. 检查资源ID是否有效（防止因文件名错误导致找不到资源）
                if (avatarResId == 0) {
                    // 如果找不到，使用一个默认的头像资源ID作为 fallback
                    avatarResId = R.drawable.avator_1;
                    Log.w("generateUsers", "Could not find drawable resource: " + avatarFileName + ". Using default.");
                }
                // --- 修改结束 ---

                // 创建UserBean并插入数据库
                // 注意：这里假设你的UserBean的构造函数或setter方法已经修改为接受资源ID（int类型）
                String avatarPath = "res://" + avatarFileName;
                UserBean user = new UserBean(userId, userName, userAge, avatarPath);
                dbHelper.insertUser(user);
            }
    }
    public boolean isUsersTableEmpty() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS, null);

        if (cursor != null && cursor.moveToFirst()) {
            int count = cursor.getInt(0);
            cursor.close();
            db.close();
            return count == 0; // 如果 count 是 0，说明表为空
        }

        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return true; // 如果查询失败，也视为空，以便插入初始数据
    }


}
