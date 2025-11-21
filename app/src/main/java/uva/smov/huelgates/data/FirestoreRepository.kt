package uva.smov.huelgates.data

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
