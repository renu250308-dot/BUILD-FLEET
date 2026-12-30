package com.buildfleet.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.buildfleet.components.CustomerBottomBar
import com.buildfleet.components.OwnerBottomBar
import com.buildfleet.data.model.UserRole
import com.buildfleet.presentation.assistant.AiAssistantScreen
import com.buildfleet.presentation.assistant.AssistantViewModel
import com.buildfleet.presentation.authentication.AuthViewModel
import com.buildfleet.presentation.authentication.LoginScreen
import com.buildfleet.presentation.authentication.RegisterScreen
import com.buildfleet.presentation.booking.BookingFlowScreen
import com.buildfleet.presentation.booking.BookingViewModel
import com.buildfleet.presentation.booking.CustomerBookingsScreen
import com.buildfleet.presentation.customer.CustomerHomeScreen
import com.buildfleet.presentation.customer.CustomerHomeViewModel
import com.buildfleet.presentation.earnings.EarningsScreen
import com.buildfleet.presentation.earnings.EarningsViewModel
import com.buildfleet.presentation.equipment.EquipmentDetailsScreen
import com.buildfleet.presentation.equipment.EquipmentDetailsViewModel
import com.buildfleet.presentation.equipment.EquipmentViewModel
import com.buildfleet.presentation.equipment.ExploreEquipmentScreen
import com.buildfleet.presentation.fleet.AddVehicleScreen
import com.buildfleet.presentation.fleet.FleetManagementScreen
import com.buildfleet.presentation.fleet.FleetViewModel
import com.buildfleet.presentation.notifications.NotificationViewModel
import com.buildfleet.presentation.notifications.NotificationsScreen
import com.buildfleet.presentation.onboarding.RoleSelectionScreen
import com.buildfleet.presentation.onboarding.SplashScreen
import com.buildfleet.presentation.onboarding.WelcomeScreen
import com.buildfleet.presentation.owner.DemandPredictionScreen
import com.buildfleet.presentation.owner.OwnerDashboardScreen
import com.buildfleet.presentation.owner.OwnerDashboardViewModel
import com.buildfleet.presentation.owner.RentalProgressScreen
import com.buildfleet.presentation.owner.RentalProgressViewModel
import com.buildfleet.presentation.owner.RentalRequestViewModel
import com.buildfleet.presentation.owner.RentalRequestsScreen
import com.buildfleet.presentation.owner.SmartPricingScreen
import com.buildfleet.presentation.profile.ProfileScreen
import com.buildfleet.presentation.profile.ProfileViewModel
import com.buildfleet.theme.WarmOffWhite

@Composable
fun BuildFleetAppRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Shared ViewModels scoped to the Activity for smooth cross-tab state
    val authViewModel: AuthViewModel = hiltViewModel()
    val customerHomeViewModel: CustomerHomeViewModel = hiltViewModel()
    val equipmentViewModel: EquipmentViewModel = hiltViewModel()
    val bookingViewModel: BookingViewModel = hiltViewModel()
    val assistantViewModel: AssistantViewModel = hiltViewModel()
    val ownerDashboardViewModel: OwnerDashboardViewModel = hiltViewModel()
    val fleetViewModel: FleetViewModel = hiltViewModel()
    val rentalRequestViewModel: RentalRequestViewModel = hiltViewModel()
    val rentalProgressViewModel: RentalProgressViewModel = hiltViewModel()
    val earningsViewModel: EarningsViewModel = hiltViewModel()
    val notificationViewModel: NotificationViewModel = hiltViewModel()
    val profileViewModel: ProfileViewModel = hiltViewModel()

    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val ownerDashState by ownerDashboardViewModel.uiState.collectAsStateWithLifecycle()

    val customerTopLevel = setOf(
        Routes.CUSTOMER_HOME,
        Routes.EXPLORE_EQUIPMENT,
        Routes.CUSTOMER_BOOKINGS,
        Routes.PROFILE
    )
    val ownerTopLevel = setOf(
        Routes.OWNER_DASHBOARD,
        Routes.FLEET_MANAGEMENT,
        Routes.RENTAL_REQUESTS,
        Routes.OWNER_EARNINGS
    )

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val enterWorkspace: (UserRole) -> Unit = { role ->
        val dest = if (role == UserRole.CUSTOMER) Routes.CUSTOMER_HOME else Routes.OWNER_DASHBOARD
        navController.navigate(dest) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    Scaffold(
        containerColor = WarmOffWhite,
        bottomBar = {
            when {
                currentRoute == Routes.PROFILE && currentUser?.activeRole == UserRole.OWNER ->
                    OwnerBottomBar(currentRoute = currentRoute, newRequestCount = ownerDashState.newRequests, onNavigate = navigateTab)
                currentRoute in customerTopLevel ->
                    CustomerBottomBar(currentRoute = currentRoute, onNavigate = navigateTab)
                currentRoute in ownerTopLevel ->
                    OwnerBottomBar(currentRoute = currentRoute, newRequestCount = ownerDashState.newRequests, onNavigate = navigateTab)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(Routes.WELCOME) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.WELCOME) {
                WelcomeScreen(
                    onGetStarted = { navController.navigate(Routes.ROLE_SELECTION) },
                    onLogin = { navController.navigate(Routes.LOGIN) },
                    onCreateAccount = { navController.navigate(Routes.REGISTER) },
                    onDemoCustomer = {
                        authViewModel.loginDemoCustomer()
                        enterWorkspace(UserRole.CUSTOMER)
                    },
                    onDemoOwner = {
                        authViewModel.loginDemoOwner()
                        enterWorkspace(UserRole.OWNER)
                    }
                )
            }

            composable(Routes.ROLE_SELECTION) {
                val authState by authViewModel.uiState.collectAsStateWithLifecycle()
                RoleSelectionScreen(
                    selectedRole = authState.selectedRole,
                    onSelectRole = authViewModel::selectRole,
                    onContinue = { navController.navigate(Routes.LOGIN) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.LOGIN) {
                val authState by authViewModel.uiState.collectAsStateWithLifecycle()
                LoginScreen(
                    state = authState,
                    onRoleSelected = authViewModel::selectRole,
                    onIdentifierChange = authViewModel::updateLoginIdentifier,
                    onPasswordChange = authViewModel::updateLoginPassword,
                    onOtpChange = authViewModel::updateOtpCode,
                    onToggleOtpMode = authViewModel::toggleOtpMode,
                    onSendOtp = authViewModel::sendDemoOtp,
                    onForgotPassword = authViewModel::triggerForgotPassword,
                    onLoginClick = {
                        authViewModel.login()?.let(enterWorkspace)
                    },
                    onDemoCustomer = {
                        authViewModel.loginDemoCustomer()
                        enterWorkspace(UserRole.CUSTOMER)
                    },
                    onDemoOwner = {
                        authViewModel.loginDemoOwner()
                        enterWorkspace(UserRole.OWNER)
                    },
                    onGoToRegister = { navController.navigate(Routes.REGISTER) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.REGISTER) {
                val authState by authViewModel.uiState.collectAsStateWithLifecycle()
                RegisterScreen(
                    state = authState,
                    onRoleSelected = authViewModel::selectRole,
                    onNameChange = authViewModel::updateFullName,
                    onPhoneChange = authViewModel::updateRegPhone,
                    onEmailChange = authViewModel::updateRegEmail,
                    onPasswordChange = authViewModel::updateRegPassword,
                    onTermsToggle = authViewModel::toggleTerms,
                    onRegisterClick = {
                        authViewModel.register()?.let(enterWorkspace)
                    },
                    onGoToLogin = { navController.navigate(Routes.LOGIN) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.CUSTOMER_HOME) {
                val state by customerHomeViewModel.uiState.collectAsStateWithLifecycle()
                CustomerHomeScreen(
                    state = state,
                    categories = customerHomeViewModel.categories,
                    onLocationSelected = customerHomeViewModel::setLocation,
                    onSearchSubmit = { q ->
                        customerHomeViewModel.recordSearch(q)
                        equipmentViewModel.applySearchPreset(q)
                        navigateTab(Routes.EXPLORE_EQUIPMENT)
                    },
                    onCategoryClick = { cat ->
                        equipmentViewModel.applyCategoryPreset(cat)
                        navigateTab(Routes.EXPLORE_EQUIPMENT)
                    },
                    onEquipmentClick = { id -> navController.navigate(Routes.equipmentDetails(id)) },
                    onOpenExplore = { navigateTab(Routes.EXPLORE_EQUIPMENT) },
                    onOpenAiAssistant = { navController.navigate(Routes.AI_ASSISTANT) },
                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) }
                )
            }

            composable(Routes.EXPLORE_EQUIPMENT) {
                val state by equipmentViewModel.uiState.collectAsStateWithLifecycle()
                ExploreEquipmentScreen(
                    state = state,
                    onQueryChange = equipmentViewModel::updateQuery,
                    onCategorySelected = equipmentViewModel::selectCategory,
                    onLocationChange = equipmentViewModel::updateLocation,
                    onMaxBudgetChange = equipmentViewModel::updateMaxBudget,
                    onMaxDistanceChange = equipmentViewModel::updateMaxDistance,
                    onRentalDaysChange = equipmentViewModel::updateRentalDays,
                    onToggleOperatorOnly = equipmentViewModel::toggleOperatorOnly,
                    onToggleAvailableOnly = equipmentViewModel::toggleAvailableOnly,
                    onSortSelected = equipmentViewModel::selectSort,
                    onResetFilters = equipmentViewModel::resetFilters,
                    onEquipmentClick = { id -> navController.navigate(Routes.equipmentDetails(id)) },
                    onOpenAiAssistant = { navController.navigate(Routes.AI_ASSISTANT) }
                )
            }

            composable(
                route = Routes.EQUIPMENT_DETAILS,
                arguments = listOf(navArgument("equipmentId") { type = NavType.StringType })
            ) { entry ->
                val equipmentId = entry.arguments?.getString("equipmentId").orEmpty()
                val detailsViewModel: EquipmentDetailsViewModel = hiltViewModel()
                LaunchedEffect(equipmentId) { detailsViewModel.loadEquipment(equipmentId) }
                val state by detailsViewModel.uiState.collectAsStateWithLifecycle()
                EquipmentDetailsScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onBookClick = { id ->
                        bookingViewModel.startBookingFor(id)
                        navController.navigate(Routes.bookingFlow(id))
                    }
                )
            }

            composable(
                route = Routes.BOOKING_FLOW,
                arguments = listOf(navArgument("equipmentId") { type = NavType.StringType })
            ) { entry ->
                val equipmentId = entry.arguments?.getString("equipmentId").orEmpty()
                val flowState by bookingViewModel.flowState.collectAsStateWithLifecycle()
                LaunchedEffect(equipmentId) {
                    if (flowState.equipment?.id != equipmentId) {
                        bookingViewModel.startBookingFor(equipmentId)
                    }
                }
                BookingFlowScreen(
                    state = flowState,
                    onStartDateChange = bookingViewModel::updateStartDate,
                    onEndDateChange = bookingViewModel::updateEndDate,
                    onDaysChange = bookingViewModel::updateDays,
                    onAddressChange = bookingViewModel::updateAddress,
                    onOperatorToggle = bookingViewModel::toggleOperator,
                    onInstructionsChange = bookingViewModel::updateInstructions,
                    onPaymentMethodSelect = bookingViewModel::selectPaymentMethod,
                    onNextStep = bookingViewModel::nextStep,
                    onPrevStep = bookingViewModel::previousStep,
                    onConfirmPayment = bookingViewModel::confirmDemoPayment,
                    onViewBookings = {
                        navController.navigate(Routes.CUSTOMER_BOOKINGS) {
                            popUpTo(Routes.CUSTOMER_HOME)
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.AI_ASSISTANT) {
                val state by assistantViewModel.uiState.collectAsStateWithLifecycle()
                AiAssistantScreen(
                    state = state,
                    onPromptChange = assistantViewModel::updatePrompt,
                    onLocationChange = assistantViewModel::updateLocation,
                    onBudgetChange = assistantViewModel::updateBudget,
                    onDurationChange = assistantViewModel::updateDuration,
                    onOperatorToggle = assistantViewModel::toggleOperator,
                    onSuggestedPromptClick = assistantViewModel::applySuggestedPrompt,
                    onGenerate = assistantViewModel::generateRecommendation,
                    onEquipmentClick = { id -> navController.navigate(Routes.equipmentDetails(id)) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.CUSTOMER_BOOKINGS) {
                val bookings by bookingViewModel.bookings.collectAsStateWithLifecycle()
                CustomerBookingsScreen(
                    bookings = bookings,
                    onCancelBooking = bookingViewModel::cancelBooking,
                    onAdvanceTracking = bookingViewModel::advanceTracking,
                    onExploreClick = { navigateTab(Routes.EXPLORE_EQUIPMENT) }
                )
            }

            composable(Routes.OWNER_DASHBOARD) {
                OwnerDashboardScreen(
                    state = ownerDashState,
                    onAddVehicle = {
                        fleetViewModel.resetForm()
                        navController.navigate(Routes.ADD_VEHICLE)
                    },
                    onManageFleet = { navigateTab(Routes.FLEET_MANAGEMENT) },
                    onViewRequests = { navigateTab(Routes.RENTAL_REQUESTS) },
                    onOpenProgress = { navController.navigate(Routes.RENTAL_PROGRESS) },
                    onOpenEarnings = { navigateTab(Routes.OWNER_EARNINGS) },
                    onOpenSmartPricing = { navController.navigate(Routes.SMART_PRICING) },
                    onOpenDemandPrediction = { navController.navigate(Routes.DEMAND_PREDICTION) },
                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                    onOpenProfile = { navController.navigate(Routes.PROFILE) }
                )
            }

            composable(Routes.FLEET_MANAGEMENT) {
                val fleet by fleetViewModel.ownerFleet.collectAsStateWithLifecycle()
                FleetManagementScreen(
                    fleet = fleet,
                    onAddVehicle = {
                        fleetViewModel.resetForm()
                        navController.navigate(Routes.ADD_VEHICLE)
                    },
                    onEditVehicle = { id ->
                        fleetViewModel.loadForEdit(id)
                        navController.navigate(Routes.editVehicle(id))
                    },
                    onViewVehicle = { id -> navController.navigate(Routes.equipmentDetails(id)) },
                    onUpdateAvailability = fleetViewModel::updateAvailability,
                    onDeleteVehicle = fleetViewModel::deleteVehicle
                )
            }

            composable(Routes.ADD_VEHICLE) {
                val formState by fleetViewModel.formState.collectAsStateWithLifecycle()
                AddVehicleScreen(
                    state = formState,
                    onCategoryChange = fleetViewModel::updateCategory,
                    onBrandChange = fleetViewModel::updateBrand,
                    onModelChange = fleetViewModel::updateModel,
                    onNameChange = fleetViewModel::updateName,
                    onYearChange = fleetViewModel::updateYear,
                    onRegChange = fleetViewModel::updateRegNumber,
                    onLocationChange = fleetViewModel::updateLocation,
                    onWeightChange = fleetViewModel::updateOperatingWeight,
                    onCapacityChange = fleetViewModel::updateBucketCapacity,
                    onRateChange = fleetViewModel::updateDailyRate,
                    onOperatorToggle = fleetViewModel::toggleOperator,
                    onDescriptionChange = fleetViewModel::updateDescription,
                    onAddPhoto = fleetViewModel::addDemoPhoto,
                    onRemovePhoto = fleetViewModel::removePhotoAt,
                    onNext = fleetViewModel::nextFormStep,
                    onPrev = fleetViewModel::previousFormStep,
                    onPublish = fleetViewModel::publishVehicle,
                    onSaved = {
                        fleetViewModel.resetForm()
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.EDIT_VEHICLE,
                arguments = listOf(navArgument("equipmentId") { type = NavType.StringType })
            ) {
                val formState by fleetViewModel.formState.collectAsStateWithLifecycle()
                AddVehicleScreen(
                    state = formState,
                    onCategoryChange = fleetViewModel::updateCategory,
                    onBrandChange = fleetViewModel::updateBrand,
                    onModelChange = fleetViewModel::updateModel,
                    onNameChange = fleetViewModel::updateName,
                    onYearChange = fleetViewModel::updateYear,
                    onRegChange = fleetViewModel::updateRegNumber,
                    onLocationChange = fleetViewModel::updateLocation,
                    onWeightChange = fleetViewModel::updateOperatingWeight,
                    onCapacityChange = fleetViewModel::updateBucketCapacity,
                    onRateChange = fleetViewModel::updateDailyRate,
                    onOperatorToggle = fleetViewModel::toggleOperator,
                    onDescriptionChange = fleetViewModel::updateDescription,
                    onAddPhoto = fleetViewModel::addDemoPhoto,
                    onRemovePhoto = fleetViewModel::removePhotoAt,
                    onNext = fleetViewModel::nextFormStep,
                    onPrev = fleetViewModel::previousFormStep,
                    onPublish = fleetViewModel::publishVehicle,
                    onSaved = {
                        fleetViewModel.resetForm()
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.RENTAL_REQUESTS) {
                val state by rentalRequestViewModel.uiState.collectAsStateWithLifecycle()
                RentalRequestsScreen(
                    state = state,
                    onAccept = rentalRequestViewModel::accept,
                    onDecline = rentalRequestViewModel::decline,
                    onDismissFeedback = rentalRequestViewModel::clearFeedback
                )
            }

            composable(Routes.RENTAL_PROGRESS) {
                val jobs by rentalProgressViewModel.jobs.collectAsStateWithLifecycle()
                RentalProgressScreen(
                    jobs = jobs,
                    onStartWork = rentalProgressViewModel::startWork,
                    onLogProgress = rentalProgressViewModel::logHoursAndNote,
                    onCompleteShift = rentalProgressViewModel::completeShift,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.OWNER_EARNINGS) {
                val state by earningsViewModel.uiState.collectAsStateWithLifecycle()
                EarningsScreen(
                    state = state,
                    onFilterChange = earningsViewModel::setFilter
                )
            }

            composable(Routes.SMART_PRICING) {
                SmartPricingScreen(
                    recommendations = ownerDashState.smartPricingList,
                    onApplyRate = ownerDashboardViewModel::applySuggestedRate,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.DEMAND_PREDICTION) {
                DemandPredictionScreen(
                    forecast = ownerDashState.demandForecast,
                    onLocationChange = ownerDashboardViewModel::setForecastLocation,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.NOTIFICATIONS) {
                val state by notificationViewModel.uiState.collectAsStateWithLifecycle()
                NotificationsScreen(
                    state = state,
                    onNotificationClick = { notification ->
                        notificationViewModel.markRead(notification.id)
                        runCatching { navController.navigate(notification.targetRoute) }
                    },
                    onMarkAllRead = notificationViewModel::markAllRead,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.PROFILE) {
                val user by profileViewModel.user.collectAsStateWithLifecycle()
                ProfileScreen(
                    user = user,
                    backendModeLabel = profileViewModel.backendModeLabel,
                    onSwitchWorkspace = { role ->
                        profileViewModel.switchWorkspace(role)
                        enterWorkspace(role)
                    },
                    onUpdateProfile = profileViewModel::updateProfile,
                    onToggleNotifications = profileViewModel::toggleNotifications,
                    onAddSavedLocation = profileViewModel::addSavedLocation,
                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                    onLogout = {
                        profileViewModel.logout()
                        navController.navigate(Routes.WELCOME) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
