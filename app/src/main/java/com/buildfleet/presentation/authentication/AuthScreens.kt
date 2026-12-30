package com.buildfleet.presentation.authentication

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BfDemoBanner
import com.buildfleet.components.BfFilterChip
import com.buildfleet.components.BfPasswordField
import com.buildfleet.components.BfPrimaryButton
import com.buildfleet.components.BfSecondaryButton
import com.buildfleet.components.BfTextField
import com.buildfleet.components.BfTopBar
import com.buildfleet.data.model.UserRole
import com.buildfleet.theme.ConstructionYellow
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.ErrorRed
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite

@Composable
fun LoginScreen(
    state: AuthUiState,
    onRoleSelected: (UserRole) -> Unit,
    onIdentifierChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onOtpChange: (String) -> Unit,
    onToggleOtpMode: () -> Unit,
    onSendOtp: () -> Unit,
    onForgotPassword: () -> Unit,
    onLoginClick: () -> Unit,
    onDemoCustomer: () -> Unit,
    onDemoOwner: () -> Unit,
    onGoToRegister: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
    ) {
        BfTopBar(title = "Login", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(20.dp)
        ) {
            Text(
                "Welcome back",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = DeepCharcoal
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Sign in to access your BuildFleet bookings and equipment dashboard.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(Modifier.height(14.dp))
            BfDemoBanner("Demo auth enabled — Firebase Auth activates automatically once configured.")
            Spacer(Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BfFilterChip(
                    label = "Customer",
                    selected = state.selectedRole == UserRole.CUSTOMER,
                    onClick = { onRoleSelected(UserRole.CUSTOMER) }
                )
                BfFilterChip(
                    label = "Vehicle Owner",
                    selected = state.selectedRole == UserRole.OWNER,
                    onClick = { onRoleSelected(UserRole.OWNER) }
                )
            }
            Spacer(Modifier.height(16.dp))

            BfTextField(
                value = state.loginIdentifier,
                onValueChange = onIdentifierChange,
                label = "Mobile Number or Email",
                placeholder = "9840123456 or name@company.in",
                leadingIcon = Icons.Default.Phone,
                error = state.identifierError,
                keyboardType = KeyboardType.Email
            )
            Spacer(Modifier.height(14.dp))

            if (state.otpMode) {
                BfTextField(
                    value = state.otpCode,
                    onValueChange = onOtpChange,
                    label = "6-Digit OTP",
                    placeholder = "Enter OTP",
                    error = state.passwordError,
                    keyboardType = KeyboardType.Number
                )
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onSendOtp) {
                    Text(if (state.otpSent) "Resend Demo OTP" else "Send Demo OTP", color = DeepCharcoal, fontWeight = FontWeight.Bold)
                }
            } else {
                BfPasswordField(
                    value = state.loginPassword,
                    onValueChange = onPasswordChange,
                    error = state.passwordError
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onForgotPassword) {
                        Text("Forgot Password?", color = DeepCharcoal)
                    }
                }
            }

            if (state.infoMessage != null) {
                Text(
                    text = state.infoMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = DeepCharcoal,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }

            Spacer(Modifier.height(10.dp))
            BfPrimaryButton(
                text = if (state.otpMode) "Verify OTP & Login" else "Login",
                onClick = onLoginClick,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            BfSecondaryButton(
                text = if (state.otpMode) "Use Password Instead" else "Login with OTP",
                onClick = onToggleOtpMode,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(22.dp))
            Text(
                "Quick Demo Entry",
                style = MaterialTheme.typography.titleSmall,
                color = DeepCharcoal,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                BfSecondaryButton(
                    text = "Arjun (Customer)",
                    onClick = onDemoCustomer,
                    darkStyle = true,
                    modifier = Modifier.weight(1f)
                )
                BfSecondaryButton(
                    text = "Balaji (Owner)",
                    onClick = onDemoOwner,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("New to BuildFleet?", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                TextButton(onClick = onGoToRegister) {
                    Text("Create Account", color = DeepCharcoal, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun RegisterScreen(
    state: AuthUiState,
    onRoleSelected: (UserRole) -> Unit,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTermsToggle: (Boolean) -> Unit,
    onRegisterClick: () -> Unit,
    onGoToLogin: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
    ) {
        BfTopBar(title = "Create Account", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(20.dp)
        ) {
            Text(
                "Join BuildFleet",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = DeepCharcoal
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Create a customer or vehicle owner account in seconds.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BfFilterChip(
                    label = "Customer",
                    selected = state.selectedRole == UserRole.CUSTOMER,
                    onClick = { onRoleSelected(UserRole.CUSTOMER) }
                )
                BfFilterChip(
                    label = "Vehicle Owner",
                    selected = state.selectedRole == UserRole.OWNER,
                    onClick = { onRoleSelected(UserRole.OWNER) }
                )
            }
            Spacer(Modifier.height(16.dp))
            BfTextField(
                value = state.fullName,
                onValueChange = onNameChange,
                label = "Full Name",
                placeholder = "Arjun Mehta",
                leadingIcon = Icons.Default.Person,
                error = state.nameError
            )
            Spacer(Modifier.height(12.dp))
            BfTextField(
                value = state.regPhone,
                onValueChange = onPhoneChange,
                label = "Indian Mobile Number",
                placeholder = "9840123456",
                leadingIcon = Icons.Default.Phone,
                error = state.phoneError,
                keyboardType = KeyboardType.Phone
            )
            Spacer(Modifier.height(12.dp))
            BfTextField(
                value = state.regEmail,
                onValueChange = onEmailChange,
                label = "Email Address",
                placeholder = "name@company.in",
                leadingIcon = Icons.Default.Email,
                error = state.emailError,
                keyboardType = KeyboardType.Email
            )
            Spacer(Modifier.height(12.dp))
            BfPasswordField(
                value = state.regPassword,
                onValueChange = onPasswordChange,
                error = state.passwordError
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = state.acceptedTerms,
                    onCheckedChange = onTermsToggle,
                    colors = CheckboxDefaults.colors(
                        checkedColor = DeepCharcoal,
                        checkmarkColor = ConstructionYellow
                    )
                )
                Text(
                    "I accept BuildFleet Terms & Conditions and demo privacy policy.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            if (state.termsError != null) {
                Text(state.termsError, style = MaterialTheme.typography.bodySmall, color = ErrorRed)
            }
            Spacer(Modifier.height(18.dp))
            BfPrimaryButton(
                text = "Create Account",
                onClick = onRegisterClick,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Already have an account?", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                TextButton(onClick = onGoToLogin) {
                    Text("Login", color = DeepCharcoal, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
