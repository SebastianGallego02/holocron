package com.sebas.holocron.ui.peliculas

import com.sebas.holocron.data.model.Pelicula

sealed interface PeliculasUiState {
    data object Loading : PeliculasUiState
    data class Success(val peliculas: List<Pelicula>) : PeliculasUiState   // ya ordenadas por el Repository
    data class Error(val mensaje: String) : PeliculasUiState
}
