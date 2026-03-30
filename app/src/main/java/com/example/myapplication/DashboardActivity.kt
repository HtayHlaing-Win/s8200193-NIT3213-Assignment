package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.api.Entity
import com.example.myapplication.api.RetrofitClient
import kotlinx.coroutines.launch

class DashboardActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private val entityList = mutableListOf<Entity>()
    private lateinit var adapter: EntityAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.dashboardProgressBar)
        
        adapter = EntityAdapter(entityList)
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        val keypass = intent.getStringExtra("KEYPASS") ?: "sit"
        fetchEntities(keypass) 
    }

    private fun fetchEntities(keypass: String) {
        progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getEntities(keypass)
                progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    response.body()?.entities?.let {
                        entityList.clear()
                        entityList.addAll(it)
                        adapter.notifyDataSetChanged()
                    }
                } else {
                    Toast.makeText(this@DashboardActivity, "Failed to load data", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@DashboardActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    class EntityAdapter(private val entities: List<Entity>) : RecyclerView.Adapter<EntityAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val prop1: TextView = view.findViewById(R.id.property1Text)
            val prop2: TextView = view.findViewById(R.id.property2Text)
            val desc: TextView = view.findViewById(R.id.descriptionText)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_entity, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val entity = entities[position]
            holder.prop1.text = entity.property1
            holder.prop2.text = entity.property2
            holder.desc.text = entity.description
        }

        override fun getItemCount() = entities.size
    }
}
