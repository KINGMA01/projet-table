package gg.techinfo.p56.table.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Update

enum class Role { CUISINIER, HOTE, INVITE }

@Entity(tableName = "profils")
data class Profil(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nom: String = "",
    val photo: String = "",
    val role: Role = Role.INVITE
)

class RoleConvertisseur {
    @TypeConverter
    fun versTexte(role: Role): String = role.name

    @TypeConverter
    fun versRole(texte: String): Role = Role.valueOf(texte)
}

@Dao
interface ProfilDao {
    @Query("SELECT * FROM profils ORDER BY nom")
    suspend fun tous(): List<Profil>

    @Insert
    suspend fun inserer(profil: Profil): Long

    @Update
    suspend fun modifier(profil: Profil)

    @Delete
    suspend fun supprimer(profil: Profil)
}

@Database(entities = [Profil::class], version = 1, exportSchema = false)
@TypeConverters(RoleConvertisseur::class)
abstract class TableDatabase : RoomDatabase() {
    abstract fun profilDao(): ProfilDao

    companion object {
        @Volatile
        private var instance: TableDatabase? = null

        fun obtenir(context: Context): TableDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TableDatabase::class.java,
                    "table.db"
                ).build().also { instance = it }
            }
        }
    }
}

interface ProfilDepot {
    suspend fun tous(): List<Profil>
    suspend fun enregistrer(profil: Profil)
    suspend fun supprimer(profil: Profil)
}

class RoomProfilDepot(private val dao: ProfilDao) : ProfilDepot {
    override suspend fun tous(): List<Profil> = dao.tous()

    override suspend fun enregistrer(profil: Profil) {
        if (profil.id == 0) dao.inserer(profil) else dao.modifier(profil)
    }

    override suspend fun supprimer(profil: Profil) {
        dao.supprimer(profil)
    }
}
