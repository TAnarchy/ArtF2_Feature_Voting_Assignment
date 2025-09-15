package com.example.featurevoting

import android.os.Bundle
import android.text.TextUtils
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

// Data models
data class Feature(
    val id: Int,
    val title: String,
    val description: String?,
    val votes: Int,
    val created_at: String
)

data class FeaturesResponse(val features: List<Feature>)

data class FeatureResponse(val feature: Feature)

data class CreateRequest(val title: String, val description: String?)

// Retrofit API
interface ApiService {
    @GET("/api/features")
    fun listFeatures(): Call<FeaturesResponse>

    @POST("/api/features")
    fun createFeature(@Body body: CreateRequest): Call<FeatureResponse>

    @POST("/api/features/{id}/upvote")
    fun upvote(@Path("id") id: Int): Call<FeatureResponse>
}

class MainActivity : AppCompatActivity() {

    private lateinit var api: ApiService
    private lateinit var adapter: FeatureAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val client = OkHttpClient.Builder().addInterceptor(logging).build()

        val moshi = Moshi.Builder().build()
        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:4000")
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .client(client)
            .build()
        api = retrofit.create(ApiService::class.java)

        val recycler = findViewById<RecyclerView>(R.id.recycler)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = FeatureAdapter(onUpvote = { feature -> upvote(feature.id) })
        recycler.adapter = adapter

        findViewById<Button>(R.id.createButton).setOnClickListener {
            val title = findViewById<EditText>(R.id.titleInput).text.toString().trim()
            val description = findViewById<EditText>(R.id.descriptionInput).text.toString().trim()
            if (TextUtils.isEmpty(title)) {
                Toast.makeText(this, "Title required", Toast.LENGTH_SHORT).show()
            } else {
                create(title, if (description.isEmpty()) null else description)
            }
        }

        refresh()
    }

    private fun refresh() {
        api.listFeatures().enqueue(object : Callback<FeaturesResponse> {
            override fun onResponse(call: Call<FeaturesResponse>, response: Response<FeaturesResponse>) {
                if (response.isSuccessful) {
                    adapter.submit(response.body()?.features ?: emptyList())
                } else {
                    Toast.makeText(this@MainActivity, "Load failed", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<FeaturesResponse>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Network error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun create(title: String, description: String?) {
        api.createFeature(CreateRequest(title, description)).enqueue(object : Callback<FeatureResponse> {
            override fun onResponse(call: Call<FeatureResponse>, response: Response<FeatureResponse>) {
                if (response.isSuccessful) {
                    findViewById<EditText>(R.id.titleInput).setText("")
                    findViewById<EditText>(R.id.descriptionInput).setText("")
                    refresh()
                } else {
                    Toast.makeText(this@MainActivity, "Create failed", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<FeatureResponse>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Network error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun upvote(id: Int) {
        api.upvote(id).enqueue(object : Callback<FeatureResponse> {
            override fun onResponse(call: Call<FeatureResponse>, response: Response<FeatureResponse>) {
                if (response.isSuccessful) {
                    refresh()
                }
            }
            override fun onFailure(call: Call<FeatureResponse>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Network error", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
