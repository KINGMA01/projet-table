package gg.techinfo.p56.table.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class Recette(
    val id: String,
    val nom: String,
    val categorie: String,
    val origine: String,
    val instructions: String,
    val image: String
)

data class ReponseRepas(
    val meals: List<RepasJson>? = null
)

data class RepasJson(
    val idMeal: String? = null,
    val strMeal: String? = null,
    val strCategory: String? = null,
    val strArea: String? = null,
    val strInstructions: String? = null,
    val strMealThumb: String? = null
)

private fun RepasJson.versRecette(): Recette? {
    val identifiant = idMeal ?: return null
    return Recette(
        id = identifiant,
        nom = strMeal ?: "Sans nom",
        categorie = strCategory.orEmpty(),
        origine = strArea.orEmpty(),
        instructions = strInstructions.orEmpty(),
        image = strMealThumb?.replace("http://", "https://").orEmpty()
    )
}

interface TheMealApi {
    @GET("search.php")
    suspend fun chercher(@Query("s") mot: String): ReponseRepas

    @GET("lookup.php")
    suspend fun detail(@Query("i") id: String): ReponseRepas
}

interface RecetteDepot {
    suspend fun chercher(mot: String): List<Recette>
    suspend fun detail(id: String): Recette?
}

class ReseauRecetteDepot : RecetteDepot {
    private val api: TheMealApi = Retrofit.Builder()
        .baseUrl("https://www.themealdb.com/api/json/v1/1/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(TheMealApi::class.java)

    override suspend fun chercher(mot: String): List<Recette> {
        return api.chercher(mot).meals.orEmpty().mapNotNull { it.versRecette() }
    }

    override suspend fun detail(id: String): Recette? {
        return api.detail(id).meals.orEmpty().firstNotNullOfOrNull { it.versRecette() }
    }
}
