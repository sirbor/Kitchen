package com.example.kitchen.presentation.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kitchen.domain.model.Ingredient
import com.example.kitchen.domain.model.Vendor
import com.example.kitchen.domain.repository.VendorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.*

class VendorViewModel(private val repository: VendorRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _uiState = MutableStateFlow<ExploreUiState>(ExploreUiState.Loading)
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    val filteredVendors: StateFlow<List<Vendor>> = combine(_uiState, _searchQuery) { state, query ->
        if (state is ExploreUiState.Success) {
            if (query.isBlank()) {
                state.vendors
            } else {
                state.vendors.filter { vendor ->
                    vendor.name.contains(query, ignoreCase = true) ||
                    vendor.categories.any { it.contains(query, ignoreCase = true) }
                }
            }
        } else {
            emptyList()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedVendorItems = MutableStateFlow<List<Ingredient>>(emptyList())
    val selectedVendorItems: StateFlow<List<Ingredient>> = _selectedVendorItems.asStateFlow()

    init {
        loadVendors()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    private fun loadVendors() {
        viewModelScope.launch {
            repository.getVendors().collect { vendors ->
                _uiState.value = ExploreUiState.Success(vendors)
            }
        }
    }

    fun loadVendorItems(vendorId: String) {
        viewModelScope.launch {
            _selectedVendorItems.value = repository.getVendorItems(vendorId)
        }
    }
}

sealed class ExploreUiState {
    object Loading : ExploreUiState()
    data class Success(val vendors: List<Vendor>) : ExploreUiState()
    data class Error(val message: String) : ExploreUiState()
}
