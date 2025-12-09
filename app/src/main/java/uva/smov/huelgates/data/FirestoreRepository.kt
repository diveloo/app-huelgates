package uva.smov.huelgates.data

import android.util.Log
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.WriteBatch
import com.google.firebase.storage.FirebaseStorage

class FirestoreRepository {

    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    fun createGame(templateId: String, teamName: String, integrantes: List<String>, problems: List<Problem>,
                   onSuccess: (String) -> Unit, onFailure: (Exception) -> Unit) {

        val gameData = hashMapOf(
            "templateId" to templateId,
            "nombreEquipo" to teamName,
            "integrantes" to integrantes,
            "problems" to problems, // AÑADIDO
            "puntuacion" to 0.0,
            "pistasFormula" to 0,
            "pistasUbicacion" to 0,
            "tiempoEmpleadoSeg" to 0,
            "timestampInicio" to FieldValue.serverTimestamp()
        )

        db.collection("Game")
            .add(gameData)
            .addOnSuccessListener { documentReference ->
                // Éxito: Devolvemos el ID del nuevo documento
                onSuccess(documentReference.id)
            }
            .addOnFailureListener { e ->
                onFailure(e)
            }
    }

    fun isTeamNameUnique(templateId: String, teamName: String, onResult: (Boolean) -> Unit) {
        db.collection("Game")
            .whereEqualTo("templateId", templateId)
            .whereEqualTo("nombreEquipo", teamName)
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->
                onResult(documents.isEmpty)
            }
            .addOnFailureListener {
                onResult(false) // Asumir que no es único si hay un error
            }
    }

    fun deleteGame(gameId: String, onComplete: (Boolean, Exception?) -> Unit) {
        db.collection("Game").document(gameId)
            .delete()
            .addOnSuccessListener { onComplete(true, null) }
            .addOnFailureListener { e -> onComplete(false, e) }
    }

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

    fun getTemplatesForUser(creatorId: String, onUpdate: (List<Template>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration {
        return db.collection("Templates")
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

    fun updateTemplateDetails(templateId: String, nombre: String, tiempo: Int, codigo: String, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val updates = mapOf(
            "nombreSesion" to nombre,
            "tiempoLimiteMin" to tiempo,
            "codigoAcceso" to codigo
        )
        db.collection("Templates").document(templateId)
            .update(updates)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onFailure(e) }
    }

    fun isTemplateDataUnique(creatorId: String, templateId: String, nombre: String, codigo: String, onResult: (Boolean, Boolean) -> Unit) {
        val nameQuery = db.collection("Templates")
            .whereEqualTo("creadorId", creatorId)
            .whereEqualTo("nombreSesion", nombre)
            .whereNotEqualTo(FieldPath.documentId(), templateId)
            .limit(1)
            .get()

        val codeQuery = db.collection("Templates")
            .whereEqualTo("codigoAcceso", codigo)
            .whereNotEqualTo(FieldPath.documentId(), templateId)
            .limit(1)
            .get()

        nameQuery.addOnSuccessListener { nameDocs ->
            val isNameUnique = nameDocs.isEmpty
            codeQuery.addOnSuccessListener { codeDocs ->
                val isCodeUnique = codeDocs.isEmpty
                onResult(isNameUnique, isCodeUnique)
            }.addOnFailureListener {
                onResult(isNameUnique, false)
            }
        }.addOnFailureListener {
            onResult(false, false) // Si la primera consulta falla, no podemos validar nada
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
                    val problems = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Problem::class.java)?.copy(documentId = doc.id)
                    }
                    onUpdate(problems)
                }
            }
    }

    fun getProblemById(templateId: String, problemId: String, onSuccess: (Problem?) -> Unit, onError: (Exception) -> Unit) {
        db.collection("Templates").document(templateId)
            .collection("Problems").document(problemId)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val problem = document.toObject(Problem::class.java)?.copy(documentId = document.id)
                    onSuccess(problem)
                } else {
                    onSuccess(null) // No se encontró el documento
                }
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }

    fun updateProblem(templateId: String, documentId: String, updates: Map<String, Any?>, onComplete: (Boolean, Exception?) -> Unit) {
        db.collection("Templates").document(templateId)
            .collection("Problems").document(documentId)
            .update(updates)
            .addOnSuccessListener {
                onComplete(true, null)
            }
            .addOnFailureListener { e ->
                onComplete(false, e)
            }
    }

    fun createProblem(templateId: String, problem: Problem, onComplete: (Boolean, Exception?) -> Unit) {
        db.collection("Templates").document(templateId)
            .collection("Problems")
            .add(problem)
            .addOnSuccessListener {
                onComplete(true, null)
            }
            .addOnFailureListener { e ->
                onComplete(false, e)
            }
    }

    fun getProblemsForCategory(templateId: String, categoryOrder: Int, onResult: (List<Problem>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration {
        return db.collection("Templates").document(templateId)
            .collection("Problems")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val problems = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Problem::class.java)?.copy(documentId = doc.id)
                    }.filter { it.ordenInt == categoryOrder } // Filtra aquí
                    onResult(problems)
                }
            }
    }

    fun deleteProblem(templateId: String, documentId: String, onComplete: (Boolean, Exception?) -> Unit) {
        db.collection("Templates").document(templateId)
            .collection("Problems").document(documentId)
            .delete()
            .addOnSuccessListener { onComplete(true, null) }
            .addOnFailureListener { e -> onComplete(false, e) }
    }

    // Nueva función para borrar imagen de Storage
    fun deleteImage(imageUrl: String, onComplete: (Boolean, Exception?) -> Unit) {
        if (imageUrl.isEmpty()) {
            onComplete(true, null) // No hay nada que borrar
            return
        }

        val imageRef = try {
            storage.getReferenceFromUrl(imageUrl)
        } catch (e: IllegalArgumentException) {
            Log.e("FirestoreRepository", "URL de imagen no válida: $imageUrl")
            onComplete(false, e)
            return
        }

        imageRef.delete()
            .addOnSuccessListener { onComplete(true, null) }
            .addOnFailureListener { e -> onComplete(false, e) }
    }

    fun createTemplate(data: Map<String, Any>, onComplete: (Boolean, Exception?) -> Unit) {
        db.collection("Templates")
            .add(data)
            .addOnSuccessListener {
                onComplete(true, null)
            }
            .addOnFailureListener { e ->
                onComplete(false, e)
            }
    }

    fun deleteTemplate(templateId: String, onComplete: (Boolean, Exception?) -> Unit) {
        val templateRef = db.collection("Templates").document(templateId)
        val problemsRef = templateRef.collection("Problems")

        // 1. Borra todos los documentos de la subcolección 'Problems'
        problemsRef.get().addOnSuccessListener { snapshot ->
            val batch = db.batch()
            for (document in snapshot.documents) {
                batch.delete(document.reference)
            }

            // 2. Una vez que se han borrado los problemas, borra el template
            batch.commit().addOnSuccessListener {
                templateRef.delete()
                    .addOnSuccessListener { onComplete(true, null) }
                    .addOnFailureListener { e -> onComplete(false, e) }
            }.addOnFailureListener { e -> onComplete(false, e) }
        }.addOnFailureListener { e -> onComplete(false, e) }
    }

    fun isCodigoAccesoUnique(codigo: String, onResult: (Boolean) -> Unit) {
        db.collection("Templates")
            .whereEqualTo("codigoAcceso", codigo)
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->
                onResult(documents.isEmpty)
            }
            .addOnFailureListener {
                onResult(false) // Asumir que no es único si hay un error
            }
    }

    fun getAllProblemsForTemplateOnce(templateId: String, onResult: (List<Problem>) -> Unit, onError: (Exception) -> Unit) {
        db.collection("Templates").document(templateId)
            .collection("Problems")
            .get()
            .addOnSuccessListener { snapshot ->
                val problems = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Problem::class.java)?.copy(documentId = doc.id)
                }
                onResult(problems)
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }

    fun getLeaderboardForTemplate(templateId: String, onResult: (List<Game>) -> Unit, onError: (Exception) -> Unit) {
        db.collection("Game")
            .whereEqualTo("templateId", templateId)
            .orderBy("puntuacion", Query.Direction.DESCENDING) // Ordenar de mayor a menor
            .get()
            .addOnSuccessListener { snapshot ->
                // Mapeamos los documentos a nuestra data class 'Game'
                val games = snapshot.toObjects(Game::class.java)
                onResult(games)
            }
            .addOnFailureListener { exception ->
                onError(exception)
            }
    }

    /**
     * Actualiza la puntuación y/o un contador de pistas de forma atómica.
     * Es la función que se usará durante la partida para sumar y restar puntos.
     */
    fun updateScoreAndHintCount(gameId: String, scoreChange: Double, hintField: String? = null) {
        val gameRef = db.collection("Game").document(gameId)
        val updates = mutableMapOf<String, Any>()

        // FieldValue.increment es la forma segura de sumar/restar valores en Firestore.
        updates["puntuacion"] = FieldValue.increment(scoreChange)

        // Si se usó una pista, también incrementamos su contador.
        if (hintField != null) {
            updates[hintField] = FieldValue.increment(1)
        }

        gameRef.update(updates).addOnFailureListener { e ->
            Log.e("FirestoreRepo", "Error al actualizar puntuación para gameId: $gameId", e)
        }
    }

    /**
     * Guarda los datos finales cuando una partida termina con victoria.
     * Establece la puntuación y el tiempo final de forma explícita.
     */
    fun finalizeGameWin(gameId: String, finalScore: Double, timeInSeconds: Int) {
        val gameRef = db.collection("Game").document(gameId)
        val finalData = mapOf(
            "puntuacion" to finalScore,
            "tiempoEmpleadoSeg" to timeInSeconds
        )

        gameRef.update(finalData).addOnFailureListener { e ->
            Log.e("FirestoreRepo", "Error al finalizar la partida para gameId: $gameId", e)
        }
    }

    /**
     * Obtiene un juego específico por su ID.
     * Necesario para mostrar las estadísticas detalladas en el Game Over.
     */
    fun getGameById(gameId: String, onSuccess: (Game?) -> Unit, onFailure: (Exception) -> Unit) {
        db.collection("Game").document(gameId)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val game = document.toObject(Game::class.java)
                    onSuccess(game)
                } else {
                    onSuccess(null)
                }
            }
            .addOnFailureListener { e ->
                onFailure(e)
            }
    }
}
