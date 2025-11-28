package com.example.lembris

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.lembris.R

class ConjuntosAdapter(private val listener: ConjuntoActionListener) : // Construtor atualizado
    RecyclerView.Adapter<ConjuntosAdapter.ViewHolder>() {

    private val dados = mutableListOf<ConjuntoResponse>()

    // Interface para comunicar cliques de ação (Favoritar/Excluir) para a Activity
    interface ConjuntoActionListener {
        fun onFavoritarClick(conjunto: ConjuntoResponse, position: Int)
        fun onExcluirClick(conjunto: ConjuntoResponse, position: Int)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_flashcard_set, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = dados.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = dados[position]

        holder.title.text = item.nome
        // Assume que ConjuntoResponse tem 'num_cards'
        val cardCountText = "${item.num_cards} ${if (item.num_cards == 1) "card" else "cards"}"
        holder.info.text = cardCountText

        // 1. LÓGICA DO FAVORITO (Estado visual)
        val favoriteIconRes = if (item.favorito) R.drawable.estrela_cheia else R.drawable.estrela_vazia
        // ATENÇÃO: Se R.color.amarelo_favorito e R.color.gray não existirem, o código falhará.
        val favoriteTint = if (item.favorito) ContextCompat.getColor(holder.itemView.context, R.color.amarelo_favorito) else ContextCompat.getColor(holder.itemView.context, R.color.gray)

        holder.iconFavorite.setImageResource(favoriteIconRes)
        holder.iconFavorite.setColorFilter(favoriteTint)

        // 2. LISTENER DE CLIQUE PRINCIPAL (Abrir para Estudar)
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, EstudarFlashcardsActivity::class.java)
            intent.putExtra("CONJUNTO_ID", item.id)
            intent.putExtra("CONJUNTO_NOME", item.nome)
            holder.itemView.context.startActivity(intent)
        }

        // 3. LISTENER DO FAVORITO (Chama o método na Activity)
        holder.iconFavorite.setOnClickListener {
            listener.onFavoritarClick(item, position)
        }

        // 4. LISTENER DO EXCLUIR (Chama o método na Activity)
        holder.iconDelete.setOnClickListener {
            listener.onExcluirClick(item, position)
        }
    }

    fun atualizar(lista: List<ConjuntoResponse>) {
        // Esta função agora apenas atualiza a lista com o que a Activity filtrou.
        dados.clear()
        dados.addAll(lista)
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.set_card_title)
        val info: TextView = view.findViewById(R.id.set_card_info)
        // Adicionando os ícones
        val iconFavorite: ImageView = view.findViewById(R.id.icon_favorite)
        val iconDelete: ImageView = view.findViewById(R.id.icon_delete)
    }
}