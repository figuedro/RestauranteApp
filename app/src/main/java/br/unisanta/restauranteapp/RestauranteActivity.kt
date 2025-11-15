package br.unisanta.restauranteapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class RestauranteActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: PedidoAdapter
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_restaurante)

        recyclerView = findViewById(R.id.recyclerPedidos)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = PedidoAdapter()
        recyclerView.adapter = adapter

        carregarProdutos()
    }

    private fun carregarProdutos() {
        db.collection("pedidos")
            .get()
            .addOnSuccessListener { result ->
                val lista = mutableListOf<Pedido>()
                for (document in result) {
                    val nome = document.getString("item") ?: ""
                    val status = document.getString("status") ?: ""
                    val id = document.id
                    lista.add(Pedido(nome, status, id))
                }
                adapter.atualizarLista(lista)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Erro ao carregar pedidos", Toast.LENGTH_SHORT).show()
            }
    }
}