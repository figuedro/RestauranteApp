package br.unisanta.restauranteapp

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.unisanta.restauranteapp.R
import br.unisanta.restauranteapp.databinding.ActivityCadastroBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import java.time.LocalDateTime

class CadastroActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCadastroBinding
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        val statusPendente = "Pendente"
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityCadastroBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val db = Firebase.firestore
        binding.btnCadastrar.setOnClickListener{
            val item = binding.edtItem.text.toString()
            val status = statusPendente
            val horario = LocalDateTime.now().toString()


            val pedido = hashMapOf(
                "item" to item,
                "status" to status,
                "horario" to horario
            )
            db.collection("pedidos")
                .add(pedido)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful){
                        Toast.makeText(this, "Pedido cadastrado com sucesso", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Erro ao cadastrar pedido", Toast.LENGTH_SHORT).show()
                    }
                }
            binding.edtItem.text.clear()

        }
    }
}