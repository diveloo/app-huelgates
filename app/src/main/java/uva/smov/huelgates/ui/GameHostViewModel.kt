package uva.smov.huelgates.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class GameViewModel : ViewModel() {

    // Usamos un Set (conjunto) para guardar los IDs de los items (ej: "PALA", "LLAVE")
    // Usamos Set en vez de List para evitar duplicados
    private val _inventoryItems = MutableLiveData<Set<String>>(emptySet())
    val inventoryItems: LiveData<Set<String>> = _inventoryItems

    //Variable persistente de cofre del claustro desenterrado
    private val _isClaustroChestDugUp = MutableLiveData<Boolean>(false)

    private val _isPartituraPicked = MutableLiveData<Boolean>(false)
    private val _isPartituraPlaced = MutableLiveData<Boolean>(false)

    private val _isSotanoLightOn = MutableLiveData<Boolean>(false)

    private val _isArmarioQuizSolved = MutableLiveData<Boolean>(false)

    private val _isArmarioDerChainsBroken = MutableLiveData<Boolean>(false)

    private val _isClaustroPuzzleSolved = MutableLiveData<Boolean>(false)

    private val _isPianoPuzzleSolved = MutableLiveData<Boolean>(false)

    private val _isCandelabrosPuzzleSolved = MutableLiveData<Boolean>(false)

    private val _isSotanoPuzzleSolved = MutableLiveData<Boolean>(false)



    val isClaustroChestDugUp: LiveData<Boolean> = _isClaustroChestDugUp
    val isPartituraPicked: LiveData<Boolean> = _isPartituraPicked
    val isPartituraPlaced: LiveData<Boolean> = _isPartituraPlaced

    val isSotanoLightOn: LiveData<Boolean> = _isSotanoLightOn

    val isArmarioQuizSolved: LiveData<Boolean> = _isArmarioQuizSolved

    val isArmarioDerChainsBroken: LiveData<Boolean> = _isArmarioDerChainsBroken

    val isClaustroPuzzleSolved: LiveData<Boolean> = _isClaustroPuzzleSolved

    val isPianoPuzzleSolved: LiveData<Boolean> = _isPianoPuzzleSolved

    val isCandelabrosPuzzleSolved: LiveData<Boolean> = _isCandelabrosPuzzleSolved

    val isSotanoPuzzleSolved: LiveData<Boolean> = _isSotanoPuzzleSolved





    // Función para añadir un item al inventario
    fun addItem(itemId: String) {
        val currentItems = _inventoryItems.value.orEmpty().toMutableSet()
        if (currentItems.add(itemId)) {
            _inventoryItems.value = currentItems
        }
    }

    // Función para comprobar si tenemos un item
    fun hasItem(itemId: String): Boolean {
        return _inventoryItems.value?.contains(itemId) == true
    }

    fun setClaustroChestDugUp(isDug: Boolean) {
        _isClaustroChestDugUp.value = isDug
    }

    fun setPartituraPicked(picked: Boolean) {
        _isPartituraPicked.value = picked
    }

    fun setPartituraPlaced(placed: Boolean) {
        _isPartituraPlaced.value = placed
    }

    fun setSotanoLightOn(isOn: Boolean) {
        _isSotanoLightOn.value = isOn
    }

    fun setArmarioQuizSolved(solved: Boolean) {
        _isArmarioQuizSolved.value = solved
    }

    fun setArmarioDerChainsBroken(broken: Boolean) {
        _isArmarioDerChainsBroken.value = broken
    }

    fun setClaustroPuzzleSolved(solved: Boolean) {
        _isClaustroPuzzleSolved.value = solved
    }

    fun setPianoPuzzleSolved(solved: Boolean) {
        _isPianoPuzzleSolved.value = solved
    }

    fun setCandelabrosPuzzleSolved(solved: Boolean) {
        _isCandelabrosPuzzleSolved.value = solved
    }

    fun setSotanoPuzzleSolved(solved: Boolean) {
        _isSotanoPuzzleSolved.value = solved
    }
}
