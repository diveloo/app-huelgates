package uva.smov.huelgates.ui.sesiones

import android.app.AlertDialog
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import uva.smov.huelgates.R
import uva.smov.huelgates.data.Template
import uva.smov.huelgates.databinding.ItemSesionBinding

class SesionesAdapter(
    private var templates: List<Template>,
    private val onEditClick: (Template) -> Unit,
    private val onActivateClick: (Template) -> Unit,
    private val onDeleteClick: (Template) -> Unit // Nuevo listener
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

            // Cambiar el texto y estilo visual según el estado de la sesión
            if (template.activa) {
                // Estado ACTIVADO
                binding.btnActivar.text = R.string.desactivar.toString()
                binding.btnActivar.setBackgroundColor(Color.parseColor("#D32F2F")) // Rojo oscuro para acción de detener/desactivar
                
                binding.textEstadoSesion.text = R.string.estado_activa.toString()
                binding.textEstadoSesion.setTextColor(Color.parseColor("#388E3C")) // Verde
                binding.textEstadoSesion.visibility = View.VISIBLE
            } else {
                // Estado DESACTIVADO
                binding.btnActivar.text = R.string.activar.toString()
                binding.btnActivar.setBackgroundColor(Color.parseColor("#C1A467")) // Dorado original para acción normal
                
                binding.textEstadoSesion.text = R.string.estado_inactiva.toString()
                binding.textEstadoSesion.setTextColor(Color.parseColor("#757575")) // Gris
                binding.textEstadoSesion.visibility = View.VISIBLE
            }

            // Asignar el listener de edición a toda la caja
            itemView.setOnClickListener {
                onEditClick(template)
            }

            // Asignar el listener de activación solo al botón
            binding.btnActivar.setOnClickListener {
                onActivateClick(template)
            }

            // Asignar el listener de eliminación al botón de la papelera
            binding.btnDeleteSesion.setOnClickListener {
                AlertDialog.Builder(itemView.context)
                    .setTitle(R.string.dialog_eliminar_sesion_titulo.toString())
                    .setMessage(R.string.dialog_eliminar_sesion_msg.toString())
                    .setPositiveButton(R.string.eliminar.toString()) { _, _ ->
                        onDeleteClick(template)
                    }
                    .setNegativeButton(R.string.cancelar.toString(), null)
                    .show()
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
        notifyDataSetChanged()
    }
}
