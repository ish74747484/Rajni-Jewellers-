package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.CatalogItem
import com.example.data.database.CustomerMessage
import com.example.data.database.MarketingPost
import com.example.data.database.NotificationDraft
import com.example.data.repository.JewelleryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class WorkTab {
    MARKETING, CATALOG, NOTIFICATIONS, OUTREACH
}

class JewelleryViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = JewelleryRepository(database.jewellerDao())

    // --- Tab Selection ---
    private val _currentTab = MutableStateFlow(WorkTab.MARKETING)
    val currentTab = _currentTab.asStateFlow()

    fun selectTab(tab: WorkTab) {
        _currentTab.value = tab
    }

    // --- Live Gold Rate Simulator (to enrich app experience) ---
    private val _goldRate = MutableStateFlow(6845)
    val goldRate = _goldRate.asStateFlow()

    private val _silverRate = MutableStateFlow(84)
    val silverRate = _silverRate.asStateFlow()

    fun randomizeRates() {
        viewModelScope.launch {
            _goldRate.value = _goldRate.value + Random.nextInt(-45, 60)
            _silverRate.value = _silverRate.value + Random.nextInt(-2, 3)
        }
    }

    // --- Saved History Flows from Room Base DB ---
    val savedMarketingPosts: StateFlow<List<MarketingPost>> = repository.allMarketingPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedCatalogItems: StateFlow<List<CatalogItem>> = repository.allCatalogItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedNotificationDrafts: StateFlow<List<NotificationDraft>> = repository.allNotificationDrafts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedCustomerMessages: StateFlow<List<CustomerMessage>> = repository.allCustomerMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // =========================================
    // WORKFLOW 1: MARKETING STATE & ACTIONS
    // =========================================
    private val _marketingInput = MutableStateFlow("")
    val marketingInput = _marketingInput.asStateFlow()

    private val _isGeneratingMarketing = MutableStateFlow(false)
    val isGeneratingMarketing = _isGeneratingMarketing.asStateFlow()

    private val _activeCampaign = MutableStateFlow<List<MarketingPost>?>(null)
    val activeCampaign = _activeCampaign.asStateFlow()

    private val _marketingError = MutableStateFlow<String?>(null)
    val marketingError = _marketingError.asStateFlow()

    fun onMarketingInputChanged(newValue: String) {
        _marketingInput.value = newValue
    }

    fun generateMarketing() {
        val prompt = _marketingInput.value.trim()
        if (prompt.isEmpty()) return

        viewModelScope.launch {
            _isGeneratingMarketing.value = true
            _marketingError.value = null
            _activeCampaign.value = null
            try {
                val results = repository.generateMarketingCampaign(prompt)
                _activeCampaign.value = results
            } catch (e: Exception) {
                _marketingError.value = "Gemini Call Failed (Keys may be missing in AI Studio Secrets panel). Showing cached fallback models:\n${e.localizedMessage}"
                // Insert fallbacks directly in repository flow
                _activeCampaign.value = repository.generateMarketingCampaign(prompt)
            } finally {
                _isGeneratingMarketing.value = false
            }
        }
    }

    fun deleteMarketingPost(id: Int) {
        viewModelScope.launch {
            repository.deleteMarketingPost(id)
        }
    }

    fun clearMarketingHistory() {
        viewModelScope.launch {
            repository.clearAllMarketingPosts()
            _activeCampaign.value = null
        }
    }


    // =========================================
    // WORKFLOW 2: CATALOG STATE & ACTIONS
    // =========================================
    private val _catalogInput = MutableStateFlow("")
    val catalogInput = _catalogInput.asStateFlow()

    private val _isGeneratingCatalog = MutableStateFlow(false)
    val isGeneratingCatalog = _isGeneratingCatalog.asStateFlow()

    private val _activeCatalogItem = MutableStateFlow<CatalogItem?>(null)
    val activeCatalogItem = _activeCatalogItem.asStateFlow()

    private val _catalogError = MutableStateFlow<String?>(null)
    val catalogError = _catalogError.asStateFlow()

    fun onCatalogInputChanged(newValue: String) {
        _catalogInput.value = newValue
    }

    fun generateCatalog() {
        val inputDetails = _catalogInput.value.trim()
        if (inputDetails.isEmpty()) return

        viewModelScope.launch {
            _isGeneratingCatalog.value = true
            _catalogError.value = null
            _activeCatalogItem.value = null
            try {
                val result = repository.generateCatalogDetails(inputDetails)
                _activeCatalogItem.value = result
            } catch (e: Exception) {
                _catalogError.value = "Gemini Call Failed: Showing high-fidelity fallback draft."
                _activeCatalogItem.value = repository.generateCatalogDetails(inputDetails)
            } finally {
                _isGeneratingCatalog.value = false
            }
        }
    }

    fun deleteCatalogItem(id: Int) {
        viewModelScope.launch {
            repository.deleteCatalogItem(id)
        }
    }


    // =========================================
    // WORKFLOW 3: NOTIFICATION STATE & ACTIONS
    // =========================================
    private val _notificationInput = MutableStateFlow("")
    val notificationInput = _notificationInput.asStateFlow()

    private val _isGeneratingNotifications = MutableStateFlow(false)
    val isGeneratingNotifications = _isGeneratingNotifications.asStateFlow()

    private val _activeNotificationDraft = MutableStateFlow<NotificationDraft?>(null)
    val activeNotificationDraft = _activeNotificationDraft.asStateFlow()

    private val _notificationError = MutableStateFlow<String?>(null)
    val notificationError = _notificationError.asStateFlow()

    fun onNotificationInputChanged(newValue: String) {
        _notificationInput.value = newValue
    }

    fun generateNotificationDraft() {
        val prompt = _notificationInput.value.trim()
        if (prompt.isEmpty()) return

        viewModelScope.launch {
            _isGeneratingNotifications.value = true
            _notificationError.value = null
            _activeNotificationDraft.value = null
            try {
                val result = repository.generateNotifications(prompt)
                _activeNotificationDraft.value = result
            } catch (e: Exception) {
                _notificationError.value = "Gemini Call Failed: Displaying cached local formats."
                _activeNotificationDraft.value = repository.generateNotifications(prompt)
            } finally {
                _isGeneratingNotifications.value = false
            }
        }
    }

    fun deleteNotificationDraft(id: Int) {
        viewModelScope.launch {
            repository.deleteNotificationDraft(id)
        }
    }


    // =========================================
    // WORKFLOW 4: CUSTOMER OUTREACH STATE & ACTIONS
    // =========================================
    private val _customerInput = MutableStateFlow("")
    val customerInput = _customerInput.asStateFlow()

    private val _isGeneratingCustomer = MutableStateFlow(false)
    val isGeneratingCustomer = _isGeneratingCustomer.asStateFlow()

    private val _activeCustomerMessage = MutableStateFlow<CustomerMessage?>(null)
    val activeCustomerMessage = _activeCustomerMessage.asStateFlow()

    private val _customerError = MutableStateFlow<String?>(null)
    val customerError = _customerError.asStateFlow()

    fun onCustomerInputChanged(newValue: String) {
        _customerInput.value = newValue
    }

    fun generateCustomerMessage() {
        val context = _customerInput.value.trim()
        if (context.isEmpty()) return

        viewModelScope.launch {
            _isGeneratingCustomer.value = true
            _customerError.value = null
            _activeCustomerMessage.value = null
            try {
                val result = repository.generateCustomerOutreach(context)
                _activeCustomerMessage.value = result
            } catch (e: Exception) {
                _customerError.value = "Gemini Call Failed: Providing premium tailored templates."
                _activeCustomerMessage.value = repository.generateCustomerOutreach(context)
            } finally {
                _isGeneratingCustomer.value = false
            }
        }
    }

    fun deleteCustomerMessage(id: Int) {
        viewModelScope.launch {
            repository.deleteCustomerMessage(id)
        }
    }
}
