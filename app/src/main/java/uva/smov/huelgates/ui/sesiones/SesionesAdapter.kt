package uva.smov.huelgates.ui.sesiones

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import uva.smov.huelgates.data.Template
import uva.smov.huelgates.databinding.ItemSesionBinding

class SesionesAdapter(
    private var templates: List<Template>,
    private val onEditClick: (Template) -> Unit,
    private val onActivateClick: (Template) -> Unit
) : RecyclerView.Adapter<SesionesAdapter.SesionViewHolder>() {

    /**
     * ViewHolder que contiene las vistas para cada item de la sesión.
     * Utiliza ViewBinding para acceder a las vistas de forma segura.
     */
    inner class SesionViewHolder(private val binding: ItemSesionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(template: Template) {
            binding.textNombreSesion.text = template.nombreSesion
            binding.textCodigoValor.text = template.codigoAcceso
            binding.textDuracion.text = "${template.tiempoLimiteMin} MIN"

            // Cambiar el texto del botón según el estado de la sesión
            if (template.activa) {
                binding.btnActivar.text = "Desactivar"
                // Aquí podrías cambiar también el color si quisieras
            } else {
                binding.btnActivar.text = "Activar"
            }

            // Asignar el listener de edición a toda la caja
            itemView.setOnClickListener {
                onEditClick(template)
            }

            // Asignar el listener de activación solo al botón
            binding.btnActivar.setOnClickListener {
                onActivateClick(template)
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

    /**
     * Actualiza la lista de templates en el adaptador y notifica al RecyclerView para que se redibuje.
     */
    fun updateTemplates(newTemplates: List<Template>) {
        templates = newTemplates
        notifyDataSetChanged() // Notifica al RecyclerView que los datos han cambiado
    }
}
