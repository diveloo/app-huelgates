package uva.smov.huelgates.ui.sesiones

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import uva.smov.huelgates.R

// Modelo de datos simple
data class Sesion(
    val nombre: String,
    val duracion: String,
    val codigo: String,
    var activa: Boolean = false
)

class SesionesAdapter(private val listaSesiones: List<Sesion>) :
    RecyclerView.Adapter<SesionesAdapter.SesionViewHolder>() {

    class SesionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nombre: TextView = view.findViewById(R.id.text_nombre_sesion)
        val duracion: TextView = view.findViewById(R.id.text_duracion)
        val codigo: TextView = view.findViewById(R.id.text_codigo_valor)
        val btnActivar: Button = view.findViewById(R.id.btn_activar)
        val btnEditar: Button = view.findViewById(R.id.btn_editar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SesionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_sesion, parent, false)
        return SesionViewHolder(view)
    }

    override fun onBindViewHolder(holder: SesionViewHolder, position: Int) {
        val sesion = listaSesiones[position]
        holder.nombre.text = sesion.nombre
        holder.duracion.text = sesion.duracion
        holder.codigo.text = sesion.codigo

        // Lógica visual del botón Activar
        if (sesion.activa) {
            holder.btnActivar.text = "Desactivar"
            // Podrías cambiar el color aquí si quieres
        } else {
            holder.btnActivar.text = "Activar"
        }

        holder.btnActivar.setOnClickListener {
            // Aquí iría la lógica para activar la sesión
            sesion.activa = !sesion.activa
            notifyItemChanged(position)
        }
        holder.btnEditar.setOnClickListener { view ->
            // Usamos Navigation buscando el controlador desde la vista del botón
            androidx.navigation.Navigation.findNavController(view)
                .navigate(R.id.action_sesiones_to_detalle)

            // O si prefieres pasar datos (avanzado):
            // val action = SesionesFragmentDirections.actionSesionesToDetalle(sesion.nombre)
            // view.findNavController().navigate(action)

        }
    }
    override fun getItemCount() = listaSesiones.size
}
