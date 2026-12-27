package dev.mahmoud.matixfiles.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Lucide icons (ISC License), rendered at the medium 2px stroke width with round caps and joins.
 * Generated from lucide-static SVG path data; property names mirror the existing Material icon names.
 */
object LucideIcons {
    private fun icon(name: String, vararg paths: String): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            paths.forEach { d ->
                addPath(
                    pathData = PathParser().parsePathString(d).toNodes(),
                    fill = null,
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round
                )
            }
        }.build()

    val AccountCircle: ImageVector by lazy { icon("lucide-circle-user", "M2,12 a10,10 0 1,0 20,0 a10,10 0 1,0 -20,0 Z", "M9,10 a3,3 0 1,0 6,0 a3,3 0 1,0 -6,0 Z", "M7 20.662V19a2 2 0 0 1 2-2h6a2 2 0 0 1 2 2v1.662") }
    val Add: ImageVector by lazy { icon("lucide-plus", "M5 12h14", "M12 5v14") }
    val AddLink: ImageVector by lazy { icon("lucide-link", "m11 6 1.5-1.5a5 5 0 0 1 8.415 3.51A5 5 0 0 1 19.5 11.5L18 13", "m13 18-1.5 1.5a5 5 0 0 1-8.415-3.51A5 5 0 0 1 4.5 12.5L6 11", "m9 15 6-6") }
    val Link: ImageVector get() = AddLink
    val AdminPanelSettings: ImageVector by lazy { icon("lucide-shield-check", "M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z", "m9 12 2 2 4-4") }
    val Archive: ImageVector by lazy { icon("lucide-archive", "M3,3 h18 a1,1 0 0,1 1,1 v3 a1,1 0 0,1 -1,1 h-18 a1,1 0 0,1 -1,-1 v-3 a1,1 0 0,1 1,-1 Z", "M4 8v11a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8", "M10 12h4") }
    val ArrowBack: ImageVector by lazy { icon("lucide-arrow-left", "m12 19-7-7 7-7", "M19 12H5") }
    val ArrowDownward: ImageVector by lazy { icon("lucide-arrow-down", "M12 5v14", "m19 12-7 7-7-7") }
    val ArrowUpward: ImageVector by lazy { icon("lucide-arrow-up", "m5 12 7-7 7 7", "M12 19V5") }
    val AspectRatio: ImageVector by lazy { icon("lucide-ratio", "M8,2 h8 a2,2 0 0,1 2,2 v16 a2,2 0 0,1 -2,2 h-8 a2,2 0 0,1 -2,-2 v-16 a2,2 0 0,1 2,-2 Z", "M4,6 h16 a2,2 0 0,1 2,2 v8 a2,2 0 0,1 -2,2 h-16 a2,2 0 0,1 -2,-2 v-8 a2,2 0 0,1 2,-2 Z") }
    val Backup: ImageVector by lazy { icon("lucide-cloud-upload", "M12 13v8", "M5 16.75A7 7 0 1 1 15.71 9h1.79a4.5 4.5 0 0 1 1.5 8.742", "m9 16 3-3 3 3") }
    val CloudUpload: ImageVector get() = Backup
    val Bookmark: ImageVector by lazy { icon("lucide-bookmark", "M17 3a2 2 0 0 1 2 2v15a1 1 0 0 1-1.496.868l-4.512-2.578a2 2 0 0 0-1.984 0l-4.512 2.578A1 1 0 0 1 5 20V5a2 2 0 0 1 2-2z") }
    val BookmarkBorder: ImageVector get() = Bookmark
    val Campaign: ImageVector by lazy { icon("lucide-megaphone", "M11 6a13 13 0 0 0 8.4-2.8A1 1 0 0 1 21 4v12a1 1 0 0 1-1.6.8A13 13 0 0 0 11 14H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2z", "M6 14a12 12 0 0 0 2.4 7.2 2 2 0 0 0 3.2-2.4A8 8 0 0 1 10 14", "M8 6v8") }
    val Category: ImageVector by lazy { icon("lucide-shapes", "M8.3 10a.7.7 0 0 1-.626-1.079L11.4 3a.7.7 0 0 1 1.198-.043L16.3 8.9a.7.7 0 0 1-.572 1.1Z", "M4,14 h5 a1,1 0 0,1 1,1 v5 a1,1 0 0,1 -1,1 h-5 a1,1 0 0,1 -1,-1 v-5 a1,1 0 0,1 1,-1 Z", "M14,17.5 a3.5,3.5 0 1,0 7,0 a3.5,3.5 0 1,0 -7,0 Z") }
    val Check: ImageVector by lazy { icon("lucide-check", "M20 6 9 17l-5-5") }
    val CheckBox: ImageVector by lazy { icon("lucide-square-check", "M5,3 h14 a2,2 0 0,1 2,2 v14 a2,2 0 0,1 -2,2 h-14 a2,2 0 0,1 -2,-2 v-14 a2,2 0 0,1 2,-2 Z", "m16 9-5.5 5.5L8 12") }
    val CheckCircle: ImageVector by lazy { icon("lucide-circle-check", "M2,12 a10,10 0 1,0 20,0 a10,10 0 1,0 -20,0 Z", "m16 9-5.5 5.5L8 12") }
    val ChevronLeft: ImageVector by lazy { icon("lucide-chevron-left", "m15 18-6-6 6-6") }
    val ChevronRight: ImageVector by lazy { icon("lucide-chevron-right", "m9 18 6-6-6-6") }
    val CleaningServices: ImageVector by lazy { icon("lucide-sparkles", "M11.017 2.814a1 1 0 0 1 1.966 0l1.051 5.558a2 2 0 0 0 1.594 1.594l5.558 1.051a1 1 0 0 1 0 1.966l-5.558 1.051a2 2 0 0 0-1.594 1.594l-1.051 5.558a1 1 0 0 1-1.966 0l-1.051-5.558a2 2 0 0 0-1.594-1.594l-5.558-1.051a1 1 0 0 1 0-1.966l5.558-1.051a2 2 0 0 0 1.594-1.594z", "M20 2v4", "M22 4h-4", "M2,20 a2,2 0 1,0 4,0 a2,2 0 1,0 -4,0 Z") }
    val Close: ImageVector by lazy { icon("lucide-x", "M18 6 6 18", "m6 6 12 12") }
    val ClosedCaption: ImageVector by lazy { icon("lucide-captions", "M5,5 h14 a2,2 0 0,1 2,2 v10 a2,2 0 0,1 -2,2 h-14 a2,2 0 0,1 -2,-2 v-10 a2,2 0 0,1 2,-2 Z", "M7 15h4m4 0h2M7 11h2m4 0h4") }
    val ClosedCaptionDisabled: ImageVector by lazy { icon("lucide-captions-off", "M10.5 5H19a2 2 0 0 1 2 2v8.5", "M17 11h-.5", "M19 19H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2", "m2 2 20 20", "M7 11h4", "M7 15h2.5") }
    val Cloud: ImageVector by lazy { icon("lucide-cloud", "M17.5 19H9a7 7 0 1 1 6.71-9h1.79a4.5 4.5 0 1 1 0 9") }
    val CloudQueue: ImageVector get() = Cloud
    val CloudDone: ImageVector by lazy { icon("lucide-cloud-check", "m17 15-5.5 5.5L9 18", "M5.516 16.07A7 7 0 1 1 15.71 8h1.79a4.5 4.5 0 0 1 3.501 7.327") }
    val Code: ImageVector by lazy { icon("lucide-code", "m16 18 6-6-6-6", "m8 6-6 6 6 6") }
    val Compress: ImageVector by lazy { icon("lucide-minimize-2", "m14 10 7-7", "M20 10h-6V4", "m3 21 7-7", "M4 14h6v6") }
    val ContentCopy: ImageVector by lazy { icon("lucide-copy", "M10,8 h10 a2,2 0 0,1 2,2 v10 a2,2 0 0,1 -2,2 h-10 a2,2 0 0,1 -2,-2 v-10 a2,2 0 0,1 2,-2 Z", "M4 16c-1.1 0-2-.9-2-2V4c0-1.1.9-2 2-2h10c1.1 0 2 .9 2 2") }
    val ContentCut: ImageVector by lazy { icon("lucide-scissors", "M3,6 a3,3 0 1,0 6,0 a3,3 0 1,0 -6,0 Z", "M8.12 8.12 12 12", "M20 4 8.12 15.88", "M3,18 a3,3 0 1,0 6,0 a3,3 0 1,0 -6,0 Z", "M14.8 14.8 20 20") }
    val ContentPaste: ImageVector by lazy { icon("lucide-clipboard-paste", "M12 14h8", "M16 4h2a2 2 0 0 1 2 2v2.37", "m17 17 3-3-3-3", "M8 4H6a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-.37", "M9,2 h6 a1,1 0 0,1 1,1 v2 a1,1 0 0,1 -1,1 h-6 a1,1 0 0,1 -1,-1 v-2 a1,1 0 0,1 1,-1 Z") }
    val CreateNewFolder: ImageVector by lazy { icon("lucide-folder-plus", "M12 10v6", "M9 13h6", "M20 20a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2h-7.9a2 2 0 0 1-1.69-.9L9.6 3.9A2 2 0 0 0 7.93 3H4a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2Z") }
    val DarkMode: ImageVector by lazy { icon("lucide-moon", "M20.985 12.486a9 9 0 1 1-9.473-9.472c.405-.022.617.46.402.803a6 6 0 0 0 8.268 8.268c.344-.215.825-.004.803.401") }
    val Dashboard: ImageVector by lazy { icon("lucide-layout-dashboard", "M4,3 h5 a1,1 0 0,1 1,1 v7 a1,1 0 0,1 -1,1 h-5 a1,1 0 0,1 -1,-1 v-7 a1,1 0 0,1 1,-1 Z", "M15,3 h5 a1,1 0 0,1 1,1 v3 a1,1 0 0,1 -1,1 h-5 a1,1 0 0,1 -1,-1 v-3 a1,1 0 0,1 1,-1 Z", "M15,12 h5 a1,1 0 0,1 1,1 v7 a1,1 0 0,1 -1,1 h-5 a1,1 0 0,1 -1,-1 v-7 a1,1 0 0,1 1,-1 Z", "M4,16 h5 a1,1 0 0,1 1,1 v3 a1,1 0 0,1 -1,1 h-5 a1,1 0 0,1 -1,-1 v-3 a1,1 0 0,1 1,-1 Z") }
    val Delete: ImageVector by lazy { icon("lucide-trash-2", "M10 11v6", "M14 11v6", "M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6", "M3 6h18", "M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2") }
    val DeleteOutline: ImageVector get() = Delete
    val DeleteForever: ImageVector by lazy { icon("lucide-trash", "M10 11v6", "M14 11v6", "M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6", "M3 6h18", "M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2") }
    val Description: ImageVector by lazy { icon("lucide-file-text", "M6 22a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h8a2.4 2.4 0 0 1 1.704.706l3.588 3.588A2.4 2.4 0 0 1 20 8v12a2 2 0 0 1-2 2z", "M14 2v5a1 1 0 0 0 1 1h5", "M10 9H8", "M16 13H8", "M16 17H8") }
    val PictureAsPdf: ImageVector get() = Description
    val Dns: ImageVector by lazy { icon("lucide-server", "M4,2 h16 a2,2 0 0,1 2,2 v4 a2,2 0 0,1 -2,2 h-16 a2,2 0 0,1 -2,-2 v-4 a2,2 0 0,1 2,-2 Z", "M4,14 h16 a2,2 0 0,1 2,2 v4 a2,2 0 0,1 -2,2 h-16 a2,2 0 0,1 -2,-2 v-4 a2,2 0 0,1 2,-2 Z", "M6,6 L6.01,6", "M6,18 L6.01,18") }
    val DonutLarge: ImageVector by lazy { icon("lucide-chart-pie", "M21 12c.552 0 1.005-.449.95-.998a10 10 0 0 0-8.953-8.951c-.55-.055-.998.398-.998.95v8a1 1 0 0 0 1 1z", "M21.21 15.89A10 10 0 1 1 8 2.83") }
    val PieChart: ImageVector get() = DonutLarge
    val Download: ImageVector by lazy { icon("lucide-download", "M12 15V3", "M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4", "m7 10 5 5 5-5") }
    val Draw: ImageVector by lazy { icon("lucide-pen-tool", "m18 13-.654-4.736a4 4 0 0 0-2.756-3.266l-9.163-2.9a2 2 0 0 0-2.017.493l-.82.819a2 2 0 0 0-.492 2.017l2.9 9.163a4 4 0 0 0 3.266 2.756L13 18", "M18.648 12.352a1.205 1.205 0 0 1 1.704 0l1.296 1.296a1.205 1.205 0 0 1 0 1.704l-6.296 6.296a1.205 1.205 0 0 1-1.704 0l-1.296-1.296a1.205 1.205 0 0 1 0-1.704z", "m3 3 6.586 6.586", "M9,11 a2,2 0 1,0 4,0 a2,2 0 1,0 -4,0 Z") }
    val DriveFileMove: ImageVector by lazy { icon("lucide-folder-input", "M2 13h8", "M2 9V5a2 2 0 0 1 2-2h3.9a2 2 0 0 1 1.69.9l.81 1.2a2 2 0 0 0 1.67.9H20a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2v-1", "m7 16 3-3-3-3") }
    val DriveFileRenameOutline: ImageVector by lazy { icon("lucide-file-pen-line", "M14.364 13.634a2 2 0 0 0-.506.854l-.837 2.87a.5.5 0 0 0 .62.62l2.87-.837a2 2 0 0 0 .854-.506l4.013-4.009a1 1 0 0 0-3.004-3.004z", "M14.487 7.858A1 1 0 0 1 14 7V2", "M20 19.645V20a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h8a2.4 2.4 0 0 1 1.704.706l2.516 2.516", "M8 18h1") }
    val Edit: ImageVector by lazy { icon("lucide-pencil", "M21.174 6.812a1 1 0 0 0-3.986-3.987L3.842 16.174a2 2 0 0 0-.5.83l-1.321 4.352a.5.5 0 0 0 .623.622l4.353-1.32a2 2 0 0 0 .83-.497z", "m15 5 4 4") }
    val ErrorOutline: ImageVector by lazy { icon("lucide-circle-alert", "M2,12 a10,10 0 1,0 20,0 a10,10 0 1,0 -20,0 Z", "M12,8 L12,12", "M12,16 L12.01,16") }
    val ExitToApp: ImageVector by lazy { icon("lucide-log-out", "m16 17 5-5-5-5", "M21 12H9", "M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4") }
    val Logout: ImageVector get() = ExitToApp
    val FileDownload: ImageVector by lazy { icon("lucide-file-down", "M6 22a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h8a2.4 2.4 0 0 1 1.704.706l3.588 3.588A2.4 2.4 0 0 1 20 8v12a2 2 0 0 1-2 2z", "M14 2v5a1 1 0 0 0 1 1h5", "M12 18v-6", "m9 15 3 3 3-3") }
    val FileUpload: ImageVector by lazy { icon("lucide-file-up", "M6 22a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h8a2.4 2.4 0 0 1 1.704.706l3.588 3.588A2.4 2.4 0 0 1 20 8v12a2 2 0 0 1-2 2z", "M14 2v5a1 1 0 0 0 1 1h5", "M12 12v6", "m15 15-3-3-3 3") }
    val FilterList: ImageVector by lazy { icon("lucide-list-filter", "M2 5h20", "M6 12h12", "M9 19h6") }
    val FindReplace: ImageVector by lazy { icon("lucide-replace", "M14 4a1 1 0 0 1 1-1", "M15 10a1 1 0 0 1-1-1", "M21 4a1 1 0 0 0-1-1", "M21 9a1 1 0 0 1-1 1", "m3 7 3 3 3-3", "M6 10V5a2 2 0 0 1 2-2h2", "M4,14 h5 a1,1 0 0,1 1,1 v5 a1,1 0 0,1 -1,1 h-5 a1,1 0 0,1 -1,-1 v-5 a1,1 0 0,1 1,-1 Z") }
    val Fingerprint: ImageVector by lazy { icon("lucide-fingerprint", "M12 10a2 2 0 0 0-2 2c0 1.02-.1 2.51-.26 4", "M14 13.12c0 2.38 0 6.38-1 8.88", "M17.29 21.02c.12-.6.43-2.3.5-3.02", "M2 12a10 10 0 0 1 18-6", "M2 16h.01", "M21.8 16c.2-2 .131-5.354 0-6", "M5 19.5C5.5 18 6 15 6 12a6 6 0 0 1 .34-2", "M8.65 22c.21-.66.45-1.32.57-2", "M9 6.8a6 6 0 0 1 9 5.2v2") }
    val FitScreen: ImageVector by lazy { icon("lucide-maximize", "M8 3H5a2 2 0 0 0-2 2v3", "M21 8V5a2 2 0 0 0-2-2h-3", "M3 16v3a2 2 0 0 0 2 2h3", "M16 21h3a2 2 0 0 0 2-2v-3") }
    val Folder: ImageVector by lazy { icon("lucide-folder", "M20 20a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2h-7.9a2 2 0 0 1-1.69-.9L9.6 3.9A2 2 0 0 0 7.93 3H4a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2Z") }
    val FolderOpen: ImageVector by lazy { icon("lucide-folder-open", "m6 14 1.5-2.9A2 2 0 0 1 9.24 10H20a2 2 0 0 1 1.94 2.5l-1.54 6a2 2 0 0 1-1.95 1.5H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h3.9a2 2 0 0 1 1.69.9l.81 1.2a2 2 0 0 0 1.67.9H18a2 2 0 0 1 2 2v2") }
    val FolderZip: ImageVector by lazy { icon("lucide-folder-archive", "M13,19 a2,2 0 1,0 4,0 a2,2 0 1,0 -4,0 Z", "M20.9 19.8A2 2 0 0 0 22 18V8a2 2 0 0 0-2-2h-7.9a2 2 0 0 1-1.69-.9L9.6 3.9A2 2 0 0 0 7.93 3H4a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2h5.1", "M15 11v-1", "M15 17v-2") }
    val GridView: ImageVector by lazy { icon("lucide-layout-grid", "M4,3 h5 a1,1 0 0,1 1,1 v5 a1,1 0 0,1 -1,1 h-5 a1,1 0 0,1 -1,-1 v-5 a1,1 0 0,1 1,-1 Z", "M15,3 h5 a1,1 0 0,1 1,1 v5 a1,1 0 0,1 -1,1 h-5 a1,1 0 0,1 -1,-1 v-5 a1,1 0 0,1 1,-1 Z", "M15,14 h5 a1,1 0 0,1 1,1 v5 a1,1 0 0,1 -1,1 h-5 a1,1 0 0,1 -1,-1 v-5 a1,1 0 0,1 1,-1 Z", "M4,14 h5 a1,1 0 0,1 1,1 v5 a1,1 0 0,1 -1,1 h-5 a1,1 0 0,1 -1,-1 v-5 a1,1 0 0,1 1,-1 Z") }
    val Groups: ImageVector by lazy { icon("lucide-users", "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2", "M16 3.128a4 4 0 0 1 0 7.744", "M22 21v-2a4 4 0 0 0-3-3.87", "M5,7 a4,4 0 1,0 8,0 a4,4 0 1,0 -8,0 Z") }
    val Handyman: ImageVector by lazy { icon("lucide-wrench", "M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.106-3.105c.32-.322.863-.22.983.218a6 6 0 0 1-8.259 7.057l-7.91 7.91a1 1 0 0 1-2.999-3l7.91-7.91a6 6 0 0 1 7.057-8.259c.438.12.54.662.219.984z") }
    val HelpOutline: ImageVector by lazy { icon("lucide-circle-help", "M2,12 a10,10 0 1,0 20,0 a10,10 0 1,0 -20,0 Z", "M9 9.5a3 2.5 0 0 1 6 0c0 2-2 2-3 3.5", "M12 17h.01") }
    val History: ImageVector by lazy { icon("lucide-history", "M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8", "M3 3v5h5", "M12 7v5l4 2") }
    val Home: ImageVector by lazy { icon("lucide-house", "M15 21v-8a1 1 0 0 0-1-1h-4a1 1 0 0 0-1 1v8", "M3 10a2 2 0 0 1 .709-1.528l7-6a2 2 0 0 1 2.582 0l7 6A2 2 0 0 1 21 10v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z") }
    val Image: ImageVector by lazy { icon("lucide-image", "M5,3 h14 a2,2 0 0,1 2,2 v14 a2,2 0 0,1 -2,2 h-14 a2,2 0 0,1 -2,-2 v-14 a2,2 0 0,1 2,-2 Z", "M7,9 a2,2 0 1,0 4,0 a2,2 0 1,0 -4,0 Z", "m21 15-3.086-3.086a2 2 0 0 0-2.828 0L6 21") }
    val Info: ImageVector by lazy { icon("lucide-info", "M2,12 a10,10 0 1,0 20,0 a10,10 0 1,0 -20,0 Z", "M12 16v-4", "M12 8h.01") }
    val InsertDriveFile: ImageVector by lazy { icon("lucide-file", "M6 22a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h8a2.4 2.4 0 0 1 1.704.706l3.588 3.588A2.4 2.4 0 0 1 20 8v12a2 2 0 0 1-2 2z", "M14 2v5a1 1 0 0 0 1 1h5") }
    val KeyboardArrowDown: ImageVector by lazy { icon("lucide-chevron-down", "m6 9 6 6 6-6") }
    val KeyboardArrowUp: ImageVector by lazy { icon("lucide-chevron-up", "m18 15-6-6-6 6") }
    val Language: ImageVector by lazy { icon("lucide-languages", "m5 8 6 6", "m4 14 6-6 2-3", "M2 5h12", "M7 2h1", "m22 22-5-10-5 10", "M14 18h6") }
    val LibraryMusic: ImageVector by lazy { icon("lucide-library", "m16 6 4 14", "M12 6v14", "M8 8v12", "M4 4v16") }
    val Lock: ImageVector by lazy { icon("lucide-lock", "M5,11 h14 a2,2 0 0,1 2,2 v7 a2,2 0 0,1 -2,2 h-14 a2,2 0 0,1 -2,-2 v-7 a2,2 0 0,1 2,-2 Z", "M7 11V7a5 5 0 0 1 10 0v4") }
    val LockOpen: ImageVector by lazy { icon("lucide-lock-open", "M5,11 h14 a2,2 0 0,1 2,2 v7 a2,2 0 0,1 -2,2 h-14 a2,2 0 0,1 -2,-2 v-7 a2,2 0 0,1 2,-2 Z", "M7 11V7a5 5 0 0 1 9.9-1") }
    val Menu: ImageVector by lazy { icon("lucide-menu", "M4 5h16", "M4 12h16", "M4 19h16") }
    val MoreHoriz: ImageVector by lazy { icon("lucide-ellipsis", "M11,12 a1,1 0 1,0 2,0 a1,1 0 1,0 -2,0 Z", "M18,12 a1,1 0 1,0 2,0 a1,1 0 1,0 -2,0 Z", "M4,12 a1,1 0 1,0 2,0 a1,1 0 1,0 -2,0 Z") }
    val MoreVert: ImageVector by lazy { icon("lucide-ellipsis-vertical", "M11,12 a1,1 0 1,0 2,0 a1,1 0 1,0 -2,0 Z", "M11,5 a1,1 0 1,0 2,0 a1,1 0 1,0 -2,0 Z", "M11,19 a1,1 0 1,0 2,0 a1,1 0 1,0 -2,0 Z") }
    val Movie: ImageVector by lazy { icon("lucide-clapperboard", "m12.296 3.464 3.02 3.956", "M20.2 6 3 11l-.9-2.4c-.3-1.1.3-2.2 1.3-2.5l13.5-4c1.1-.3 2.2.3 2.5 1.3z", "M3 11h18v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z", "m6.18 5.276 3.1 3.899") }
    val MusicNote: ImageVector by lazy { icon("lucide-music", "M21 16V3a1 1 0 0 0-1.28-.96l-10 2.917a1 1 0 0 0-.72.96V19", "M15,16 a3,3 0 1,0 6,0 a3,3 0 1,0 -6,0 Z", "M3,19 a3,3 0 1,0 6,0 a3,3 0 1,0 -6,0 Z") }
    val OpenInNew: ImageVector by lazy { icon("lucide-external-link", "M15 3h6v6", "M10 14 21 3", "M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6") }
    val Palette: ImageVector by lazy { icon("lucide-palette", "M12 22a1 1 0 0 1 0-20 10 9 0 0 1 10 9 5 5 0 0 1-5 5h-2.25a1.75 1.75 0 0 0-1.4 2.8l.3.4a1.75 1.75 0 0 1-1.4 2.8z", "M13,6.5 a0.5,0.5 0 1,0 1,0 a0.5,0.5 0 1,0 -1,0 Z", "M17,10.5 a0.5,0.5 0 1,0 1,0 a0.5,0.5 0 1,0 -1,0 Z", "M6,12.5 a0.5,0.5 0 1,0 1,0 a0.5,0.5 0 1,0 -1,0 Z", "M8,7.5 a0.5,0.5 0 1,0 1,0 a0.5,0.5 0 1,0 -1,0 Z") }
    val Pause: ImageVector by lazy { icon("lucide-pause", "M15,3 h3 a1,1 0 0,1 1,1 v16 a1,1 0 0,1 -1,1 h-3 a1,1 0 0,1 -1,-1 v-16 a1,1 0 0,1 1,-1 Z", "M6,3 h3 a1,1 0 0,1 1,1 v16 a1,1 0 0,1 -1,1 h-3 a1,1 0 0,1 -1,-1 v-16 a1,1 0 0,1 1,-1 Z") }
    val PermMedia: ImageVector by lazy { icon("lucide-images", "m22 11-1.296-1.296a2.4 2.4 0 0 0-3.408 0L11 16", "M4 8a2 2 0 0 0-2 2v10a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2", "M12,7 a1,1 0 1,0 2,0 a1,1 0 1,0 -2,0 Z", "M10,2 h10 a2,2 0 0,1 2,2 v10 a2,2 0 0,1 -2,2 h-10 a2,2 0 0,1 -2,-2 v-10 a2,2 0 0,1 2,-2 Z") }
    val PersonAdd: ImageVector by lazy { icon("lucide-user-plus", "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2", "M5,7 a4,4 0 1,0 8,0 a4,4 0 1,0 -8,0 Z", "M19,8 L19,14", "M22,11 L16,11") }
    val PhoneAndroid: ImageVector by lazy { icon("lucide-smartphone", "M8,2 h8 a2,2 0 0,1 2,2 v16 a2,2 0 0,1 -2,2 h-8 a2,2 0 0,1 -2,-2 v-16 a2,2 0 0,1 2,-2 Z", "M12 18h.01") }
    val PlayArrow: ImageVector by lazy { icon("lucide-play", "M5 5a2 2 0 0 1 3.008-1.728l11.997 6.998a2 2 0 0 1 .003 3.458l-12 7A2 2 0 0 1 5 19z") }
    val PlayCircle: ImageVector by lazy { icon("lucide-circle-play", "M9 9.003a1 1 0 0 1 1.517-.859l4.997 2.997a1 1 0 0 1 0 1.718l-4.997 2.997A1 1 0 0 1 9 14.996z", "M2,12 a10,10 0 1,0 20,0 a10,10 0 1,0 -20,0 Z") }
    val Public: ImageVector by lazy { icon("lucide-globe", "M2,12 a10,10 0 1,0 20,0 a10,10 0 1,0 -20,0 Z", "M12 2a14.5 14.5 0 0 0 0 20 14.5 14.5 0 0 0 0-20", "M2 12h20") }
    val PushPin: ImageVector by lazy { icon("lucide-pin", "M12 17v5", "M9 10.76a2 2 0 0 1-1.11 1.79l-1.78.9A2 2 0 0 0 5 15.24V16a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-.76a2 2 0 0 0-1.11-1.79l-1.78-.9A2 2 0 0 1 15 10.76V7a1 1 0 0 1 1-1 2 2 0 0 0 0-4H8a2 2 0 0 0 0 4 1 1 0 0 1 1 1z") }
    val RadioButtonUnchecked: ImageVector by lazy { icon("lucide-circle", "M2,12 a10,10 0 1,0 20,0 a10,10 0 1,0 -20,0 Z") }
    val Redo: ImageVector by lazy { icon("lucide-redo-2", "m15 14 5-5-5-5", "M20 9H9.5A5.5 5.5 0 0 0 4 14.5 5.5 5.5 0 0 0 9.5 20H13") }
    val Refresh: ImageVector by lazy { icon("lucide-refresh-cw", "M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8", "M21 3v5h-5", "M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16", "M8 16H3v5") }
    val SystemUpdate: ImageVector get() = Refresh
    val RemoveCircleOutline: ImageVector by lazy { icon("lucide-circle-minus", "M2,12 a10,10 0 1,0 20,0 a10,10 0 1,0 -20,0 Z", "M8 12h8") }
    val Repeat: ImageVector by lazy { icon("lucide-repeat", "m17 2 4 4-4 4", "M3 11v-1a4 4 0 0 1 4-4h14", "m7 22-4-4 4-4", "M21 13v1a4 4 0 0 1-4 4H3") }
    val RepeatOne: ImageVector by lazy { icon("lucide-repeat-1", "m17 2 4 4-4 4", "M3 11v-1a4 4 0 0 1 4-4h14", "m7 22-4-4 4-4", "M21 13v1a4 4 0 0 1-4 4H3", "M11 10h1v4") }
    val Replay: ImageVector by lazy { icon("lucide-rotate-ccw", "M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8", "M3 3v5h5") }
    val Restore: ImageVector get() = Replay
    val Rotate90DegreesCw: ImageVector by lazy { icon("lucide-rotate-cw", "M21 12a9 9 0 1 1-9-9c2.52 0 4.93 1 6.74 2.74L21 8", "M21 3v5h-5") }
    val RotateRight: ImageVector get() = Rotate90DegreesCw
    val Save: ImageVector by lazy { icon("lucide-save", "M15.2 3a2 2 0 0 1 1.4.6l3.8 3.8a2 2 0 0 1 .6 1.4V19a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z", "M17 21v-7a1 1 0 0 0-1-1H8a1 1 0 0 0-1 1v7", "M7 3v4a1 1 0 0 0 1 1h7") }
    val Schedule: ImageVector by lazy { icon("lucide-clock", "M2,12 a10,10 0 1,0 20,0 a10,10 0 1,0 -20,0 Z", "M12 6v6l4 2") }
    val ScreenRotation: ImageVector by lazy { icon("lucide-rotate-cw-square", "M12 5H6a2 2 0 0 0-2 2v3", "m9 8 3-3-3-3", "M4 14v4a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-2") }
    val SdCard: ImageVector by lazy { icon("lucide-memory-stick", "M12 12v-2", "M12 18v-2", "M16 12v-2", "M16 18v-2", "M2 11h1.5", "M20 18v-2", "M20.5 11H22", "M4 18v-2", "M8 12v-2", "M8 18v-2", "M4,6 h16 a2,2 0 0,1 2,2 v6 a2,2 0 0,1 -2,2 h-16 a2,2 0 0,1 -2,-2 v-6 a2,2 0 0,1 2,-2 Z") }
    val Search: ImageVector by lazy { icon("lucide-search", "m21 21-4.34-4.34", "M3,11 a8,8 0 1,0 16,0 a8,8 0 1,0 -16,0 Z") }
    val SelectAll: ImageVector by lazy { icon("lucide-list-checks", "M13 5h8", "M13 12h8", "M13 19h8", "m3 17 2 2 4-4", "m3 7 2 2 4-4") }
    val Send: ImageVector by lazy { icon("lucide-send", "M10.03 15.76a3 3 0 0 0-1.8-1.8l-5.71-2.08a1 1 0 0 1 .1-1.8l17-7a1 1 0 0 1 1.3 1.3l-7 17a1 1 0 0 1-1.86-.04z", "M20.7 3.3 9.34 14.66") }
    val Settings: ImageVector by lazy { icon("lucide-settings", "M9.671 4.136a2.34 2.34 0 0 1 4.659 0 2.34 2.34 0 0 0 3.319 1.915 2.34 2.34 0 0 1 2.33 4.033 2.34 2.34 0 0 0 0 3.831 2.34 2.34 0 0 1-2.33 4.033 2.34 2.34 0 0 0-3.319 1.915 2.34 2.34 0 0 1-4.659 0 2.34 2.34 0 0 0-3.32-1.915 2.34 2.34 0 0 1-2.33-4.033 2.34 2.34 0 0 0 0-3.831A2.34 2.34 0 0 1 6.35 6.051a2.34 2.34 0 0 0 3.319-1.915", "M9,12 a3,3 0 1,0 6,0 a3,3 0 1,0 -6,0 Z") }
    val Share: ImageVector by lazy { icon("lucide-share-2", "M15,5 a3,3 0 1,0 6,0 a3,3 0 1,0 -6,0 Z", "M3,12 a3,3 0 1,0 6,0 a3,3 0 1,0 -6,0 Z", "M15,19 a3,3 0 1,0 6,0 a3,3 0 1,0 -6,0 Z", "M8.59,13.51 L15.42,17.49", "M15.41,6.51 L8.59,10.49") }
    val Shield: ImageVector by lazy { icon("lucide-shield", "M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z") }
    val Shuffle: ImageVector by lazy { icon("lucide-shuffle", "m18 14 4 4-4 4", "m18 2 4 4-4 4", "M2 18h1.973a4 4 0 0 0 3.3-1.7l5.454-8.6a4 4 0 0 1 3.3-1.7H22", "M2 6h1.972a4 4 0 0 1 3.6 2.2", "M22 18h-6.041a4 4 0 0 1-3.3-1.8l-.359-.45") }
    val SkipNext: ImageVector by lazy { icon("lucide-skip-forward", "M21 4v16", "M6.029 4.285A2 2 0 0 0 3 6v12a2 2 0 0 0 3.029 1.715l9.997-5.998a2 2 0 0 0 .003-3.432z") }
    val SkipPrevious: ImageVector by lazy { icon("lucide-skip-back", "M17.971 4.285A2 2 0 0 1 21 6v12a2 2 0 0 1-3.029 1.715l-9.997-5.998a2 2 0 0 1-.003-3.432z", "M3 20V4") }
    val Sort: ImageVector by lazy { icon("lucide-arrow-up-down", "m21 16-4 4-4-4", "M17 20V4", "m3 8 4-4 4 4", "M7 4v16") }
    val SwapVert: ImageVector get() = Sort
    val Speed: ImageVector by lazy { icon("lucide-gauge", "m12 14 4-4", "M3.34 19a10 10 0 1 1 17.32 0") }
    val Star: ImageVector by lazy { icon("lucide-star", "M11.525 2.295a.53.53 0 0 1 .95 0l2.31 4.679a2.12 2.12 0 0 0 1.595 1.16l5.166.756a.53.53 0 0 1 .294.904l-3.736 3.638a2.12 2.12 0 0 0-.611 1.878l.882 5.14a.53.53 0 0 1-.771.56l-4.618-2.428a2.12 2.12 0 0 0-1.973 0L6.396 21.01a.53.53 0 0 1-.77-.56l.881-5.139a2.12 2.12 0 0 0-.611-1.879L2.16 9.795a.53.53 0 0 1 .294-.906l5.165-.755a2.12 2.12 0 0 0 1.597-1.16z") }
    val Stop: ImageVector by lazy { icon("lucide-square", "M5,3 h14 a2,2 0 0,1 2,2 v14 a2,2 0 0,1 -2,2 h-14 a2,2 0 0,1 -2,-2 v-14 a2,2 0 0,1 2,-2 Z") }
    val Storage: ImageVector by lazy { icon("lucide-database", "M3,5 a9,3 0 1,0 18,0 a9,3 0 1,0 -18,0 Z", "M3 5v14a9 3 0 0 0 18 0V5", "M3 12a9 3 0 0 0 18 0") }
    val SwapHoriz: ImageVector by lazy { icon("lucide-arrow-left-right", "M8 3 4 7l4 4", "M4 7h16", "m16 21 4-4-4-4", "M20 17H4") }
    val Terminal: ImageVector by lazy { icon("lucide-square-terminal", "m7 11 2-2-2-2", "M11 13h4", "M5,3 h14 a2,2 0 0,1 2,2 v14 a2,2 0 0,1 -2,2 h-14 a2,2 0 0,1 -2,-2 v-14 a2,2 0 0,1 2,-2 Z") }
    val Timer: ImageVector by lazy { icon("lucide-timer", "M10,2 L14,2", "M12,14 L15,11", "M4,14 a8,8 0 1,0 16,0 a8,8 0 1,0 -16,0 Z") }
    val Tune: ImageVector by lazy { icon("lucide-sliders-horizontal", "M10 5H3", "M12 19H3", "M14 3v4", "M16 17v4", "M21 12h-9", "M21 19h-5", "M21 5h-7", "M8 10v4", "M8 12H3") }
    val Unarchive: ImageVector by lazy { icon("lucide-package-open", "M12 22v-9", "M15.17 2.21a1.67 1.67 0 0 1 1.63 0L21 4.57a1.93 1.93 0 0 1 0 3.36L8.82 14.79a1.66 1.66 0 0 1-1.64 0L3 12.43a1.93 1.93 0 0 1 0-3.36z", "M20 13v3.87a2.06 2.06 0 0 1-1.11 1.83l-6 3.08a1.93 1.93 0 0 1-1.78 0l-6-3.08A2.06 2.06 0 0 1 4 16.87V13", "M21 12.43a1.93 1.93 0 0 0 0-3.36L8.83 2.2a1.64 1.64 0 0 0-1.63 0L3 4.57a1.93 1.93 0 0 0 0 3.36l12.18 6.86a1.64 1.64 0 0 0 1.63 0z") }
    val Undo: ImageVector by lazy { icon("lucide-undo-2", "M9 14 4 9l5-5", "M4 9h10.5a5.5 5.5 0 0 1 5.5 5.5 5.5 5.5 0 0 1-5.5 5.5H11") }
    val VideoLibrary: ImageVector by lazy { icon("lucide-film", "M5,3 h14 a2,2 0 0,1 2,2 v14 a2,2 0 0,1 -2,2 h-14 a2,2 0 0,1 -2,-2 v-14 a2,2 0 0,1 2,-2 Z", "M7 3v18", "M3 7.5h4", "M3 12h18", "M3 16.5h4", "M17 3v18", "M17 7.5h4", "M17 16.5h4") }
    val ViewList: ImageVector by lazy { icon("lucide-list", "M3 5h.01", "M3 12h.01", "M3 19h.01", "M8 5h13", "M8 12h13", "M8 19h13") }
    val Visibility: ImageVector by lazy { icon("lucide-eye", "M2.062 12.348a1 1 0 0 1 0-.696 10.75 10.75 0 0 1 19.876 0 1 1 0 0 1 0 .696 10.75 10.75 0 0 1-19.876 0", "M9,12 a3,3 0 1,0 6,0 a3,3 0 1,0 -6,0 Z") }
    val VisibilityOff: ImageVector by lazy { icon("lucide-eye-off", "M10.733 5.076a10.744 10.744 0 0 1 11.205 6.575 1 1 0 0 1 0 .696 10.8 10.8 0 0 1-1.444 2.49", "M14.084 14.158a3 3 0 0 1-4.242-4.242", "M17.479 17.499a10.75 10.75 0 0 1-15.417-5.151 1 1 0 0 1 0-.696 10.75 10.75 0 0 1 4.446-5.143", "m2 2 20 20") }
    val ZoomIn: ImageVector by lazy { icon("lucide-zoom-in", "M3,11 a8,8 0 1,0 16,0 a8,8 0 1,0 -16,0 Z", "M21,21 L16.65,16.65", "M11,8 L11,14", "M8,11 L14,11") }
    val ZoomOut: ImageVector by lazy { icon("lucide-zoom-out", "M3,11 a8,8 0 1,0 16,0 a8,8 0 1,0 -16,0 Z", "M21,21 L16.65,16.65", "M8,11 L14,11") }
}
