package dev.minecraft.nightmarefilemanager

import android.content.Intent
import android.net.Uri
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import androidx.compose.ui.platform.LocalContext
import java.text.DateFormat
import java.util.Date

private enum class SortMode { NAME, TYPE, SIZE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileBrowserScreen() {
    val context = LocalContext.current
    var root by remember { mutableStateOf<DocumentFile?>(null) }
    var current by remember { mutableStateOf<DocumentFile?>(null) }
    var query by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf(SortMode.NAME) }
    val selected = remember { mutableStateListOf<Uri>() }
    var dialog by remember { mutableStateOf<String?>(null) }
    var nameInput by remember { mutableStateOf("") }
    var infoTarget by remember { mutableStateOf<DocumentFile?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var refreshToken by remember { mutableStateOf(0) }
    var deleteTargets by remember { mutableStateOf<List<DocumentFile>>(emptyList()) }
    var clipboardItems by remember { mutableStateOf<List<DocumentFile>>(emptyList()) }
    var clipboardMode by remember { mutableStateOf("copy") }

    val treePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                DocumentFile.fromTreeUri(context, uri)
            }.onSuccess { folder ->
                root = folder
                current = folder
                selected.clear()
                query = ""
                notice = "Đã mở thư mục"
            }.onFailure { notice = "Không thể truy cập thư mục này" }
        }
    }

    val directory = current
    val allFiles = remember(directory, query, sortMode, refreshToken) {
        val children = directory?.listFiles()?.toList().orEmpty()
        val filtered = if (query.isBlank()) children else children.filter {
            it.name.orEmpty().contains(query, ignoreCase = true)
        }
        when (sortMode) {
            SortMode.NAME -> filtered.sortedWith(compareBy<DocumentFile> { !it.isDirectory }.thenBy { it.name.orEmpty().lowercase() })
            SortMode.TYPE -> filtered.sortedBy { it.name.orEmpty().substringAfterLast('.', "").lowercase() }
            SortMode.SIZE -> filtered.sortedByDescending { it.length() }
        }
    }

    fun refresh() {
        refreshToken++
        selected.clear()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("NIGHTMARE FILE MANAGER", fontWeight = FontWeight.Bold)
                        Text(
                            directory?.name ?: "Chưa chọn thư mục",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (directory != null && root != null && directory.uri != root?.uri) {
                            directory.parentFile?.let { current = it }
                            selected.clear()
                        }
                    }) { Icon(Icons.Default.ArrowBack, contentDescription = "Thư mục cha") }
                },
                actions = {
                    IconButton(onClick = { refresh() }, enabled = directory != null) {
                        Icon(Icons.Default.Refresh, contentDescription = "Làm mới")
                    }
                    IconButton(onClick = { treePicker.launch(null) }) {
                        Icon(Icons.Default.Folder, contentDescription = "Chọn thư mục")
                    }
                    IconButton(onClick = { dialog = "folder"; nameInput = "" }, enabled = directory?.canWrite() == true) {
                        Icon(Icons.Default.CreateNewFolder, contentDescription = "Tạo thư mục")
                    }
                    IconButton(onClick = {
                        sortMode = SortMode.entries[(sortMode.ordinal + 1) % SortMode.entries.size]
                    }) { Icon(Icons.Default.Sort, contentDescription = "Đổi cách sắp xếp") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("Tìm tệp và thư mục") }
            )

            if (selected.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Đã chọn ${selected.size} mục")
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        TextButton(onClick = {
                            clipboardItems = allFiles.filter { it.uri in selected }
                            clipboardMode = "copy"
                            selected.clear()
                            notice = "Đã sao chép vào bộ nhớ tạm. Hãy mở thư mục đích và nhấn Dán."
                        }) { Text("Sao chép") }
                        TextButton(onClick = {
                            clipboardItems = allFiles.filter { it.uri in selected }
                            clipboardMode = "move"
                            selected.clear()
                            notice = "Đã chọn mục để di chuyển. Hãy mở thư mục đích và nhấn Dán."
                        }) { Text("Di chuyển") }
                        TextButton(onClick = {
                            deleteTargets = allFiles.filter { it.uri in selected }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                            Text("Xóa")
                        }
                    }
                }
            }

            if (clipboardItems.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${if (clipboardMode == "copy") "Sao chép" else "Di chuyển"}: ${clipboardItems.size} mục",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row {
                        TextButton(
                            enabled = directory?.canWrite() == true,
                            onClick = {
                                val targetDirectory = directory
                                if (targetDirectory == null) {
                                    notice = "Hãy chọn thư mục đích trước"
                                } else if (clipboardItems.any { isSameOrDescendant(targetDirectory, it) }) {
                                    notice = "Không thể dán thư mục vào chính nó hoặc thư mục con"
                                } else {
                                    val copied = clipboardItems.count { source ->
                                        runCatching { copyDocument(context, source, targetDirectory) }.getOrDefault(false)
                                    }
                                    if (clipboardMode == "move" && copied == clipboardItems.size) {
                                        val moved = clipboardItems.count { runCatching { it.delete() }.getOrDefault(false) }
                                        notice = "Đã di chuyển $moved/${clipboardItems.size} mục"
                                        clipboardItems = emptyList()
                                    } else {
                                        notice = "Đã sao chép $copied/${clipboardItems.size} mục"
                                    }
                                    refresh()
                                }
                            }
                        ) { Text("Dán") }
                        TextButton(onClick = { clipboardItems = emptyList() }) { Text("Hủy") }
                    }
                }
            }

            if (directory == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Chọn một thư mục để bắt đầu")
                        Button(onClick = { treePicker.launch(null) }) { Text("Chọn thư mục") }
                    }
                }
            } else if (allFiles.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(if (query.isBlank()) "Thư mục này đang trống" else "Không tìm thấy kết quả")
                }

            } else {
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    if (maxWidth >= 760.dp) {
                        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            FileListContent(
                                modifier = Modifier.weight(0.62f).fillMaxSize(),
                                files = allFiles,
                                selected = selected,
                                onClick = { file ->
                                    if (selected.isNotEmpty()) {
                                        if (file.uri in selected) selected.remove(file.uri) else selected.add(file.uri)
                                    } else if (file.isDirectory) {
                                        current = file
                                        query = ""
                                    } else openFile(context, file)
                                },
                                onLongClick = { file ->
                                    if (file.uri in selected) selected.remove(file.uri) else selected.add(file.uri)
                                },
                                onInfo = { infoTarget = it },
                                onRename = { infoTarget = it; nameInput = it.name.orEmpty(); dialog = "rename" },
                                onDelete = { file -> deleteTargets = listOf(file) }
                            )
                            Column(Modifier.weight(0.38f).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("BẢNG THÔNG TIN", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                val focused = allFiles.firstOrNull { it.uri in selected } ?: infoTarget
                                if (focused == null) {
                                    Text("Chọn một mục để xem thông tin")
                                } else {
                                    Text(focused.name ?: "(không tên)", fontWeight = FontWeight.SemiBold)
                                    Text(if (focused.isDirectory) "Thư mục" else "Tệp")
                                    Text("Dung lượng: ${formatBytes(focused.length())}")
                                    Text("Sửa đổi: ${DateFormat.getDateTimeInstance().format(Date(focused.lastModified()))}")
                                    Text("Quyền ghi: ${if (focused.canWrite()) "Có" else "Không"}")
                                }
                                Text("Bố cục hai cột cho tablet và màn hình lớn", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        FileListContent(
                            modifier = Modifier.fillMaxSize(),
                            files = allFiles,
                            selected = selected,
                            onClick = { file ->
                                if (selected.isNotEmpty()) {
                                    if (file.uri in selected) selected.remove(file.uri) else selected.add(file.uri)
                                } else if (file.isDirectory) {
                                    current = file
                                    query = ""
                                } else openFile(context, file)
                            },
                            onLongClick = { file ->
                                if (file.uri in selected) selected.remove(file.uri) else selected.add(file.uri)
                            },
                            onInfo = { infoTarget = it },
                            onRename = { infoTarget = it; nameInput = it.name.orEmpty(); dialog = "rename" },
                            onDelete = { file -> deleteTargets = listOf(file) }
                        )
                    }
                }
            }

            notice?.let {
                Text(it, color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelMedium)
            }
        }
    }

    if (dialog == "folder" || dialog == "rename") {
        AlertDialog(
            onDismissRequest = { if (dialog == "rename") infoTarget = null; dialog = null },
            title = { Text(if (dialog == "folder") "Tạo thư mục" else "Đổi tên") },
            text = {
                OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, singleLine = true, label = { Text("Tên") })
            },
            confirmButton = {
                TextButton(onClick = {
                    val name = nameInput.trim()
                    if (name.isNotEmpty()) {
                        if (dialog == "folder") {
                            val created = runCatching { current?.createDirectory(name) }.getOrNull()
                            notice = if (created != null) "Đã tạo thư mục" else "Tạo thư mục thất bại"
                        } else {
                            val renamed = runCatching { infoTarget?.renameTo(name) ?: false }.getOrDefault(false)
                            notice = if (renamed) "Đã đổi tên" else "Đổi tên thất bại"
                        }
                        refresh()
                        if (dialog == "rename") infoTarget = null
                    }
                    dialog = null
                }) { Text("Lưu") }
            },
            dismissButton = { TextButton(onClick = { if (dialog == "rename") infoTarget = null; dialog = null }) { Text("Hủy") } }
        )
    }


    if (deleteTargets.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { deleteTargets = emptyList() },
            title = { Text("Xác nhận xóa") },
            text = { Text("Bạn có chắc muốn xóa ${deleteTargets.size} mục đã chọn không?") },
            confirmButton = {
                TextButton(onClick = {
                    val deleted = deleteTargets.count { target -> runCatching { target.delete() }.getOrDefault(false) }
                    deleteTargets = emptyList()
                    refresh()
                    notice = "Đã xóa $deleted mục"
                }) { Text("Xóa") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTargets = emptyList() }) { Text("Hủy") }
            }
        )
    }

    infoTarget?.takeIf { dialog != "rename" }?.let { file ->
        AlertDialog(
            onDismissRequest = { infoTarget = null },
            title = { Text(file.name ?: "Thông tin") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (file.isDirectory) "Loại: Thư mục" else "Loại: Tệp")
                    Text("Kích thước: ${formatBytes(file.length())}")
                    Text("Ngày sửa: ${DateFormat.getDateTimeInstance().format(Date(file.lastModified()))}")
                    Text("Có thể ghi: ${if (file.canWrite()) "Có" else "Không"}")
                }
            },
            confirmButton = { TextButton(onClick = { infoTarget = null }) { Text("Đóng") } }
        )
    }
}


@Composable
private fun FileListContent(
    modifier: Modifier,
    files: List<DocumentFile>,
    selected: List<Uri>,
    onClick: (DocumentFile) -> Unit,
    onLongClick: (DocumentFile) -> Unit,
    onInfo: (DocumentFile) -> Unit,
    onRename: (DocumentFile) -> Unit,
    onDelete: (DocumentFile) -> Unit
) {
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items(files, key = { it.uri.toString() }) { file ->
            FileRow(
                file = file,
                selected = file.uri in selected,
                onClick = { onClick(file) },
                onLongClick = { onLongClick(file) },
                onInfo = { onInfo(file) },
                onRename = { onRename(file) },
                onDelete = { onDelete(file) }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileRow(
    file: DocumentFile,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onInfo: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (file.isDirectory) Icons.Default.Folder else Icons.Default.InsertDriveFile,
                contentDescription = null,
                tint = if (file.isDirectory) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
            )
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(file.name ?: "(không tên)", maxLines = 1, fontWeight = FontWeight.Medium)
                Text(
                    if (file.isDirectory) "Thư mục" else formatBytes(file.length()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onInfo) { Icon(Icons.Default.Info, contentDescription = "Thông tin") }
            IconButton(onClick = onRename, enabled = file.canWrite()) { Icon(Icons.Default.Edit, contentDescription = "Đổi tên") }
            IconButton(onClick = onDelete, enabled = file.canWrite()) { Icon(Icons.Default.Delete, contentDescription = "Xóa") }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format("%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024) return String.format("%.1f MB", mb)
    return String.format("%.2f GB", mb / 1024.0)
}


private fun openFile(context: android.content.Context, file: DocumentFile) {
    val uri = file.uri
    val extension = file.name.orEmpty().substringAfterLast('.', "").lowercase()
    val mimeType = context.contentResolver.getType(uri)
        ?: MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
        ?: "*/*"

    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mimeType)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    runCatching {
        context.startActivity(Intent.createChooser(intent, "Mở tệp bằng"))
    }.onFailure {
        Toast.makeText(context, "Không tìm thấy ứng dụng phù hợp để mở tệp", Toast.LENGTH_SHORT).show()
    }
}


private fun isSameOrDescendant(destination: DocumentFile, source: DocumentFile): Boolean {
    var cursor: DocumentFile? = destination
    while (cursor != null) {
        if (cursor.uri == source.uri) return true
        cursor = cursor.parentFile
    }
    return false
}

private fun copyDocument(
    context: android.content.Context,
    source: DocumentFile,
    destinationDirectory: DocumentFile
): Boolean {
    val originalName = source.name ?: "Untitled"
    val targetName = uniqueDocumentName(destinationDirectory, originalName)
    val target = if (source.isDirectory) {
        destinationDirectory.createDirectory(targetName)
    } else {
        val extension = originalName.substringAfterLast('.', "").lowercase()
        val mime = context.contentResolver.getType(source.uri)
            ?: MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
            ?: "application/octet-stream"
        destinationDirectory.createFile(mime, targetName)
    } ?: return false

    return try {
        if (source.isDirectory) {
            for (child in source.listFiles()) {
                if (!copyDocument(context, child, target)) {
                    target.delete()
                    return false
                }
            }
        } else {
            val input = context.contentResolver.openInputStream(source.uri) ?: run {
                target.delete()
                return false
            }
            val output = context.contentResolver.openOutputStream(target.uri) ?: run {
                input.close()
                target.delete()
                return false
            }
            input.use { inputStream ->
                output.use { outputStream -> inputStream.copyTo(outputStream) }
            }
        }
        true
    } catch (_: Exception) {
        target.delete()
        false
    }
}

private fun uniqueDocumentName(directory: DocumentFile, name: String): String {
    if (directory.findFile(name) == null) return name
    val dot = name.lastIndexOf('.')
    val base = if (dot > 0) name.substring(0, dot) else name
    val extension = if (dot > 0) name.substring(dot) else ""
    var index = 1
    while (true) {
        val candidate = "$base ($index)$extension"
        if (directory.findFile(candidate) == null) return candidate
        index++
    }
}
