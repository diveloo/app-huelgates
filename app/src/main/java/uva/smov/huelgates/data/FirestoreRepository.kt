package uva.smov.huelgates.data

import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class FirestoreRepository {

    private val db = FirebaseFirestore.getInstance()

    fun createUser(userId: String, nombreUsuario: String, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val user = hashMapOf(
            "userId" to userId,
            "nombreUsuario" to nombreUsuario
        )

        db.collection("Users").document(userId)
            .set(user)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onFailure(e) }
    }

    fun getTemplatesForUser(creatorId: String, onUpdate: (List<Template>) -> Unit, onError: (Exception) -> Unit) {
        db.collection("Templates")
            .whereEqualTo("creadorId", creatorId)
            .orderBy("fechaCreacion", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val templates = snapshot.toObjects(Template::class.java)
                    onUpdate(templates)
                }
            }
    }

    fun getTemplateById(templateId: String, onSuccess: (Template?) -> Unit, onError: (Exception) -> Unit) {
        db.collection("Templates").document(templateId)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val template = document.toObject(Template::class.java)
                    onSuccess(template)
                } else {
                    onSuccess(null) // No se encontró el documento
                }
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }

    fun updateTemplateDetails(templateId: String, tiempo: Int, codigo: String, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val updates = mapOf(
            "tiempoLimiteMin" to tiempo,
            "codigoAcceso" to codigo
        )
        db.collection("Templates").document(templateId)
            .update(updates)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onFailure(e) }
    }

    fun isAccessCodeUnique(codigo: String, currentTemplateId: String, onResult: (Boolean) -> Unit) {
        db.collection("Templates")
            .whereEqualTo("codigoAcceso", codigo)
            .get()
            .addOnSuccessListener { documents ->
                var isUnique = true // Assume unique until proven otherwise.
                for (doc in documents) {
                    if (doc.id != currentTemplateId) {
                        // Found another document with the same code. It's not unique.
                        isUnique = false
                        break // No need to check further.
                    }
                }
                onResult(isUnique)
            }
            .addOnFailureListener {
                onResult(false)
            }
    }


    fun toggleTemplateActivation(template: Template, onSuccess: (Boolean) -> Unit, onFailure: (Exception) -> Unit) {
        val docRef = db.collection("Templates").document(template.templateId)
        val newState = !template.activa

        docRef.update("activa", newState)
            .addOnSuccessListener {
                onSuccess(newState)
            }
            .addOnFailureListener { e ->
                onFailure(e)
            }
    }

    fun getProblemsForTemplate(templateId: String, onUpdate: (List<Problem>) -> Unit, onError: (Exception) -> Unit) {
        db.collection("Templates").document(templateId)
            .collection("Problems")
            .orderBy("orden", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val problems = snapshot.toObjects(Problem::class.java)
                    onUpdate(problems)
                }
            }
    }
}
