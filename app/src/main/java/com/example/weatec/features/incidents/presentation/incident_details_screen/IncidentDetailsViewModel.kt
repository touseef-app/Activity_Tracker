package com.example.weatec.features.incidents.presentation.incident_details_screen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import com.example.weatec.features.incidents.data.Incident
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


//class IncidentDetailsViewModel @Inject constructor(
//    var incident:Incident
//) : ViewModel() {
//
//}

class IncidentDetailsViewModel(val incident : Incident) : ViewModel() {

}