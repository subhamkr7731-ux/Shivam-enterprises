package com.example.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ContactPhone
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BusinessConstants
import com.example.ui.components.BookingBottomSheet
import com.example.ui.components.BookingConfirmationDialog
import com.example.ui.screens.BookingsScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ScheduleScreen
import com.example.util.SolarActions

@Composable
fun SolarApp(
    viewModel: SolarViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeUpiBookingId by remember { mutableStateOf<Int?>(null) }
    var locationFetchForDraft by remember { mutableStateOf(true) }
    var pendingShareAfterLocation by remember { mutableStateOf(false) }

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
        if (granted) {
            viewModel.showMessage("Notifications enabled for reminders!")
        } else {
            viewModel.showMessage("Notification permission denied. Alerts won't ring.")
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.fetchLiveLocation(forDraft = locationFetchForDraft)
        } else {
            pendingShareAfterLocation = false
            viewModel.showMessage("Location permission needed to attach GPS pin.")
        }
    }

    val upiLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        val bookingId = activeUpiBookingId
        activeUpiBookingId = null
        if (bookingId != null) {
            val (status, msg) = SolarActions.parseUpiResponse(activityResult.data)
            viewModel.onUpiPaymentResult(bookingId, status, msg)
        }
    }

    fun requestGpsLocation(forDraft: Boolean, shareAfter: Boolean = false) {
        locationFetchForDraft = forDraft
        pendingShareAfterLocation = shareAfter
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            viewModel.fetchLiveLocation(forDraft = forDraft)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    // Automatically open WhatsApp share once GPS location resolves if requested
    LaunchedEffect(uiState.latestLocation, pendingShareAfterLocation, uiState.isFetchingLocation) {
        val loc = uiState.latestLocation
        if (pendingShareAfterLocation && !uiState.isFetchingLocation && loc != null) {
            pendingShareAfterLocation = false
            val msg = SolarActions.formatLocationOnlyMessage(
                location = loc,
                cityName = uiState.preferredCity.displayName,
                customerName = uiState.savedCustomerName,
                customerPhone = uiState.savedCustomerPhone,
                manualAddress = uiState.savedAddress
            )
            SolarActions.sendWhatsAppMessage(context, msg)
        }
    }

    // Launch real UPI payment Intent whenever queued by ViewModel
    LaunchedEffect(uiState.pendingUpiRequest) {
        val req = uiState.pendingUpiRequest ?: return@LaunchedEffect
        viewModel.consumePendingUpiRequest()
        val intent = SolarActions.buildUpiPaymentIntent(
            upiId = req.upiId,
            amountInr = req.amountInr,
            note = req.note,
            txnRef = req.referenceCode
        )
        if (SolarActions.hasUpiApp(context, intent)) {
            activeUpiBookingId = req.bookingId
            val chooser = Intent.createChooser(intent, "Pay ₹${req.amountInr} with UPI")
            runCatching {
                upiLauncher.launch(chooser)
            }.onFailure {
                activeUpiBookingId = null
                viewModel.onUpiPaymentLaunchedWithoutApp(req.bookingId)
            }
        } else {
            viewModel.onUpiPaymentLaunchedWithoutApp(req.bookingId)
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeSnackbar()
    }

    // Back press on secondary tabs returns to Home tab
    BackHandler(enabled = uiState.activeTab != SolarTab.HOME) {
        viewModel.selectTab(SolarTab.HOME)
    }

    if (uiState.isBookingSheetOpen) {
        BookingBottomSheet(
            draft = uiState.bookingDraft,
            merchantUpiId = uiState.merchantUpiId,
            isFetchingLocation = uiState.isFetchingLocation,
            locationError = uiState.locationError,
            onDraftChange = viewModel::updateDraft,
            onRequestLocation = { requestGpsLocation(forDraft = true, shareAfter = false) },
            onConfirmBooking = { viewModel.submitBooking(launchUpiIfOnline = true) },
            onDismiss = viewModel::closeBookingSheet
        )
    }

    val lastBooking = uiState.lastCreatedBooking
    if (uiState.showConfirmationDialog && lastBooking != null) {
        BookingConfirmationDialog(
            booking = lastBooking,
            onSendWhatsApp = {
                SolarActions.sendWhatsAppMessage(context, SolarActions.formatBookingMessage(lastBooking))
            },
            onShare = {
                SolarActions.shareText(context, SolarActions.formatBookingMessage(lastBooking))
            },
            onPayUpiNow = {
                viewModel.dismissConfirmationDialog()
                viewModel.requestUpiPayment(lastBooking)
            },
            onCallNow = {
                SolarActions.dialShivamEnterprises(context)
            },
            onDismiss = viewModel::dismissConfirmationDialog
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        SolarTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        SolarTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(targetState = uiState.activeTab, label = "tab_crossfade") { tab ->
                        when (tab) {
                            SolarTab.HOME -> HomeScreen(
                                uiState = uiState,
                                onSelectCity = viewModel::selectCity,
                                onBookPlan = { plan -> viewModel.openBookingSheet(plan) },
                                onOpenSchedule = { viewModel.selectTab(SolarTab.SCHEDULE) },
                                onCallClick = { SolarActions.dialShivamEnterprises(context) },
                                onWhatsAppClick = {
                                    val hello = "Hello ${BusinessConstants.ENTERPRISE_NAME}, I want to book Solar Safai in ${uiState.preferredCity.displayName}."
                                    SolarActions.sendWhatsAppMessage(context, hello)
                                },
                                onSendLocationClick = {
                                    val loc = uiState.latestLocation
                                    if (loc != null) {
                                        val msg = SolarActions.formatLocationOnlyMessage(
                                            location = loc,
                                            cityName = uiState.preferredCity.displayName,
                                            customerName = uiState.savedCustomerName,
                                            customerPhone = uiState.savedCustomerPhone,
                                            manualAddress = uiState.savedAddress
                                        )
                                        SolarActions.sendWhatsAppMessage(context, msg)
                                    } else {
                                        requestGpsLocation(forDraft = false, shareAfter = true)
                                    }
                                }
                            )

                            SolarTab.SCHEDULE -> ScheduleScreen(
                                uiState = uiState,
                                onQuickReminder = { days ->
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    viewModel.addQuickReminder(days)
                                },
                                onOpenAddDialog = viewModel::openReminderDialog,
                                onDismissAddDialog = viewModel::closeReminderDialog,
                                onCreateReminder = { title, plan, city, time, freq, notes ->
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    viewModel.createReminder(title, plan, city, time, freq, notes)
                                },
                                onToggleReminder = viewModel::toggleReminder,
                                onDeleteReminder = viewModel::deleteReminder,
                                onRequestNotificationPermission = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                },
                                hasNotificationPermission = hasNotificationPermission
                            )

                            SolarTab.BOOKINGS -> BookingsScreen(
                                uiState = uiState,
                                onSelectFilter = viewModel::setBookingFilter,
                                onBookNewClick = { viewModel.openBookingSheet() },
                                onPayUpiClick = viewModel::requestUpiPayment,
                                onSendWhatsAppClick = { booking ->
                                    SolarActions.sendWhatsAppMessage(context, SolarActions.formatBookingMessage(booking))
                                },
                                onOpenMapClick = { booking ->
                                    val lat = booking.latitude
                                    val lng = booking.longitude
                                    if (lat != null && lng != null) {
                                        SolarActions.openMapsLink(context, lat, lng)
                                    }
                                },
                                onMarkCompletedClick = viewModel::markBookingCompleted,
                                onDeleteBookingClick = viewModel::deleteBooking
                            )

                            SolarTab.CONTACT -> ContactScreen(
                                uiState = uiState,
                                onCallClick = { SolarActions.dialShivamEnterprises(context) },
                                onWhatsAppClick = {
                                    val hello = "Hello ${BusinessConstants.ENTERPRISE_NAME}, I need solar panel cleaning in ${uiState.preferredCity.displayName}."
                                    SolarActions.sendWhatsAppMessage(context, hello)
                                },
                                onSmsClick = {
                                    val sms = "Hello ${BusinessConstants.ENTERPRISE_NAME}, please call me for Solar Safai in ${uiState.preferredCity.displayName}."
                                    SolarActions.sendSmsToShivam(context, sms)
                                },
                                onFetchLocationClick = { requestGpsLocation(forDraft = false, shareAfter = false) },
                                onShareLocationClick = {
                                    val loc = uiState.latestLocation
                                    if (loc != null) {
                                        val msg = SolarActions.formatLocationOnlyMessage(
                                            location = loc,
                                            cityName = uiState.preferredCity.displayName,
                                            customerName = uiState.savedCustomerName,
                                            customerPhone = uiState.savedCustomerPhone,
                                            manualAddress = uiState.savedAddress
                                        )
                                        SolarActions.sendWhatsAppMessage(context, msg)
                                    } else {
                                        requestGpsLocation(forDraft = false, shareAfter = true)
                                    }
                                },
                                onSelectCity = viewModel::selectCity,
                                onSaveUpiId = viewModel::saveMerchantUpiId
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: SolarTab, selected: Boolean): ImageVector = when (tab) {
    SolarTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    SolarTab.SCHEDULE -> if (selected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
    SolarTab.BOOKINGS -> if (selected) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong
    SolarTab.CONTACT -> if (selected) Icons.Rounded.ContactPhone else Icons.Outlined.ContactPhone
}
