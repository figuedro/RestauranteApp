package br.unisanta.restauranteapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.unisanta.restauranteapp.databinding.ActivityRegisterBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val db = Firebase.firestore

         auth = Firebase.auth

        binding.btnRegister.setOnClickListener {
            val email = binding.txtEmail.text.toString()
            val senha = binding.txtSenha.text.toString()
            val tipo = binding.txtTipo.text.toString()
            var id = ""
            auth.createUserWithEmailAndPassword(email, senha)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)
                        id = auth.currentUser?.tenantId.toString()
                    } else {
                        id = ""
                        Toast.makeText(this, "Erro ao fazer login", Toast.LENGTH_SHORT).show()
                    }
                }

            val usuario = hashMapOf(
                "email" to email,
                "senha" to senha,
                "tipo" to tipo,
                "id" to id
            )

            db.collection("usuarios")
                .add(usuario)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful){
                        Toast.makeText(this, "Pedido cadastrado com sucesso", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Erro ao cadastrar pedido", Toast.LENGTH_SHORT).show()
                    }
                }
        }

    }
}