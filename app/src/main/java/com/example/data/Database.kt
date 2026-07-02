package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- entities ---

@Entity(tableName = "user_profile")
data class UserEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Health Champion",
    val weightKg: Float = 70.0f,
    val heightCm: Float = 175.0f,
    val age: Int = 25,
    val gender: String = "Male",
    val activityLevel: String = "Moderately Active",
    val healthGoal: String = "Weight Loss", // Weight Loss, Weight Gain, Maintain, Muscle Building
    val bmi: Float = 22.9f,
    val dailyCalorieTarget: Int = 2000,
    val isLoggedIn: Boolean = false,
    val loginType: String = "None" // Email, Google Fit, Fitbit, Instagram, Facebook
)

@Entity(tableName = "food_logs")
data class FoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val calories: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float,
    val organBenefits: String = "Provides general daily energy.",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_activities")
data class ActivityEntity(
    @PrimaryKey val date: String, // format "yyyy-MM-dd"
    val steps: Int = 0,
    val waterIntakeMl: Int = 0,
    val workoutMinutes: Int = 0,
    val workoutCalories: Int = 0
)

// --- DAOs ---

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserFlow(): Flow<UserEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserSync(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("UPDATE user_profile SET isLoggedIn = :isLoggedIn, loginType = :loginType WHERE id = 1")
    suspend fun updateLoginState(isLoggedIn: Boolean, loginType: String)

    @Query("DELETE FROM user_profile")
    suspend fun clearUser()
}

@Dao
interface FoodDao {
    @Query("SELECT * FROM food_logs ORDER BY timestamp DESC")
    fun getAllFoodsFlow(): Flow<List<FoodEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(food: FoodEntity)

    @Query("DELETE FROM food_logs WHERE id = :id")
    suspend fun deleteFood(id: Long)

    @Query("DELETE FROM food_logs")
    suspend fun clearAllFoods()
}

@Dao
interface ActivityDao {
    @Query("SELECT * FROM daily_activities WHERE date = :date LIMIT 1")
    fun getActivityFlow(date: String): Flow<ActivityEntity?>

    @Query("SELECT * FROM daily_activities WHERE date = :date LIMIT 1")
    suspend fun getActivitySync(date: String): ActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: ActivityEntity)

    @Query("SELECT * FROM daily_activities ORDER BY date DESC")
    fun getAllActivitiesFlow(): Flow<List<ActivityEntity>>
}

// --- Database Class ---

@Database(
    entities = [UserEntity::class, FoodEntity::class, ActivityEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun foodDao(): FoodDao
    abstract fun activityDao(): ActivityDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nutriagent_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
