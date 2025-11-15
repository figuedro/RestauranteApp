package br.unisanta.restauranteapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.unisanta.restauranteapp.CadastroActivity
import br.unisanta.restauranteapp.R
import br.unisanta.restauranteapp.RegisterActivity
import br.unisanta.restauranteapp.databinding.ActivityMainBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {
    //Atenção 2 linhas abaixo
    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //Atenção
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = Firebase.auth

        binding.btnLogin.setOnClickListener {
            val email = binding.edtEmail.text.toString()
            val senha = binding.edtSenha.text.toString()

            // Realiza o login com email e senha
            auth.signInWithEmailAndPassword(email, senha)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        // Busca o usuário pelo email na coleção "usuarios"
                        db.collection("usuarios")
                            .whereEqualTo("email", email)  // Filtra pelo email
                            .get()
                            .addOnSuccessListener { result ->
                                if (!result.isEmpty) {
                                    for (document in result) {
                                        // Recupera o tipo de usuário
                                        val tipo = document.getString("tipo") ?: ""

                                        // Verifica o tipo de usuário e faz o redirecionamento
                                        when (tipo) {
                                            "Cliente" -> {
                                                val intentLogin = Intent(this, CadastroActivity::class.java)
                                                startActivity(intentLogin)
                                            }
                                            "Restaurante" -> {
                                                val intentLogin = Intent(this, RestauranteActivity::class.java)
                                                startActivity(intentLogin)
                                            }
                                            else -> {
                                                Toast.makeText(this, "Tipo de usuário inválido", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                } else {
                                    // Caso não encontre nenhum usuário com o email
                                    Toast.makeText(this, "Usuário não encontrado", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .addOnFailureListener {
                                Toast.makeText(this, "Erro ao buscar usuário", Toast.LENGTH_SHORT).show()
                            }
                    } else {
                        // Erro no login
                        Toast.makeText(this, "Erro ao fazer login", Toast.LENGTH_SHORT).show()
                    }
                }
        }


        binding.btnIrParaCadastro.setOnClickListener{
            val intentLogin = Intent(this, RegisterActivity::class.java)
            startActivity(intentLogin)
        }
    }
}