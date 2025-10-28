package com.nurturesmartspending;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "NurtureSpending.db";
    private static final int DATABASE_VERSION = 7;

    // Expenses table
    private static final String TABLE_EXPENSES = "expenses";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_AMOUNT = "amount";
    private static final String COLUMN_CATEGORY = "category";
    private static final String COLUMN_DESCRIPTION = "description";
    private static final String COLUMN_IS_ECO = "is_eco";
    private static final String COLUMN_ECO_POINTS = "eco_points";

    // Budget table
    private static final String TABLE_BUDGET = "budget";
    private static final String COLUMN_BUDGET_AMOUNT = "amount";
    
    // Income table
    private static final String TABLE_INCOME = "income";
    private static final String COLUMN_SOURCE = "source";
    
    // Challenges table
    private static final String TABLE_CHALLENGES = "challenges";
    private static final String COLUMN_CHALLENGE_ID = "challenge_id";
    private static final String COLUMN_CHALLENGE_NAME = "challenge_name";
    private static final String COLUMN_CHALLENGE_CURRENT = "current";
    private static final String COLUMN_CHALLENGE_TARGET = "target";
    private static final String COLUMN_CHALLENGE_COMPLETED = "completed";
    private static final String COLUMN_CHALLENGE_REWARD = "reward_points";

    private Context context;
    
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }
    
    // Helper method to get current user ID from SharedPreferences
    public String getCurrentUserId() {
        SharedPreferences prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        String userEmail = prefs.getString("user_email", "");
        if (userEmail.isEmpty()) {
            return "";
        }
        // Use email as user ID (or hash it for security)
        return userEmail;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createExpensesTable = "CREATE TABLE " + TABLE_EXPENSES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_ID + " TEXT NOT NULL, " +
                COLUMN_DATE + " TEXT NOT NULL, " +
                COLUMN_AMOUNT + " REAL NOT NULL, " +
                COLUMN_CATEGORY + " TEXT NOT NULL, " +
                COLUMN_DESCRIPTION + " TEXT, " +
                COLUMN_IS_ECO + " INTEGER DEFAULT 0, " +
                COLUMN_ECO_POINTS + " INTEGER DEFAULT 0" +
                ")";

        String createBudgetTable = "CREATE TABLE " + TABLE_BUDGET + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_ID + " TEXT NOT NULL, " +
                COLUMN_BUDGET_AMOUNT + " REAL NOT NULL, " +
                COLUMN_DATE + " TEXT NOT NULL" +
                ")";

        String createIncomeTable = "CREATE TABLE " + TABLE_INCOME + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_ID + " TEXT NOT NULL, " +
                COLUMN_DATE + " TEXT NOT NULL, " +
                COLUMN_AMOUNT + " REAL NOT NULL, " +
                COLUMN_SOURCE + " TEXT NOT NULL, " +
                COLUMN_DESCRIPTION + " TEXT" +
                ")";

        String createChallengesTable = "CREATE TABLE " + TABLE_CHALLENGES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_ID + " TEXT NOT NULL, " +
                COLUMN_CHALLENGE_ID + " INTEGER NOT NULL, " +
                COLUMN_CHALLENGE_NAME + " TEXT NOT NULL, " +
                COLUMN_CHALLENGE_CURRENT + " INTEGER DEFAULT 0, " +
                COLUMN_CHALLENGE_TARGET + " INTEGER NOT NULL, " +
                COLUMN_CHALLENGE_COMPLETED + " INTEGER DEFAULT 0, " +
                COLUMN_CHALLENGE_REWARD + " INTEGER NOT NULL" +
                ")";

        db.execSQL(createExpensesTable);
        db.execSQL(createBudgetTable);
        db.execSQL(createIncomeTable);
        db.execSQL(createChallengesTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_EXPENSES + " ADD COLUMN " + COLUMN_IS_ECO + " INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_EXPENSES + " ADD COLUMN " + COLUMN_ECO_POINTS + " INTEGER DEFAULT 0");
        }
        if (oldVersion < 3) {
            String createChallengesTable = "CREATE TABLE IF NOT EXISTS " + TABLE_CHALLENGES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_CHALLENGE_ID + " INTEGER NOT NULL, " +
                    COLUMN_CHALLENGE_NAME + " TEXT NOT NULL, " +
                    COLUMN_CHALLENGE_CURRENT + " INTEGER DEFAULT 0, " +
                    COLUMN_CHALLENGE_TARGET + " INTEGER NOT NULL, " +
                    COLUMN_CHALLENGE_COMPLETED + " INTEGER DEFAULT 0, " +
                    COLUMN_CHALLENGE_REWARD + " INTEGER NOT NULL" +
                    ")";
            db.execSQL(createChallengesTable);
        }
        if (oldVersion < 4) {
            String createIncomeTable = "CREATE TABLE IF NOT EXISTS " + TABLE_INCOME + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_DATE + " TEXT NOT NULL, " +
                    COLUMN_AMOUNT + " REAL NOT NULL, " +
                    COLUMN_SOURCE + " TEXT NOT NULL, " +
                    COLUMN_DESCRIPTION + " TEXT" +
                    ")";
            db.execSQL(createIncomeTable);
        }
        if (oldVersion < 5) {
            // Add user_id column to all tables
            db.execSQL("ALTER TABLE " + TABLE_EXPENSES + " ADD COLUMN " + COLUMN_USER_ID + " TEXT DEFAULT ''");
            db.execSQL("ALTER TABLE " + TABLE_BUDGET + " ADD COLUMN " + COLUMN_USER_ID + " TEXT DEFAULT ''");
            db.execSQL("ALTER TABLE " + TABLE_INCOME + " ADD COLUMN " + COLUMN_USER_ID + " TEXT DEFAULT ''");
            db.execSQL("ALTER TABLE " + TABLE_CHALLENGES + " ADD COLUMN " + COLUMN_USER_ID + " TEXT DEFAULT ''");
        }
        if (oldVersion < 6) {
            // Database will be re-initialized with new challenges for existing users
            // This happens automatically when initializeDefaultChallengesForUser is called
        }
        if (oldVersion < 7) {
            // Force re-initialization of all challenges for version 7
            db.execSQL("DELETE FROM " + TABLE_CHALLENGES);
        }
    }
    
    public void initializeDefaultChallengesForUser() {
        String userId = getCurrentUserId();
        if (userId.isEmpty()) return;
        
        SQLiteDatabase db = this.getWritableDatabase();
        
        // Check if challenges already exist for this user
        Cursor checkCursor = db.query(TABLE_CHALLENGES, null, COLUMN_USER_ID + "=?", 
                new String[]{userId}, null, null, null);
        if (checkCursor != null && checkCursor.getCount() > 0) {
            checkCursor.close();
            db.close();
            return; // Challenges already initialized
        }
        if (checkCursor != null) checkCursor.close();
        
        // Challenge 1: Buy eco products
        ContentValues cv1 = new ContentValues();
        cv1.put(COLUMN_USER_ID, userId);
        cv1.put(COLUMN_CHALLENGE_ID, 1);
        cv1.put(COLUMN_CHALLENGE_NAME, "Buy 3 eco products");
        cv1.put(COLUMN_CHALLENGE_CURRENT, 0);
        cv1.put(COLUMN_CHALLENGE_TARGET, 3);
        cv1.put(COLUMN_CHALLENGE_COMPLETED, 0);
        cv1.put(COLUMN_CHALLENGE_REWARD, 15);
        db.insert(TABLE_CHALLENGES, null, cv1);
        
        // Challenge 2: Avoid plastic
        ContentValues cv2 = new ContentValues();
        cv2.put(COLUMN_USER_ID, userId);
        cv2.put(COLUMN_CHALLENGE_ID, 2);
        cv2.put(COLUMN_CHALLENGE_NAME, "Avoid plastic for 5 days");
        cv2.put(COLUMN_CHALLENGE_CURRENT, 0);
        cv2.put(COLUMN_CHALLENGE_TARGET, 5);
        cv2.put(COLUMN_CHALLENGE_COMPLETED, 0);
        cv2.put(COLUMN_CHALLENGE_REWARD, 20);
        db.insert(TABLE_CHALLENGES, null, cv2);
        
        // Challenge 3: Earn eco points
        ContentValues cv3 = new ContentValues();
        cv3.put(COLUMN_USER_ID, userId);
        cv3.put(COLUMN_CHALLENGE_ID, 3);
        cv3.put(COLUMN_CHALLENGE_NAME, "Earn 50 eco points");
        cv3.put(COLUMN_CHALLENGE_CURRENT, 0);
        cv3.put(COLUMN_CHALLENGE_TARGET, 50);
        cv3.put(COLUMN_CHALLENGE_COMPLETED, 0);
        cv3.put(COLUMN_CHALLENGE_REWARD, 30);
        db.insert(TABLE_CHALLENGES, null, cv3);
        
        // Challenge 4: Use public transport
        ContentValues cv4 = new ContentValues();
        cv4.put(COLUMN_USER_ID, userId);
        cv4.put(COLUMN_CHALLENGE_ID, 4);
        cv4.put(COLUMN_CHALLENGE_NAME, "Use public transport 10 times");
        cv4.put(COLUMN_CHALLENGE_CURRENT, 0);
        cv4.put(COLUMN_CHALLENGE_TARGET, 10);
        cv4.put(COLUMN_CHALLENGE_COMPLETED, 0);
        cv4.put(COLUMN_CHALLENGE_REWARD, 25);
        db.insert(TABLE_CHALLENGES, null, cv4);
        
        // Challenge 5: Buy local products
        ContentValues cv5 = new ContentValues();
        cv5.put(COLUMN_USER_ID, userId);
        cv5.put(COLUMN_CHALLENGE_ID, 5);
        cv5.put(COLUMN_CHALLENGE_NAME, "Buy local products 5 times");
        cv5.put(COLUMN_CHALLENGE_CURRENT, 0);
        cv5.put(COLUMN_CHALLENGE_TARGET, 5);
        cv5.put(COLUMN_CHALLENGE_COMPLETED, 0);
        cv5.put(COLUMN_CHALLENGE_REWARD, 20);
        db.insert(TABLE_CHALLENGES, null, cv5);
        
        // Challenge 6: Reduce energy consumption
        ContentValues cv6 = new ContentValues();
        cv6.put(COLUMN_USER_ID, userId);
        cv6.put(COLUMN_CHALLENGE_ID, 6);
        cv6.put(COLUMN_CHALLENGE_NAME, "Reduce energy 7 days");
        cv6.put(COLUMN_CHALLENGE_CURRENT, 0);
        cv6.put(COLUMN_CHALLENGE_TARGET, 7);
        cv6.put(COLUMN_CHALLENGE_COMPLETED, 0);
        cv6.put(COLUMN_CHALLENGE_REWARD, 30);
        db.insert(TABLE_CHALLENGES, null, cv6);
        
        // Challenge 7: Waste reduction
        ContentValues cv7 = new ContentValues();
        cv7.put(COLUMN_USER_ID, userId);
        cv7.put(COLUMN_CHALLENGE_ID, 7);
        cv7.put(COLUMN_CHALLENGE_NAME, "Zero waste for 3 days");
        cv7.put(COLUMN_CHALLENGE_CURRENT, 0);
        cv7.put(COLUMN_CHALLENGE_TARGET, 3);
        cv7.put(COLUMN_CHALLENGE_COMPLETED, 0);
        cv7.put(COLUMN_CHALLENGE_REWARD, 35);
        db.insert(TABLE_CHALLENGES, null, cv7);
        
        // Challenge 8: Support sustainable brands
        ContentValues cv8 = new ContentValues();
        cv8.put(COLUMN_USER_ID, userId);
        cv8.put(COLUMN_CHALLENGE_ID, 8);
        cv8.put(COLUMN_CHALLENGE_NAME, "💧 Refill, Don't Buy - Use reusable water bottle");
        cv8.put(COLUMN_CHALLENGE_CURRENT, 0);
        cv8.put(COLUMN_CHALLENGE_TARGET, 7);
        cv8.put(COLUMN_CHALLENGE_COMPLETED, 0);
        cv8.put(COLUMN_CHALLENGE_REWARD, 5);
        db.insert(TABLE_CHALLENGES, null, cv8);
        
        // Challenge 9-50: All challenges
        ContentValues[] dailyChallenges = {
            createChallenge(9, userId, "🚶 Walk It Out - Walk/cycle instead of cab", 7, 10),
            createChallenge(10, userId, "🍃 Meatless Monday - Eat vegetarian for a day", 1, 8),
            createChallenge(11, userId, "🛒 Bring Your Bag - Use cloth bag for groceries", 5, 5),
            createChallenge(12, userId, "⚡ Power Saver - Unplug devices at night", 7, 5),
            createChallenge(13, userId, "☕ BYO Cup - Bring your own coffee cup", 5, 6),
            createChallenge(14, userId, "🧴 Plastic-Free Week - Avoid single-use plastics", 7, 30),
            createChallenge(15, userId, "🪴 Green Thumb - Plant a tree or care for plants", 1, 25),
            createChallenge(16, userId, "♻️ Recycle Roundup - Properly segregate waste", 7, 20),
            createChallenge(17, userId, "👕 Eco Wardrobe - Buy sustainable clothing", 1, 15),
            createChallenge(18, userId, "🚌 Public Transport Hero - Use public transport", 7, 25),
            createChallenge(19, userId, "📦 Minimalist Living - Avoid unnecessary shopping", 7, 20),
            createChallenge(20, userId, "💡 Energy Saver - Reduce power usage 10%", 30, 40),
            createChallenge(21, userId, "🚿 Water Warrior - Reduce water usage", 30, 35),
            createChallenge(22, userId, "🛍️ Buy Local - Support local markets", 10, 30),
            createChallenge(23, userId, "📚 Eco Education - Read sustainability resources", 3, 25),
            createChallenge(24, userId, "🌾 Compost Champ - Start composting", 1, 40),
            createChallenge(25, userId, "🤝 Eco Buddy - Invite friend to join app", 1, 10),
            createChallenge(26, userId, "📸 Share Your Green - Post eco-friendly photo", 1, 10),
            createChallenge(27, userId, "🏆 Leaderboard - Stay in top 10 Eco Scores", 7, 25),
            createChallenge(28, userId, "🏡 Neighborhood Clean-up - Join cleanliness drive", 1, 50),
            createChallenge(29, userId, "🎁 Donate to Nature - Use eco points for trees", 1, 30),
            createChallenge(30, userId, "🌸 Earth Day - Complete 3 eco actions in one day", 3, 50),
            createChallenge(31, userId, "🌿 Herb Garden - Grow your own herbs at home", 1, 30),
            createChallenge(32, userId, "♻️ Upcycle Master - Repurpose 3 old items", 3, 25),
            createChallenge(33, userId, "💚 Vegan Week - Follow vegan diet for a week", 7, 50),
            createChallenge(34, userId, "🚶‍♀️ Step Challenge - Walk 10,000 steps daily for a week", 7, 35),
            createChallenge(35, userId, "🌱 Indoor Plants - Add 3 plants to your home", 3, 20),
            createChallenge(36, userId, "📖 Read Sustainability - Read 2 eco books", 2, 30),
            createChallenge(37, userId, "🍃 Cloth Napkins - Use cloth napkins for meals", 10, 15),
            createChallenge(38, userId, "🌊 Ocean Warrior - Skip single-use bottles", 14, 40),
            createChallenge(39, userId, "🌍 Carbon Neutral Day - Zero emissions for one day", 1, 50),
            createChallenge(40, userId, "🔄 Swap Don't Shop - Participate in swap event", 1, 20),
            createChallenge(41, userId, "🌳 Tree Hugger - Plant 1 new tree", 1, 50),
            createChallenge(42, userId, "🚲 Bike to Work - Cycle to work 5 days", 5, 40),
            createChallenge(43, userId, "🔋 Energy Audit - Track energy usage for week", 7, 30),
            createChallenge(44, userId, "🍞 Zero Waste Kitchen - No food waste for a week", 7, 45),
            createChallenge(45, userId, "🌻 Community Garden - Volunteer at garden", 1, 30),
            createChallenge(46, userId, "💡 LED Upgrade - Replace 5 bulbs with LEDs", 5, 25),
            createChallenge(47, userId, "🧹 DIY Cleaners - Make natural cleaning products", 3, 20),
            createChallenge(48, userId, "🎒 Reusable Lifestyle - Use reusable items for 10 days", 10, 30),
            createChallenge(49, userId, "📱 Digital Minimalist - Reduce screen time 25%", 7, 15),
            createChallenge(50, userId, "🌟 Eco Ambassador - Teach someone eco-tips", 1, 35)
        };
        
        for (ContentValues cv : dailyChallenges) {
            db.insert(TABLE_CHALLENGES, null, cv);
        }
        
        db.close();
    }
    
    private ContentValues createChallenge(int id, String userId, String name, int target, int reward) {
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_USER_ID, userId);
        cv.put(COLUMN_CHALLENGE_ID, id);
        cv.put(COLUMN_CHALLENGE_NAME, name);
        cv.put(COLUMN_CHALLENGE_CURRENT, 0);
        cv.put(COLUMN_CHALLENGE_TARGET, target);
        cv.put(COLUMN_CHALLENGE_COMPLETED, 0);
        cv.put(COLUMN_CHALLENGE_REWARD, reward);
        return cv;
    }

    // Expense operations
    public boolean addExpense(String date, double amount, String category, String description, boolean isEco, int ecoPoints) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_USER_ID, getCurrentUserId());
        cv.put(COLUMN_DATE, date);
        cv.put(COLUMN_AMOUNT, amount);
        cv.put(COLUMN_CATEGORY, category);
        cv.put(COLUMN_DESCRIPTION, description);
        cv.put(COLUMN_IS_ECO, isEco ? 1 : 0);
        cv.put(COLUMN_ECO_POINTS, ecoPoints);
        long result = db.insert(TABLE_EXPENSES, null, cv);
        db.close();
        return result != -1;
    }

    public boolean updateExpense(int id, String date, double amount, String category, String description, boolean isEco, int ecoPoints) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_DATE, date);
        cv.put(COLUMN_AMOUNT, amount);
        cv.put(COLUMN_CATEGORY, category);
        cv.put(COLUMN_DESCRIPTION, description);
        cv.put(COLUMN_IS_ECO, isEco ? 1 : 0);
        cv.put(COLUMN_ECO_POINTS, ecoPoints);
        int result = db.update(TABLE_EXPENSES, cv, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public boolean deleteExpense(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_EXPENSES, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public List<Expense> getAllExpenses() {
        List<Expense> expenseList = new ArrayList<>();
        String userId = getCurrentUserId();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_EXPENSES, null, COLUMN_USER_ID + "=?", 
                new String[]{userId}, null, null, COLUMN_DATE + " DESC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));
                boolean isEco = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_ECO)) == 1;
                int ecoPoints = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ECO_POINTS));
                expenseList.add(new Expense(id, date, amount, category, description, isEco, ecoPoints));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return expenseList;
    }

    public List<Expense> getExpensesByCategory(String category) {
        List<Expense> expenseList = new ArrayList<>();
        String userId = getCurrentUserId();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_EXPENSES, null, COLUMN_CATEGORY + "=? AND " + COLUMN_USER_ID + "=?", 
                new String[]{category, userId}, null, null, COLUMN_DATE + " DESC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT));
                String cat = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));
                boolean isEco = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_ECO)) == 1;
                int ecoPoints = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ECO_POINTS));
                expenseList.add(new Expense(id, date, amount, cat, description, isEco, ecoPoints));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return expenseList;
    }

    public double getTotalExpenses() {
        String userId = getCurrentUserId();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_EXPENSES + 
                " WHERE " + COLUMN_USER_ID + "=?", new String[]{userId});
        double total = 0;
        if (cursor != null && cursor.moveToFirst()) {
            total = cursor.getDouble(0);
            cursor.close();
        }
        db.close();
        return total;
    }

    public double getTotalExpensesByMonth(String month) {
        String userId = getCurrentUserId();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_EXPENSES + 
                " WHERE " + COLUMN_DATE + " LIKE ? AND " + COLUMN_USER_ID + "=?", 
                new String[]{month + "%", userId});
        double total = 0;
        if (cursor != null && cursor.moveToFirst()) {
            total = cursor.getDouble(0);
            cursor.close();
        }
        db.close();
        return total;
    }

    // Budget operations
    public boolean setBudget(double amount, String month) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_USER_ID, getCurrentUserId());
        cv.put(COLUMN_BUDGET_AMOUNT, amount);
        cv.put(COLUMN_DATE, month);
        long result = db.insert(TABLE_BUDGET, null, cv);
        db.close();
        return result != -1;
    }

    public double getBudget(String month) {
        String userId = getCurrentUserId();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_BUDGET, new String[]{COLUMN_BUDGET_AMOUNT}, 
                COLUMN_DATE + "=? AND " + COLUMN_USER_ID + "=?", new String[]{month, userId}, null, null, null);
        double budget = 0;
        if (cursor != null && cursor.moveToFirst()) {
            budget = cursor.getDouble(0);
            cursor.close();
        }
        db.close();
        return budget;
    }

    public boolean updateBudget(double amount, String month) {
        String userId = getCurrentUserId();
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_BUDGET_AMOUNT, amount);
        int result = db.update(TABLE_BUDGET, cv, COLUMN_DATE + "=? AND " + COLUMN_USER_ID + "=?", new String[]{month, userId});
        if (result == 0) {
            cv.put(COLUMN_USER_ID, userId);
            cv.put(COLUMN_DATE, month);
            result = (int) db.insert(TABLE_BUDGET, null, cv);
        }
        db.close();
        return result > 0;
    }

    public java.util.Map<String, Double> getCategoryTotals() {
        String userId = getCurrentUserId();
        java.util.Map<String, Double> categoryMap = new java.util.HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_CATEGORY + ", SUM(" + COLUMN_AMOUNT + 
                ") as total FROM " + TABLE_EXPENSES + " WHERE " + COLUMN_USER_ID + "=? GROUP BY " + COLUMN_CATEGORY, 
                new String[]{userId});
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY));
                double total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"));
                categoryMap.put(category, total);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return categoryMap;
    }

    // Eco-related methods
    public int getTotalEcoPoints() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_ECO_POINTS + ") FROM " + TABLE_EXPENSES, null);
        int total = 0;
        if (cursor != null && cursor.moveToFirst()) {
            total = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return total;
    }

    public int getEcoPointsByMonth(String month) {
        String userId = getCurrentUserId();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_ECO_POINTS + ") FROM " + TABLE_EXPENSES + 
                " WHERE " + COLUMN_DATE + " LIKE ? AND " + COLUMN_USER_ID + "=?", 
                new String[]{month + "%", userId});
        int total = 0;
        if (cursor != null && cursor.moveToFirst()) {
            total = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return total;
    }

    public int getEcoFriendlyCountByMonth(String month) {
        String userId = getCurrentUserId();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_EXPENSES + 
                " WHERE " + COLUMN_DATE + " LIKE ? AND " + COLUMN_IS_ECO + " = 1 AND " + COLUMN_USER_ID + "=?", 
                new String[]{month + "%", userId});
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return count;
    }

    public int getTotalExpenseCountByMonth(String month) {
        String userId = getCurrentUserId();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_EXPENSES + 
                " WHERE " + COLUMN_DATE + " LIKE ? AND " + COLUMN_USER_ID + "=?", 
                new String[]{month + "%", userId});
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return count;
    }

    // Calculate carbon footprint reduction (rough estimate: 0.1 kg CO2 per eco point)
    public double getCarbonFootprintReduction(String month) {
        int ecoPoints = getEcoPointsByMonth(month);
        return ecoPoints * 0.1; // 0.1 kg CO2 per eco point
    }
    
    // Income operations
    public boolean addIncome(String date, double amount, String source, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_USER_ID, getCurrentUserId());
        cv.put(COLUMN_DATE, date);
        cv.put(COLUMN_AMOUNT, amount);
        cv.put(COLUMN_SOURCE, source);
        cv.put(COLUMN_DESCRIPTION, description);
        long result = db.insert(TABLE_INCOME, null, cv);
        db.close();
        return result != -1;
    }
    
    public List<Income> getAllIncome() {
        String userId = getCurrentUserId();
        List<Income> incomeList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_INCOME, null, COLUMN_USER_ID + "=?", 
                new String[]{userId}, null, null, COLUMN_DATE + " DESC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT));
                String source = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SOURCE));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));
                incomeList.add(new Income(id, date, amount, source, description));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return incomeList;
    }
    
    public double getTotalIncome() {
        String userId = getCurrentUserId();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_INCOME + 
                " WHERE " + COLUMN_USER_ID + "=?", new String[]{userId});
        double total = 0;
        if (cursor != null && cursor.moveToFirst()) {
            total = cursor.getDouble(0);
            cursor.close();
        }
        db.close();
        return total;
    }
    
    public double getTotalIncomeByMonth(String month) {
        String userId = getCurrentUserId();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_INCOME + 
                " WHERE " + COLUMN_DATE + " LIKE ? AND " + COLUMN_USER_ID + "=?", 
                new String[]{month + "%", userId});
        double total = 0;
        if (cursor != null && cursor.moveToFirst()) {
            total = cursor.getDouble(0);
            cursor.close();
        }
        db.close();
        return total;
    }
    
    // Challenge operations
    public Challenge getChallenge(int challengeId) {
        String userId = getCurrentUserId();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CHALLENGES, null, COLUMN_CHALLENGE_ID + "=? AND " + COLUMN_USER_ID + "=?", 
                new String[]{String.valueOf(challengeId), userId}, null, null, null);
        
        Challenge challenge = null;
        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
            int chId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CHALLENGE_ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CHALLENGE_NAME));
            int current = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CHALLENGE_CURRENT));
            int target = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CHALLENGE_TARGET));
            boolean completed = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CHALLENGE_COMPLETED)) == 1;
            int reward = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CHALLENGE_REWARD));
            
            challenge = new Challenge(id, chId, name, current, target, completed, reward);
            cursor.close();
        }
        db.close();
        return challenge;
    }
    
    public List<Challenge> getAllChallenges() {
        String userId = getCurrentUserId();
        List<Challenge> challengeList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CHALLENGES, null, COLUMN_USER_ID + "=?", 
                new String[]{userId}, null, null, COLUMN_CHALLENGE_ID + " ASC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                int chId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CHALLENGE_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CHALLENGE_NAME));
                int current = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CHALLENGE_CURRENT));
                int target = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CHALLENGE_TARGET));
                boolean completed = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CHALLENGE_COMPLETED)) == 1;
                int reward = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CHALLENGE_REWARD));
                
                challengeList.add(new Challenge(id, chId, name, current, target, completed, reward));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return challengeList;
    }
    
    public boolean updateChallengeProgress(int challengeId, int newProgress) {
        String userId = getCurrentUserId();
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_CHALLENGE_CURRENT, newProgress);
        int result = db.update(TABLE_CHALLENGES, cv, COLUMN_CHALLENGE_ID + "=? AND " + COLUMN_USER_ID + "=?", 
                new String[]{String.valueOf(challengeId), userId});
        db.close();
        return result > 0;
    }
    
    public boolean completeChallenge(int challengeId) {
        String userId = getCurrentUserId();
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_CHALLENGE_COMPLETED, 1);
        int result = db.update(TABLE_CHALLENGES, cv, COLUMN_CHALLENGE_ID + "=? AND " + COLUMN_USER_ID + "=?", 
                new String[]{String.valueOf(challengeId), userId});
        db.close();
        return result > 0;
    }
    
    public int getChallengeReward(int challengeId) {
        String userId = getCurrentUserId();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CHALLENGES, new String[]{COLUMN_CHALLENGE_REWARD}, 
                COLUMN_CHALLENGE_ID + "=? AND " + COLUMN_USER_ID + "=?", 
                new String[]{String.valueOf(challengeId), userId}, null, null, null);
        int reward = 0;
        if (cursor != null && cursor.moveToFirst()) {
            reward = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return reward;
    }
    
    public boolean addEcoPointsFromChallenge(int points) {
        // Add a special expense entry for challenge rewards
        String currentDate = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date());
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_USER_ID, getCurrentUserId());
        cv.put(COLUMN_DATE, currentDate);
        cv.put(COLUMN_AMOUNT, 0);
        cv.put(COLUMN_CATEGORY, "Challenge Reward");
        cv.put(COLUMN_DESCRIPTION, "Earned from completing challenges");
        cv.put(COLUMN_IS_ECO, 1);
        cv.put(COLUMN_ECO_POINTS, points);
        SQLiteDatabase db = this.getWritableDatabase();
        long result = db.insert(TABLE_EXPENSES, null, cv);
        db.close();
        return result != -1;
    }
}
