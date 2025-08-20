package com.aycompro.controldemateriaprima

/* ============================================================
 *  IMPORTS
 * ============================================================ */
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.aycompro.controldemateriaprima.ui.WhiteCard
import com.aycompro.controldemateriaprima.ui.theme.AppTheme
import com.google.firebase.Timestamp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/* ============================================================
 *  MODELOS / ENUMS
 * ============================================================ */
enum class Location { ALMACEN, FABRICA, SEGUIMIENTO, TERMINADO, VENTA }

data class CatColor(
    val id: String,
    val name: String,
    val photoUrl: String?
)

/* ============================================================
 *  ACTIVITY
 * ============================================================ */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AppTheme { App() } }
    }
}

/* ============================================================
 *  APP ROOT
 * ============================================================ */
@Composable
fun App() {
    val auth = Firebase.auth
    var user by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = com.google.firebase.auth.FirebaseAuth.AuthStateListener { fa ->
            user = fa.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    if (user == null) LoginScreen() else RoleGate()
}

/* ============================================================
 *  TOP BAR
 * ============================================================ */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppTopBar(
    title: String,
    onLogout: (() -> Unit)?
) {
    CenterAlignedTopAppBar(
        navigationIcon = {
            Row(Modifier.padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.aycompro_logo),
                    contentDescription = "AYCOMPRO",
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        actions = {
            IconButton(onClick = { onLogout?.invoke() }) {
                Icon(Icons.Outlined.Logout, contentDescription = "Salir")
            }
        }
    )
}

/* ============================================================
 *  LOGIN
 * ============================================================ */
@Composable
fun LoginScreen() {
    val cs = MaterialTheme.colorScheme

    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F9FF)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .widthIn(max = 420.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(id = R.drawable.aycompro_logo),
                    contentDescription = "Logo",
                    modifier = Modifier.size(110.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "AYCOMPRO",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(20.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF377DFF).copy(alpha = 0.20f))
                        .blur(30.dp)
                        .zIndex(-1f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(y = 12.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFF377DFF).copy(alpha = 0.15f))
                        .blur(40.dp)
                        .zIndex(-1f)
                )

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(20.dp)) {

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            singleLine = true,
                            label = { Text("Correo") },
                            leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = pass,
                            onValueChange = { pass = it },
                            singleLine = true,
                            label = { Text("Contraseña") },
                            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                TextButton(onClick = { showPass = !showPass }) {
                                    Text(if (showPass) "Ocultar" else "Mostrar")
                                }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = rememberMe,
                                onCheckedChange = { rememberMe = it }
                            )
                            Text("Recordarme")
                        }

                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = {
                                loading = true
                                Firebase.auth.signInWithEmailAndPassword(email.trim(), pass)
                                    .addOnSuccessListener { msg = null }
                                    .addOnFailureListener { msg = it.message }
                                    .addOnCompleteListener { loading = false }
                            },
                            enabled = !loading && email.isNotBlank() && pass.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = cs.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        ) {
                            Text(if (loading) "Entrando..." else "Entrar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            msg?.let { Text(it, color = cs.error) }
        }
    }
}

/* ============================================================
 *  ROLE GATE
 * ============================================================ */
@Composable
fun RoleGate() {
    val db = remember { Firebase.firestore }
    val uid = Firebase.auth.currentUser!!.uid
    var role by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    DisposableEffect(uid) {
        val reg = db.collection("users").document(uid)
            .addSnapshotListener { snap, err ->
                if (err != null) { error = err.message; return@addSnapshotListener }
                role = snap?.getString("role")
            }
        onDispose { reg.remove() }
    }

    when {
        error != null -> LoadingBox("Error cargando rol: $error")
        role == null  -> LoadingBox("Cargando rol…")
        role == "admin" -> AdminHome()
        role == "operator" -> OperatorHome()
        else -> LoadingBox("Rol no asignado en Firestore")
    }
}

@Composable
private fun LoadingBox(text: String) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(text)
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { Firebase.auth.signOut() }) { Text("Salir") }
    }
}

/* ============================================================
 *  SCAFFOLDS
 * ============================================================ */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffoldOperator(
    title: String,
    onLogout: (() -> Unit)? = null,
    startTab: Int = 0,
    page0: @Composable () -> Unit,
    page1: @Composable () -> Unit,
) {
    var tab by remember { mutableStateOf(startTab) }
    Scaffold(
        topBar = { AppTopBar(title = title, onLogout = onLogout) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Outlined.Home, null) },
                    label = { Text("Inicio") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Outlined.Person, null) },
                    label = { Text("Perfil") }
                )
            }
        }
    ) { inner ->
        Box(Modifier.padding(inner)) { if (tab == 0) page0() else page1() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffoldAdmin(
    title: String,
    onLogout: (() -> Unit)? = null,
    startTab: Int = 0,
    page0: @Composable () -> Unit,
    page1: @Composable () -> Unit,
    page2: @Composable () -> Unit,
) {
    var tab by remember { mutableStateOf(startTab) }
    Scaffold(
        topBar = { AppTopBar(title = title, onLogout = onLogout) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Outlined.Home, null) },
                    label = { Text("Inicio") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Outlined.PersonAdd, null) },
                    label = { Text("Usuarios") }
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Icon(Icons.Outlined.Person, null) },
                    label = { Text("Perfil") }
                )
            }
        }
    ) { inner ->
        Box(Modifier.padding(inner)) {
            when (tab) { 0 -> page0(); 1 -> page1(); 2 -> page2() }
        }
    }
}

/* ============================================================
 *  HOME SCREENS
 * ============================================================ */
@Composable
fun AdminHome() {
    AppScaffoldAdmin(
        title = "Administrador",
        onLogout = { Firebase.auth.signOut() },
        startTab = 0,
        page0 = { StartRouter(isOperator = false) },
        page1 = { UsersManagementScreen() },
        page2 = { ProfileScreen(isOperator = false) }
    )
}

@Composable
fun OperatorHome() {
    AppScaffoldOperator(
        title = "Operador",
        onLogout = { Firebase.auth.signOut() },
        startTab = 0,
        page0 = { StartRouter(isOperator = true) },
        page1 = { ProfileScreen(isOperator = true) }
    )
}

/* ============================================================
 *  COLORES (ADMIN)
 * ============================================================ */
@Composable
fun ManageColorsCard() {
    val db = remember { Firebase.firestore }
    val storage = Firebase.storage

    var colorId by remember { mutableStateOf("") }
    var colorName by remember { mutableStateOf("") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var msg by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    // catálogo en vivo
    val colors = remember { mutableStateListOf<CatColor>() }
    DisposableEffect(Unit) {
        val reg = db.collection("colors")
            .addSnapshotListener { snap, _ ->
                val list = snap?.documents?.map { d ->
                    CatColor(
                        id = d.id,
                        name = d.getString("name") ?: d.id,
                        photoUrl = d.getString("photoUrl")
                    )
                }?.sortedBy { it.id } ?: emptyList()
                colors.clear(); colors.addAll(list)
            }
        onDispose { reg.remove() }
    }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> pickedUri = uri }

    Column {
        Text("Colores", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = colorId,
            onValueChange = { colorId = it.lowercase().trim().replace(" ", "_") },
            label = { Text("ID (minúsculas, sin espacios)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = colorName,
            onValueChange = { colorName = it.trim() },
            label = { Text("Nombre a mostrar") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }) { Text(if (pickedUri != null) "Cambiar foto base" else "Elegir foto base") }
            Text("Foto base del color", style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(8.dp))

        Button(
            enabled = !saving,
            onClick = {
                val cleanId = colorId
                if (cleanId.isBlank() || colorName.isBlank()) { msg = "Completa ID y Nombre"; return@Button }
                if (pickedUri == null) { msg = "Elige una foto base"; return@Button }

                saving = true
                msg = "Subiendo foto…"

                val ref = storage.reference.child("colors/$cleanId.jpg")
                ref.putFile(pickedUri!!)
                    .addOnSuccessListener {
                        ref.downloadUrl
                            .addOnSuccessListener { url ->
                                db.collection("colors").document(cleanId).set(
                                    mapOf("name" to colorName, "photoUrl" to url.toString()),
                                    SetOptions.merge()
                                ).addOnSuccessListener {
                                    msg = "Color guardado"
                                }.addOnFailureListener { e -> msg = "Error guardando en Firestore: ${e.message}" }
                                    .addOnCompleteListener { saving = false }
                            }
                            .addOnFailureListener { e -> { saving = false; msg = "Error obteniendo URL: ${e.message}" } }
                    }
                    .addOnFailureListener { e -> { saving = false; msg = "Error subiendo foto: ${e.message}" } }
            }
        ) { Text(if (saving) "Guardando..." else "Guardar color") }

        msg?.let { Spacer(Modifier.height(8.dp)); Text(it) }

        // --- catálogo ya existente ---
        Spacer(Modifier.height(16.dp))
        Divider()
        Spacer(Modifier.height(8.dp))
        Text("Colores registrados (${colors.size})", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 320.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(colors) { c -> ColorCatalogRow(c) }
        }
    }
}

@Composable
private fun ColorCatalogRow(color: CatColor) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        AsyncImage(
            model = color.photoUrl,
            contentDescription = "Foto ${color.id}",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(10.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(color.id.uppercase(), fontWeight = FontWeight.SemiBold)
            Text(color.name, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/* ============================================================
 *  HISTORIAL GLOBAL (ADMIN)
 * ============================================================ */
@Composable
fun GlobalHistoryCard() {
    val db = remember { Firebase.firestore }
    var selectedTab by remember { mutableStateOf("ENTRADAS") }
    var history by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }

    fun listen(kind: String) {
        val entradasTo = listOf("ENTRADA", "ALMACEN", "FABRICA", "SEGUIMIENTO", "TERMINADO")
        val salidasTo  = listOf("FABRICA", "SEGUIMIENTO", "TERMINADO")
        val ventasTo   = listOf("VENTA")

        val q = when (kind) {
            "ENTRADAS" -> db.collection("movements").whereIn("to", entradasTo)
            "SALIDAS"  -> db.collection("movements").whereIn("to", salidasTo)
            "VENTAS"   -> db.collection("movements").whereIn("to", ventasTo)
            else       -> db.collection("movements")
        }

        q.orderBy("createdAt", Query.Direction.DESCENDING).limit(50)
            .addSnapshotListener { snap, _ ->
                history = snap?.documents?.map { it.data ?: emptyMap() } ?: emptyList()
            }
    }

    LaunchedEffect(selectedTab) { listen(selectedTab) }

    Column {
        Text("Historial Global", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { selectedTab = "ENTRADAS" }) { Text("Entradas") }
            OutlinedButton(onClick = { selectedTab = "SALIDAS" }) { Text("Salidas") }
            OutlinedButton(onClick = { selectedTab = "VENTAS" })  { Text("Ventas") }
        }
        Spacer(Modifier.height(8.dp))
        val fmt = remember { SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()) }
        history.forEach { m ->
            val color = (m["colorId"] as? String) ?: "?"
            val from = (m["from"] as? String) ?: "ENTRADA"
            val to = (m["to"] as? String) ?: "?"
            val qty = (m["qty"] as? Number)?.toInt() ?: 0
            val ts = (m["createdAt"] as? Timestamp)?.toDate()
            val hora = ts?.let { fmt.format(it) } ?: "--"
            val photoMov = (m["photoUrl"] as? String).orEmpty()
            Text("• [$hora] $color: $from → $to : $qty")
            if (photoMov.isNotBlank()) Text("   Foto producto: $photoMov")
        }
    }
}

/* ============================================================
 *  VENTAS — SEMANA (por color)
 * ============================================================ */
@Composable
fun WeeklyChartCard() {
    val db = remember { Firebase.firestore }
    var totals by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }

    DisposableEffect(Unit) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
        }
        val start = cal.time
        val reg = db.collection("movements")
            .whereEqualTo("to", "VENTA")
            .whereGreaterThanOrEqualTo("createdAt", start)
            .addSnapshotListener { snap, _ ->
                val map = mutableMapOf<String, Int>()
                snap?.documents?.forEach { d ->
                    val color = d.getString("colorId") ?: return@forEach
                    val q = d.getLong("qty")?.toInt() ?: 0
                    map[color] = (map[color] ?: 0) + q
                }
                totals = map.toList().sortedByDescending { it.second }.toMap()
            }
        onDispose { reg.remove() }
    }

    Column {
        Text("Ventas — Semana (por color)", style = MaterialTheme.typography.titleMedium)
        totals.forEach { (color, q) -> Text("$color: $q") }
    }
}

/* ============================================================
 *  GESTIÓN DE USUARIOS (ADMIN)
 * ============================================================ */
@Composable
fun UsersManagementScreen() {
    val db = remember { Firebase.firestore }

    var email by remember { mutableStateOf("") }
    var uid by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var sex by remember { mutableStateOf("Otro") }
    var role by remember { mutableStateOf("operator") }
    var hours by remember { mutableStateOf("8") }
    var msg by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Gestión de usuarios", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = email, onValueChange = { email = it.trim() },
            label = { Text("Correo del usuario") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (email.isBlank()) { msg = "Escribe un correo"; return@Button }
                db.collection("users").whereEqualTo("email", email).limit(1).get()
                    .addOnSuccessListener { q ->
                        val d = q.documents.firstOrNull()
                        if (d != null) {
                            uid = d.id
                            name = d.getString("displayName").orEmpty()
                            sex = d.getString("sex") ?: "Otro"
                            role = d.getString("role") ?: "operator"
                            hours = (d.getLong("dailyHours") ?: 8L).toString()
                            msg = "Usuario cargado"
                        } else {
                            uid = null
                            name = ""; sex = "Otro"; role = "operator"; hours = "8"
                            msg = "No existe, puedes crearlo"
                        }
                    }
                    .addOnFailureListener { e -> msg = e.message }
            }) { Text("Buscar") }

            OutlinedButton(onClick = {
                uid = null; name = ""; sex = "Otro"; role = "operator"; hours = "8"; msg = null
            }) { Text("Nuevo") }
        }

        Spacer(Modifier.height(16.dp))

        LabeledField("Nombre") {
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(8.dp))

        LabeledField("Sexo") {
            var open by remember { mutableStateOf(false) }
            OutlinedButton(onClick = { open = true }) { Text(sex) }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                listOf("M", "F", "Otro").forEach { s ->
                    DropdownMenuItem(text = { Text(s) }, onClick = { sex = s; open = false })
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        LabeledField("Rol") {
            var open by remember { mutableStateOf(false) }
            OutlinedButton(onClick = { open = true }) { Text(role.uppercase()) }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                listOf("operator", "admin").forEach { r ->
                    DropdownMenuItem(text = { Text(r.uppercase()) }, onClick = { role = r; open = false })
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        LabeledField("Horas diarias") {
            OutlinedTextField(
                value = hours,
                onValueChange = { if (it.all { ch -> ch.isDigit() }) hours = it },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(12.dp))
        Button(
            enabled = !saving,
            onClick = {
                if (email.isBlank()) { msg = "Correo requerido"; return@Button }
                saving = true
                val h = hours.toIntOrNull() ?: 8
                val docRef = if (uid != null) db.collection("users").document(uid!!)
                else db.collection("users").document()
                docRef.set(
                    mapOf(
                        "email" to email,
                        "displayName" to name,
                        "sex" to sex,
                        "role" to role,
                        "dailyHours" to h
                    ),
                    SetOptions.merge()
                ).addOnSuccessListener {
                    msg = if (uid == null) "Usuario creado/actualizado en Firestore" else "Usuario actualizado"
                    uid = docRef.id
                }.addOnFailureListener { e ->
                    msg = "Error: ${e.message}"
                }.addOnCompleteListener { saving = false }
            }
        ) { Text(if (saving) "Guardando..." else "Guardar") }

        msg?.let { Spacer(Modifier.height(8.dp)); Text(it) }
    }
}

/* ============================================================
 *  PERFIL
 * ============================================================ */
@Composable
fun ProfileScreen(isOperator: Boolean) {
    val db = remember { Firebase.firestore }
    val user = Firebase.auth.currentUser ?: return
    val uid = user.uid
    val email = user.email.orEmpty()

    var name by remember { mutableStateOf("") }
    var sex by remember { mutableStateOf("Otro") }
    var hours by remember { mutableStateOf("8") }
    var role by remember { mutableStateOf("operator") }
    var saving by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }

    DisposableEffect(uid) {
        val reg = db.collection("users").document(uid).addSnapshotListener { d, _ ->
            if (d != null && d.exists()) {
                name = d.getString("displayName").orEmpty()
                sex = d.getString("sex") ?: "Otro"
                role = d.getString("role") ?: "operator"
                hours = (d.getLong("dailyHours") ?: 8L).toString()
            }
        }
        onDispose { reg.remove() }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(if (role == "admin") "Administrador" else "Operador",
            style = MaterialTheme.typography.titleLarge)

        Spacer(Modifier.height(12.dp))

        LabeledField(label = "Nombre") {
            OutlinedTextField(value = name, onValueChange = { name = it }, modifier = Modifier.fillMaxWidth())
        }

        Spacer(Modifier.height(8.dp))

        LabeledField(label = "Sexo") {
            var open by remember { mutableStateOf(false) }
            OutlinedButton(onClick = { open = true }) { Text(sex) }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                listOf("M", "F", "Otro").forEach { s ->
                    DropdownMenuItem(text = { Text(s) }, onClick = { sex = s; open = false })
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        LabeledValue("Correo", email)
        LabeledValue("Rol", role.uppercase())

        Spacer(Modifier.height(8.dp))
        LabeledField(label = "Horas diarias") {
            OutlinedTextField(
                value = hours,
                onValueChange = { if (it.all { ch -> ch.isDigit() }) hours = it },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isOperator
            )
        }

        Spacer(Modifier.height(12.dp))
        Button(
            enabled = !saving,
            onClick = {
                saving = true
                val h = hours.toIntOrNull() ?: 8
                db.collection("users").document(uid).set(
                    mapOf(
                        "displayName" to name,
                        "sex" to sex,
                        "dailyHours" to h,
                        "email" to email,
                        "role" to role
                    ),
                    SetOptions.merge()
                ).addOnSuccessListener { msg = "Perfil actualizado" }
                    .addOnFailureListener { e -> msg = "Error: ${e.message}" }
                    .addOnCompleteListener { saving = false }
            }
        ) { Text(if (saving) "Guardando..." else "Guardar cambios") }

        msg?.let { Spacer(Modifier.height(8.dp)); Text(it) }
    }
}

@Composable private fun LabeledField(label: String, content: @Composable () -> Unit) {
    Column { Text("$label:", style = MaterialTheme.typography.labelMedium); Spacer(Modifier.height(4.dp)); content() }
}
@Composable private fun LabeledValue(label: String, value: String) {
    Column { Text("$label:", style = MaterialTheme.typography.labelMedium); Spacer(Modifier.height(2.dp)); Text(value) }
}

/* ============================================================
 *  PLACEHOLDER SEGUIMIENTO (si lo necesitas)
 * ============================================================ */
@Composable
fun ModelTrackingScreen() {
    Column(Modifier.padding(16.dp)) {
        Text("Seguimiento de modelos", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text("Aquí pondremos el control por modelo (lote, cliente, foto, cantidades, etc.).")
    }
}

/* ============================================================
 *  MOVIMIENTOS + FOTO
 * ============================================================ */
@Composable
fun HomeScreen(
    restrictOperatorMoves: Boolean,
    enforceSegToTerPhoto: Boolean
) {
    val db = remember { Firebase.firestore }
    val storage = Firebase.storage
    val auth = Firebase.auth

    var msg by remember { mutableStateOf<String?>(null) }

    val allLocations = Location.values().toList()
    var from by remember { mutableStateOf<Location?>(Location.FABRICA) }
    var to by remember { mutableStateOf(Location.SEGUIMIENTO) }
    var qty by remember { mutableStateOf(12) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(restrictOperatorMoves) {
        if (restrictOperatorMoves) { from = Location.SEGUIMIENTO; to = Location.TERMINADO }
    }

    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> pickedUri = uri }

    val colors = remember { mutableStateListOf<String>() }
    var selectedColor by remember { mutableStateOf("negro") }
    var colorBaseUrl by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val reg = db.collection("colors").addSnapshotListener { snap, _ ->
            val ids = snap?.documents?.map { it.id }?.sorted().orEmpty()
            colors.clear(); colors.addAll(ids)
            if (ids.isNotEmpty() && selectedColor !in ids) selectedColor = ids.first()
        }
        onDispose { reg.remove() }
    }

    DisposableEffect(selectedColor) {
        val reg = db.collection("colors").document(selectedColor)
            .addSnapshotListener { snap, _ -> colorBaseUrl = snap?.getString("photoUrl") }
        onDispose { reg.remove() }
    }

    var stock by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    DisposableEffect(selectedColor) {
        val ref = db.collection("stock").document(selectedColor)
        val reg = ref.addSnapshotListener { snap, _ ->
            stock = if (snap?.exists() == true) {
                mapOf(
                    "almacen" to (snap.getLong("almacen")?.toInt() ?: 0),
                    "fabrica" to (snap.getLong("fabrica")?.toInt() ?: 0),
                    "seguimiento" to (snap.getLong("seguimiento")?.toInt() ?: 0),
                    "terminado" to (snap.getLong("terminado")?.toInt() ?: 0),
                    "venta" to (snap.getLong("venta")?.toInt() ?: 0),
                )
            } else emptyMap()
        }
        onDispose { reg.remove() }
    }

    Column {
        Text("Color:")
        var colorMenu by remember { mutableStateOf(false) }
        OutlinedButton(enabled = colors.isNotEmpty(), onClick = { colorMenu = true }) {
            Text(if (colors.isEmpty()) "Sin colores" else selectedColor.uppercase())
        }
        DropdownMenu(expanded = colorMenu, onDismissRequest = { colorMenu = false }) {
            colors.forEach { c ->
                DropdownMenuItem(text = { Text(c.uppercase()) }, onClick = {
                    selectedColor = c; colorMenu = false
                })
            }
        }

        Spacer(Modifier.height(8.dp))
        Text("De → A:")

        if (restrictOperatorMoves) {
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = {}, label = { Text("De: SEGUIMIENTO") })
                    AssistChip(onClick = {}, label = { Text("A: TERMINADO") })
                }
                from = Location.SEGUIMIENTO
                to = Location.TERMINADO
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                var fromMenu by remember { mutableStateOf(false) }
                OutlinedButton(onClick = { fromMenu = true }) { Text("De: ${from?.name ?: "ENTRADA"}") }
                DropdownMenu(expanded = fromMenu, onDismissRequest = { fromMenu = false }) {
                    val optsFrom = listOf<Location?>(null) + allLocations
                    optsFrom.forEach { opt ->
                        DropdownMenuItem(text = { Text(opt?.name ?: "ENTRADA") }, onClick = {
                            from = opt; fromMenu = false
                        })
                    }
                }

                var toMenu by remember { mutableStateOf(false) }
                OutlinedButton(onClick = { toMenu = true }) { Text("A: ${to.name}") }
                DropdownMenu(expanded = toMenu, onDismissRequest = { toMenu = false }) {
                    allLocations.forEach { opt ->
                        DropdownMenuItem(text = { Text(opt.name) }, onClick = {
                            to = opt; toMenu = false
                        })
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Text("Cantidad:")
        var qtyInput by remember { mutableStateOf(qty.toString()) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf(6, 12, 24, 48).forEach { q ->
                OutlinedButton(onClick = { qty = q; qtyInput = q.toString() }) { Text("$q") }
            }
            OutlinedButton(onClick = { if (qty > 0) { qty -= 1; qtyInput = qty.toString() } }) { Text("-1") }
            OutlinedButton(onClick = { qty += 1; qtyInput = qty.toString() }) { Text("+1") }
        }

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = qtyInput,
            onValueChange = { v -> if (v.isEmpty() || v.all { it.isDigit() }) { qtyInput = v; qty = v.toIntOrNull() ?: 0 } },
            label = { Text("Cantidad manual") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            modifier = Modifier.width(140.dp)
        )

        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }) { Text(if (pickedUri != null) "Cambiar foto" else "Elegir foto") }

            if (enforceSegToTerPhoto) {
                Text("Foto obligatoria en SEGUIMIENTO → TERMINADO", style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            enabled = colors.isNotEmpty() && !saving,
            onClick = {
                if (qty <= 0) { msg = "Cantidad debe ser > 0"; return@Button }
                if (to == from) { msg = "El destino debe ser distinto del origen"; return@Button }
                if (restrictOperatorMoves && !(from == Location.SEGUIMIENTO && to == Location.TERMINADO)) {
                    msg = "Sólo se permite SEGUIMIENTO → TERMINADO para operadores"; return@Button
                }
                val isSegToTer = (from == Location.SEGUIMIENTO && to == Location.TERMINADO)
                if (enforceSegToTerPhoto && isSegToTer && pickedUri == null) {
                    msg = "Sube una foto para SEGUIMIENTO → TERMINADO"; return@Button
                }

                saving = true
                msg = "Guardando…"

                fun performWrite(photoUrl: String?) {
                    val stockRef = db.collection("stock").document(selectedColor)
                    val movementsRef = db.collection("movements").document()
                    val movement = hashMapOf(
                        "colorId" to selectedColor,
                        "qty" to qty,
                        "from" to from?.name,
                        "to" to to.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "photoUrl" to (photoUrl ?: ""),
                        "userId" to (auth.currentUser?.uid ?: "unknown")
                    )

                    Firebase.firestore.runTransaction { tx ->
                        val snap = tx.get(stockRef)
                        val cur = if (snap.exists()) snap.data!! else mapOf<String, Any>(
                            "almacen" to 0, "fabrica" to 0, "seguimiento" to 0,
                            "terminado" to 0, "venta" to 0
                        )
                        fun curInt(k: String) = (cur[k] as? Number)?.toInt() ?: 0
                        val next = hashMapOf(
                            "almacen" to curInt("almacen"),
                            "fabrica" to curInt("fabrica"),
                            "seguimiento" to curInt("seguimiento"),
                            "terminado" to curInt("terminado"),
                            "venta" to curInt("venta"),
                            "updatedAt" to System.currentTimeMillis()
                        )
                        from?.name?.lowercase()?.let { key ->
                            val nuevo = (next[key] as Int) - qty
                            if (nuevo < 0) throw IllegalStateException("No hay suficiente en ${from?.name}")
                            next[key] = nuevo
                        }
                        run {
                            val key = to.name.lowercase()
                            next[key] = (next[key] as Int) + qty
                        }

                        tx.set(stockRef, next, SetOptions.merge())
                        tx.set(movementsRef, movement)
                        null
                    }.addOnSuccessListener {
                        msg = "Movimiento guardado 👍"; pickedUri = null
                    }.addOnFailureListener { e ->
                        msg = "Error guardando: ${e.message}"
                    }.addOnCompleteListener { saving = false }
                }

                if (pickedUri != null) {
                    val uid = auth.currentUser?.uid ?: "unknown"
                    val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                    val ref = storage.reference.child("uploads/$uid/movements/$stamp.jpg")
                    ref.putFile(pickedUri!!)
                        .addOnSuccessListener {
                            ref.downloadUrl
                                .addOnSuccessListener { url -> performWrite(url.toString()) }
                                .addOnFailureListener { e -> { saving = false; msg = "Error obteniendo URL: ${e.message}" } }
                        }
                        .addOnFailureListener { e -> { saving = false; msg = "Error subiendo foto: ${e.message}" } }
                } else {
                    performWrite(null)
                }
            }
        ) { Text(if (saving) "Guardando..." else "Guardar movimiento") }

        Spacer(Modifier.height(8.dp))
        msg?.let { Text(it) }

        Spacer(Modifier.height(12.dp))
        Text("Stock (${selectedColor}):", style = MaterialTheme.typography.titleMedium)
        if (stock.isEmpty()) {
            Text("Sin datos aún.")
        } else {
            Text("Almacén: ${stock["almacen"]}")
            Text("Fábrica: ${stock["fabrica"]}")
            Text("Seguimiento: ${stock["seguimiento"]}")
            Text("Terminado: ${stock["terminado"]}")
            Text("Venta: ${stock["venta"]}")
        }
        colorBaseUrl?.let { Text("Foto base color: $it") }

        Spacer(Modifier.height(12.dp))
        Text("Historial (color):", style = MaterialTheme.typography.titleMedium)
        var history by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
        DisposableEffect(selectedColor) {
            val reg = db.collection("movements")
                .whereEqualTo("colorId", selectedColor)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .addSnapshotListener { snap, _ ->
                    history = snap?.documents?.map { it.data ?: emptyMap() } ?: emptyList()
                }
            onDispose { reg.remove() }
        }
        val fmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
        history.forEach { m ->
            val f = (m["from"] as? String) ?: "ENTRADA"
            val t = (m["to"] as? String) ?: "?"
            val q = (m["qty"] as? Number)?.toInt() ?: 0
            val dt = (m["createdAt"] as? Timestamp)?.toDate()
            val hora = dt?.let { fmt.format(it) } ?: "--:--"
            val photoMov = (m["photoUrl"] as? String).orEmpty()
            Text("• [$hora] $f → $t : $q")
            if (photoMov.isNotBlank()) Text("   Foto producto: $photoMov")
        }
    }
}

/* ============================================================
 *  TERMINADO — SEMANA (carrusel vertical)
 * ============================================================ */
@Composable
fun WeeklyTerminatedCard() {
    val db = remember { Firebase.firestore }

    data class RowItem(
        val colorId: String,
        val qty: Int,
        val createdAt: Date?,
        val movePhoto: String,
        val colorPhoto: String?
    )

    var rows by remember { mutableStateOf<List<RowItem>>(emptyList()) }
    val colorPhotoCache = remember { mutableStateMapOf<String, String?>() }

    val weekStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
    }

    DisposableEffect(weekStart) {
        val reg = db.collection("movements")
            .whereEqualTo("to", "TERMINADO")
            .whereGreaterThanOrEqualTo("createdAt", weekStart)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                val list = snap?.documents?.map { d ->
                    val colorId = d.getString("colorId").orEmpty()
                    val qty = d.getLong("qty")?.toInt() ?: 0
                    val createdAt = (d.getTimestamp("createdAt") ?: Timestamp.now()).toDate()
                    val movePhoto = d.getString("photoUrl").orEmpty()
                    if (!colorPhotoCache.containsKey(colorId)) {
                        db.collection("colors").document(colorId).get()
                            .addOnSuccessListener { cd -> colorPhotoCache[colorId] = cd.getString("photoUrl") }
                            .addOnFailureListener { colorPhotoCache[colorId] = null }
                    }
                    RowItem(colorId, qty, createdAt, movePhoto, colorPhotoCache[colorId])
                } ?: emptyList()
                rows = list
            }
        onDispose { reg.remove() }
    }

    val fmt = remember { SimpleDateFormat("EEE HH:mm", Locale.getDefault()) }

    Column {
        Text("Terminado — Semana", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        if (rows.isEmpty()) {
            Text("Sin movimientos a TERMINADO esta semana.")
        } else {
            rows.forEach { r ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("• ${r.colorId.uppercase()} — ${r.qty} pzs — ${r.createdAt?.let { fmt.format(it) } ?: "--"}")
                        Spacer(Modifier.height(4.dp))

                        if (!r.colorPhoto.isNullOrBlank()) {
                            AsyncImage(
                                model = r.colorPhoto,
                                contentDescription = "Foto base del color",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp)
                            )
                        } else {
                            Text("Sin foto base", style = MaterialTheme.typography.bodySmall)
                        }

                        Spacer(Modifier.height(4.dp))

                        if (r.movePhoto.isNotBlank()) {
                            AsyncImage(
                                model = r.movePhoto,
                                contentDescription = "Foto en TERMINADO",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp)
                            )
                        } else {
                            Text("Sin foto TERMINADO", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

/* ============================================================
 *  MENÚ (Inicio) + ROUTER
 * ============================================================ */
private enum class StartSection { MENU, PROCESO, HISTORIAL, CATALOGO, TERMINADO, SEMANA_COLOR, INVENTARIO_FABRICA }

@Composable
private fun StartRouter(isOperator: Boolean) {
    var section by remember { mutableStateOf(StartSection.MENU) }
    val isAdmin = !isOperator

    when (section) {
        StartSection.MENU -> MainMenuScreen(
            isAdmin = isAdmin,
            onOpenProceso = { section = StartSection.PROCESO },
            onOpenHistorial = { section = StartSection.HISTORIAL },
            onOpenTerminado = { section = StartSection.TERMINADO },
            onOpenInventarioFabrica = { section = StartSection.INVENTARIO_FABRICA },
            onOpenCatalogo = { section = StartSection.CATALOGO },
            onOpenSemanaColor = { section = StartSection.SEMANA_COLOR }
        )

        StartSection.PROCESO ->
            if (isOperator) OperatorProcessScreen(onBack = { section = StartSection.MENU })
            else AdminProcessScreen(onBack = { section = StartSection.MENU })

        StartSection.HISTORIAL -> HatsHistoryScreen(onBack = { section = StartSection.MENU })
        StartSection.CATALOGO -> AddColorScreen(onBack = { section = StartSection.MENU })
        StartSection.TERMINADO -> TerminadoSemanaScreen(onBack = { section = StartSection.MENU })
        StartSection.SEMANA_COLOR -> SemanaPorColorScreen(onBack = { section = StartSection.MENU })
        StartSection.INVENTARIO_FABRICA -> InventarioFabricaScreen(onBack = { section = StartSection.MENU })
    }
}

@Composable
private fun MainMenuScreen(
    isAdmin: Boolean,
    onOpenProceso: () -> Unit,
    onOpenHistorial: () -> Unit,
    onOpenTerminado: () -> Unit,
    onOpenInventarioFabrica: () -> Unit,
    onOpenCatalogo: () -> Unit,
    onOpenSemanaColor: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Inicio", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        // 1) Procesos
        MenuTile("Procesos", "Movimiento, stock, colores…", onOpenProceso)
        Spacer(Modifier.height(12.dp))

        // 2) Historial
        MenuTile("Historial de gorras", "Movimientos recientes", onOpenHistorial)
        Spacer(Modifier.height(12.dp))

        // 3) Terminado (semana)
        MenuTile("Terminado — Semana", "Fotos grandes y cantidad", onOpenTerminado)
        Spacer(Modifier.height(12.dp))

        // 4) Inventario fábrica
        MenuTile("Inventario — Fábrica", "Colores con piezas en fábrica", onOpenInventarioFabrica)
        Spacer(Modifier.height(12.dp))

        // 5) Agregar color (solo admin)
        if (isAdmin) {
            MenuTile("Agregar color al catálogo", "Crear/editar colores y fotos base", onOpenCatalogo)
            Spacer(Modifier.height(12.dp))
        }

        // 6) Semana por color (ventas por color)
        MenuTile("Semana por color", "Totales por color", onOpenSemanaColor)

        Spacer(Modifier.weight(1f))
        Text("AY COMPRO.COM.MX", color = cs.onSurface.copy(alpha = 0.5f))
    }
}

@Composable
private fun MenuTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(2.dp, cs.primary),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 90.dp)
            .clickable(onClick = onClick)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
    }
}

/* ============================================================
 *  PANTALLAS de “Inicio” (wrappers con back)
 * ============================================================ */
@Composable
private fun AdminProcessScreen(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Regresar") }
        WhiteCard(Modifier.fillMaxWidth()) {
            Text("Movimiento", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            HomeScreen(restrictOperatorMoves = false, enforceSegToTerPhoto = true)
        }
    }
}

@Composable
private fun OperatorProcessScreen(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Regresar") }
        WhiteCard(Modifier.fillMaxWidth()) {
            Text("Movimiento", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            HomeScreen(restrictOperatorMoves = true, enforceSegToTerPhoto = true)
        }
    }
}

@Composable
private fun HatsHistoryScreen(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Regresar") }
        WhiteCard(Modifier.fillMaxWidth()) {
            Text("Historial de gorras", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            GlobalHistoryCard()
        }
    }
}

@Composable
private fun AddColorScreen(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Regresar") }
        WhiteCard(Modifier.fillMaxWidth()) {
            Text("Agregar color al catálogo", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            ManageColorsCard()
        }
    }
}

@Composable
private fun TerminadoSemanaScreen(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Regresar") }
        WhiteCard(Modifier.fillMaxWidth()) {
            Text("Terminado — Semana", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            WeeklyTerminatedCard()
        }
    }
}

@Composable
private fun SemanaPorColorScreen(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Regresar") }
        WhiteCard(Modifier.fillMaxWidth()) {
            Text("Semana por color", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            WeeklyChartCard()
        }
    }
}

/* ============================================================
 *  INVENTARIO — FÁBRICA
 *  - InventoryFabricaList(): lista con colores que tienen >0 pzs
 *  - InventarioFabricaScreen(onBack): wrapper con “← Regresar”
 * ============================================================ */
data class FabItem(
    val colorId: String,
    val name: String,
    val photo: String?,
    val fabrica: Int
)

@Composable
fun InventoryFabricaList() {
    val db = remember { Firebase.firestore }
    val cs = MaterialTheme.colorScheme

    // Catálogo: colorId -> (name, photoUrl)
    var catalog by remember { mutableStateOf<Map<String, Pair<String, String?>>>(emptyMap()) }
    // Stock fábrica: colorId -> fabrica
    var fabricaMap by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }

    // Escucha catálogo
    DisposableEffect(Unit) {
        val reg = db.collection("colors").addSnapshotListener { snap, _ ->
            catalog = snap?.documents?.associate { d ->
                val name = d.getString("name") ?: d.id
                val photo = d.getString("photoUrl")
                d.id to (name to photo)
            }.orEmpty()
        }
        onDispose { reg.remove() }
    }

    // Escucha stock
    DisposableEffect(Unit) {
        val reg = db.collection("stock").addSnapshotListener { snap, _ ->
            fabricaMap = snap?.documents?.associate { d ->
                val fabrica = d.getLong("fabrica")?.toInt() ?: 0
                d.id to fabrica
            }.orEmpty()
        }
        onDispose { reg.remove() }
    }

    val rows: List<FabItem> = remember(catalog, fabricaMap) {
        catalog.map { (id, pair) ->
            FabItem(
                colorId = id,
                name = pair.first,
                photo = pair.second,
                fabrica = fabricaMap[id] ?: 0
            )
        }
            .filter { it.fabrica > 0 }           // sólo mostrar si hay piezas
            .sortedByDescending { it.fabrica }   // ordenar desc
    }

    if (rows.isEmpty()) {
        Text("Sin piezas en fábrica.", color = cs.onSurfaceVariant)
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 520.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(rows) { r ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp, horizontal = 4.dp)
            ) {
                if (!r.photo.isNullOrBlank()) {
                    AsyncImage(
                        model = r.photo,
                        contentDescription = "Foto ${r.name}",
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(cs.surfaceVariant.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) { Text("—", color = cs.onSurfaceVariant) }
                }

                Spacer(Modifier.width(12.dp))

                Column(Modifier.weight(1f)) {
                    Text(r.name.uppercase(), style = MaterialTheme.typography.titleMedium)
                    Text(
                        r.colorId.uppercase().replace('_', '-'),
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = cs.primary.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.30f))
                ) {
                    Text(
                        text = "${r.fabrica} pzs",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.primary
                    )
                }
            }

            Divider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 66.dp),
                color = cs.surfaceVariant.copy(alpha = 0.5f),
                thickness = 0.6.dp
            )
        }
    }
}

@Composable
private fun InventarioFabricaScreen(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Regresar") }
        WhiteCard(Modifier.fillMaxWidth()) {
            Text("Inventario — Fábrica", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            InventoryFabricaList()
        }
    }
}
