package br.unisanta.restauranteapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class PedidoAdapter : RecyclerView.Adapter<PedidoAdapter.PedidoViewHolder>() {

    private var listaPedidos = listOf<Pedido>()
    private val db = FirebaseFirestore.getInstance()

    inner class PedidoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtNome: TextView = itemView.findViewById(R.id.txtNome)
        val txtStatus: TextView = itemView.findViewById(R.id.txtStatus)
        val radioGroup: RadioGroup = itemView.findViewById(R.id.rg_status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PedidoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pedido, parent, false)
        return PedidoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PedidoViewHolder, position: Int) {
        val pedido = listaPedidos[position]

        holder.txtNome.text = pedido.item
        holder.txtStatus.text = pedido.status

        // REMOVE O LISTENER para não disparar sozinho
        holder.radioGroup.setOnCheckedChangeListener(null)

        // Marca o radio correto
        when (pedido.status) {
            "Pendente" -> holder.radioGroup.check(R.id.rb_pendente)
            "Em preparo" -> holder.radioGroup.check(R.id.rb_em_preparo)
            "Pronto para entrega" -> holder.radioGroup.check(R.id.rb_pronto_entrega)
            "Entregue" -> holder.radioGroup.check(R.id.rb_entregue)
        }

        // Recoloca listener
        holder.radioGroup.setOnCheckedChangeListener { _, checkedId ->

            val novoStatus = when (checkedId) {
                R.id.rb_pendente -> "Pendente"
                R.id.rb_em_preparo -> "Em preparo"
                R.id.rb_pronto_entrega -> "Pronto para entrega"
                R.id.rb_entregue -> "Entregue"
                else -> return@setOnCheckedChangeListener
            }

            atualizarStatusNoFirestore(pedido.id, novoStatus)
            pedido.status = novoStatus
            holder.txtStatus.text = novoStatus
        }
    }

    override fun getItemCount() = listaPedidos.size

    fun atualizarLista(novaLista: List<Pedido>) {
        listaPedidos = novaLista
        notifyDataSetChanged()
    }

    private fun atualizarStatusNoFirestore(pedidoId: String, novoStatus: String) {
        db.collection("pedidos")
            .document(pedidoId)
            .update("status", novoStatus)
            .addOnSuccessListener {
                println("Status atualizado")
            }
            .addOnFailureListener {
                println("Erro ao atualizar")
            }
    }
}
