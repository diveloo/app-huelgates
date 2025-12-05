package uva.smov.huelgates.ui.sesiones

import android.app.AlertDialog
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import uva.smov.huelgates.data.Template
import uva.smov.huelgates.databinding.ItemSesionBinding

class SesionesAdapter(
    private var templates: List<Template>,
    private val onEditClick: (Template) -> Unit,
    private val onActivateClick: (Template) -> Unit,
    private val onDeleteClick: (Template) -> Unit,
    private val onRankingClick: (String) -> Unit // Listener para el ranking
) : RecyclerView.Adapter<SesionesAdapter.SesionViewHolder>() {

    inner class SesionViewHolder(private val binding: ItemSesionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(template: Template) {
            binding.textNombreSesion.text = template.nombreSesion
            binding.textCodigoValor.text = template.codigoAcceso
            binding.textDuracion.text = "${template.tiempoLimiteMin} MIN"

            if (template.activa) {
                binding.btnActivar.text = "Desactivar"
                binding.btnActivar.setBackgroundColor(Color.parseColor("#D32F2F"))
                binding.textEstadoSesion.text = "● ACTIVA"
                binding.textEstadoSesion.setTextColor(Color.parseColor("#388E3C"))
                binding.textEstadoSesion.visibility = View.VISIBLE
            } else {
                binding.btnActivar.text = "Activar"
                binding.btnActivar.setBackgroundColor(Color.parseColor("#C1A467"))
                binding.textEstadoSesion.text = "● INACTIVA"
                binding.textEstadoSesion.setTextColor(Color.parseColor("#757575"))
                binding.textEstadoSesion.visibility = View.VISIBLE
            }

            itemView.setOnClickListener { onEditClick(template) }
            binding.btnActivar.setOnClickListener { onActivateClick(template) }

            binding.btnDeleteSesion.setOnClickListener {
                AlertDialog.Builder(itemView.context)
                    .setTitle("Eliminar Sesión")
                    .setMessage("¿Estás seguro de que quieres eliminar esta sesión y todos sus problemas?")
                    .setPositiveButton("Eliminar") { _, _ -> onDeleteClick(template) }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }

            // Listener del Trofeo
            binding.btnRankingSesion.setOnClickListener {
                onRankingClick(template.templateId)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SesionViewHolder {
        val binding = ItemSesionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SesionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SesionViewHolder, position: Int) {
        holder.bind(templates[position])
    }

    override fun getItemCount(): Int = templates.size

    fun updateTemplates(newTemplates: List<Template>) {
        templates = newTemplates
        notifyDataSetChanged()
    }
}
