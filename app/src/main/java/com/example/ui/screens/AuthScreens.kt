package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.UserRole
import com.example.ui.components.InstitutionalScopeBanner
import com.example.ui.theme.StatusCancelledColor
import com.example.ui.theme.StatusCompletedColor
import com.example.ui.theme.StatusInProgressColor

@Composable
fun LoginScreen(
  isBusy: Boolean,
  loginError: String?,
  fieldErrors: Map<String, String>,
  onLogin: (String, String) -> Unit,
  onNavigateToRegister: () -> Unit,
  onDemoLogin: () -> Unit,
) {
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }

  Scaffold { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                  MaterialTheme.colorScheme.background,
                  MaterialTheme.colorScheme.background,
                )
            )
          )
          .padding(innerPadding),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 520.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Branded Institutional Visual Banner
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(148.dp)
              .clip(MaterialTheme.shapes.large),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_ufam_hero_banner),
            contentDescription = "Campus acadêmico UFAM/ICET",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier =
              Modifier.fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    colors =
                      listOf(
                        Color(0xFF062F1E).copy(alpha = 0.45f),
                        Color(0xFF062F1E).copy(alpha = 0.90f),
                      )
                  )
                )
                .padding(18.dp),
            contentAlignment = Alignment.BottomStart,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                modifier = Modifier.size(46.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer,
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = "Emblema E-Project UFAM",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(26.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = stringResource(R.string.app_name),
                  style = MaterialTheme.typography.headlineMedium,
                  color = Color.White,
                )
                Text(
                  text = stringResource(R.string.institutional_subtitle),
                  style = MaterialTheme.typography.labelMedium,
                  color = Color(0xFFC8F0DA),
                )
              }
            }
          }
        }

        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text("Acessar Conta", style = MaterialTheme.typography.headlineSmall)
              Text(
                text = "Gestão de projetos de pesquisa, extensão, tarefas e editais.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            OutlinedTextField(
              value = email,
              onValueChange = { email = it },
              label = { Text("E-mail institucional ou pessoal") },
              leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
              isError = fieldErrors.containsKey("email"),
              supportingText = fieldErrors["email"]?.let { { Text(it) } },
              singleLine = true,
              keyboardOptions =
                KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
              modifier = Modifier.fillMaxWidth().testTag("login_email_input"),
            )

            OutlinedTextField(
              value = password,
              onValueChange = { password = it },
              label = { Text("Senha") },
              leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
              trailingIcon = {
                IconButton(
                  onClick = { passwordVisible = !passwordVisible },
                  modifier = Modifier.testTag("login_password_visibility_toggle"),
                ) {
                  Icon(
                    imageVector =
                      if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription =
                      if (passwordVisible) "Ocultar senha" else "Mostrar senha",
                  )
                }
              },
              visualTransformation =
                if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
              isError = fieldErrors.containsKey("password"),
              supportingText = fieldErrors["password"]?.let { { Text(it) } },
              singleLine = true,
              keyboardOptions =
                KeyboardOptions(
                  keyboardType = KeyboardType.Password,
                  imeAction = ImeAction.Done,
                ),
              keyboardActions = KeyboardActions(onDone = { if (!isBusy) onLogin(email, password) }),
              modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
            )

            if (loginError != null) {
              Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = loginError,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  style = MaterialTheme.typography.bodySmall,
                  modifier = Modifier.padding(12.dp).testTag("login_error_text"),
                )
              }
            }

            Button(
              onClick = { onLogin(email, password) },
              enabled = !isBusy,
              modifier = Modifier.fillMaxWidth().height(50.dp).testTag("login_submit_button"),
            ) {
              if (isBusy) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  color = MaterialTheme.colorScheme.onPrimary,
                  strokeWidth = 2.dp,
                )
              } else {
                Text("Entrar no E-Project")
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              TextButton(
                onClick = onNavigateToRegister,
                modifier = Modifier.height(48.dp).testTag("go_to_register_button"),
              ) {
                Text("Criar nova conta")
              }
              OutlinedButton(
                onClick = onDemoLogin,
                enabled = !isBusy,
                modifier = Modifier.height(48.dp).testTag("demo_login_button"),
              ) {
                Text("Acesso Demo ICET")
              }
            }
          }
        }

        InstitutionalScopeBanner(text = stringResource(R.string.institutional_notice))
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegisterScreen(
  isBusy: Boolean,
  registerError: String?,
  fieldErrors: Map<String, String>,
  onRegister: (
    name: String,
    email: String,
    password: String,
    confirmPassword: String,
    cpf: String,
    cns: String,
    role: UserRole,
    department: String,
    acceptedTerms: Boolean,
    acceptedPrivacy: Boolean,
  ) -> Unit,
  onBackToLogin: () -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var confirmPassword by remember { mutableStateOf("") }
  var cpf by remember { mutableStateOf("") }
  var cns by remember { mutableStateOf("") }
  var department by remember { mutableStateOf("ICET — Engenharia de Software") }
  var selectedRole by remember { mutableStateOf(UserRole.ORIENTADOR) }
  var acceptedTerms by remember { mutableStateOf(false) }
  var acceptedPrivacy by remember { mutableStateOf(false) }
  var showTermsDialog by remember { mutableStateOf(false) }

  val passwordStrength =
    remember(password) {
      var score = 0
      if (password.length >= 8) score++
      if (password.any { it.isLetter() } && password.any { it.isDigit() }) score++
      if (password.length >= 11 && password.any { !it.isLetterOrDigit() || it.isUpperCase() }) score++
      score
    }

  if (showTermsDialog) {
    AlertDialog(
      onDismissRequest = { showTermsDialog = false },
      title = { Text("Termos de Uso e Privacidade") },
      text = {
        Text(
          "O E-Project armazena localmente seus dados de perfil acadêmico, projetos, tarefas e documentos no dispositivo (SQLite/Room) com derivação criptográfica PBKDF2 de senha. CPF e CNS, quando informados, são tratados como dados sensíveis protegidos e não são expostos em listas públicas. Este aplicativo apoia o acompanhamento interno e não substitui protocolos oficiais no E-campus ou SEI.",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        TextButton(onClick = { showTermsDialog = false }) { Text("Entendi") }
      },
    )
  }

  Scaffold { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 560.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onBackToLogin,
            modifier = Modifier.size(48.dp).testTag("register_back_button"),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar ao login")
          }
          Spacer(modifier = Modifier.width(6.dp))
          Column {
            Text("Cadastro de Usuário", style = MaterialTheme.typography.headlineMedium)
            Text(
              "Preencha os dados acadêmicos para acessar o E-Project",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Nome completo *") },
          leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
          isError = fieldErrors.containsKey("name"),
          supportingText = fieldErrors["name"]?.let { { Text(it) } },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("register_name_input"),
        )

        OutlinedTextField(
          value = email,
          onValueChange = { email = it },
          label = { Text("E-mail *") },
          leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
          isError = fieldErrors.containsKey("email"),
          supportingText = fieldErrors["email"]?.let { { Text(it) } },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
          modifier = Modifier.fillMaxWidth().testTag("register_email_input"),
        )

        OutlinedTextField(
          value = department,
          onValueChange = { department = it },
          label = { Text("Unidade / Laboratório") },
          leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("register_department_input"),
        )

        Text("Perfil institucional *", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          UserRole.entries.forEach { role ->
            FilterChip(
              selected = selectedRole == role,
              onClick = { selectedRole = role },
              label = { Text(role.shortLabel) },
              modifier = Modifier.testTag("role_chip_${role.name.lowercase()}"),
            )
          }
        }
        Text(
          text = selectedRole.description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedTextField(
            value = cpf,
            onValueChange = { input -> cpf = input.filter { it.isDigit() }.take(11) },
            label = { Text("CPF (opcional)") },
            placeholder = { Text("11 dígitos") },
            isError = fieldErrors.containsKey("cpf"),
            supportingText =
              (fieldErrors["cpf"] ?: "${cpf.length}/11 dígitos").let { txt -> { Text(txt) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f).testTag("register_cpf_input"),
          )
          OutlinedTextField(
            value = cns,
            onValueChange = { input -> cns = input.filter { it.isDigit() }.take(15) },
            label = { Text("CNS (opcional)") },
            placeholder = { Text("15 dígitos") },
            isError = fieldErrors.containsKey("cns"),
            supportingText =
              (fieldErrors["cns"] ?: "${cns.length}/15 dígitos").let { txt -> { Text(txt) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f).testTag("register_cns_input"),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Senha (mín. 8 caracteres, letras e números) *") },
            visualTransformation = PasswordVisualTransformation(),
            isError = fieldErrors.containsKey("password"),
            supportingText = fieldErrors["password"]?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("register_password_input"),
          )
          if (password.isNotEmpty()) {
            val (strengthLabel, strengthColor) =
              when (passwordStrength) {
                0, 1 -> "Senha fraca" to StatusCancelledColor
                2 -> "Senha adequada" to StatusInProgressColor
                else -> "Senha forte" to StatusCompletedColor
              }
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              LinearProgressIndicator(
                progress = { (passwordStrength / 3f).coerceIn(0.15f, 1f) },
                color = strengthColor,
                modifier = Modifier.weight(1f).height(6.dp),
              )
              Text(
                text = strengthLabel,
                style = MaterialTheme.typography.labelSmall,
                color = strengthColor,
              )
            }
          }
        }

        OutlinedTextField(
          value = confirmPassword,
          onValueChange = { confirmPassword = it },
          label = { Text("Confirmar senha *") },
          visualTransformation = PasswordVisualTransformation(),
          isError = fieldErrors.containsKey("confirmPassword"),
          supportingText = fieldErrors["confirmPassword"]?.let { { Text(it) } },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("register_confirm_password_input"),
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
              checked = acceptedTerms,
              onCheckedChange = { acceptedTerms = it },
              modifier = Modifier.testTag("register_terms_checkbox"),
            )
            Text("Aceito os Termos de Uso do E-Project *", style = MaterialTheme.typography.bodySmall)
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
              checked = acceptedPrivacy,
              onCheckedChange = { acceptedPrivacy = it },
              modifier = Modifier.testTag("register_privacy_checkbox"),
            )
            Text(
              "Aceito a Política de Privacidade (LGPD) *",
              style = MaterialTheme.typography.bodySmall,
            )
          }
          TextButton(onClick = { showTermsDialog = true }) {
            Text("Ler resumo dos Termos e Privacidade")
          }
          fieldErrors["terms"]?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
          }
        }

        if (registerError != null) {
          Text(
            text = registerError,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
          )
        }

        Button(
          onClick = {
            onRegister(
              name,
              email,
              password,
              confirmPassword,
              cpf,
              cns,
              selectedRole,
              department,
              acceptedTerms,
              acceptedPrivacy,
            )
          },
          enabled = !isBusy,
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("register_submit_button"),
        ) {
          if (isBusy) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              color = MaterialTheme.colorScheme.onPrimary,
              strokeWidth = 2.dp,
            )
          } else {
            Text("Concluir Cadastro", fontWeight = FontWeight.SemiBold)
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}
