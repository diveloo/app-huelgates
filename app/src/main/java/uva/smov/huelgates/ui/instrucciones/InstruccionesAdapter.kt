package uva.smov.huelgates.ui.instrucciones

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import uva.smov.huelgates.databinding.ItemInstruccionBinding

class InstruccionesAdapter(private val instrucciones: List<InstruccionItem>) : RecyclerView.Adapter<InstruccionesAdapter.InstruccionViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InstruccionViewHolder {
        val binding = ItemInstruccionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return InstruccionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: InstruccionViewHolder, position: Int) {
        holder.bind(instrucciones[position])
    }

    override fun getItemCount(): Int = instrucciones.size

    inner class InstruccionViewHolder(private val binding: ItemInstruccionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: InstruccionItem) {
            binding.imageInstruccion.setImageResource(item.imagen)
            binding.textTituloInstruccion.text = item.titulo
            binding.textDescripcionInstruccion.text = item.descripcion
        }
    }
}
